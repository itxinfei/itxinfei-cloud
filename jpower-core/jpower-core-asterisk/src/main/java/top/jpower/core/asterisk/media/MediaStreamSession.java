package top.jpower.core.asterisk.media;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.thread.ThreadUtil;
import lombok.extern.slf4j.Slf4j;
import top.jpower.core.asterisk.audio.AsrClient;
import top.jpower.core.asterisk.audio.AsrResult;
import top.jpower.core.asterisk.audio.TtsClient;
import top.jpower.core.asterisk.audio.WavStreamWriter;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * 实时媒体流会话
 * <br />
 * 一通电话对应一个会话，是 {@link AudioSocketConnection} 之上的业务门面，分三层能力：
 * <ul>
 *   <li><b>裸流层（不依赖任何客户端）</b>：
 *       收听用 {@link #setRawAudioListener} / {@link #capture} 直接获取 8kHz 16位线性 PCM，
 *       推送用 {@link #createPlayer} 把外部音频源（如端到端大模型输出）实时送入通道，
 *       适用于录音、转存、对接第三方实时语音模型等自定义场景</li>
 *   <li><b>播放端</b>：{@link #play} 将 TTS 实时合成的 PCM 经重采样、20ms 分帧、节奏控制后推送到 Asterisk，
 *       替代"WAV 落盘 + streamFile/Playback"</li>
 *   <li><b>收听端</b>：{@link #startAsr} 将用户语音经 WAV 封装后管道送入 ASR 引擎，
 *       替代"MixMonitor 落盘 + 文件读取"</li>
 * </ul>
 * <br />
 * <b>背压控制</b>：TTS → 有界管道 → 发送线程，一旦网络发送变慢，管道写满自然反压到 TTS 合成线程，
 * 不会造成内存无限增长。
 * <br />
 * <b>打断控制</b>：全双工流天然支持，调用 {@link #stopPlay()} 即停止向通道推送音频，无需 AMI 干预。
 *
 * @author mr.g
 */
@Slf4j
public class MediaStreamSession implements AutoCloseable {

    private final AudioSocketConnection connection;
    private final String uniqueId;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    /** ASR 写入端（连接读取线程写入，业务线程关闭） */
    private WavStreamWriter asrWriter;
    private final Object asrLock = new Object();

    /** 裸音频监听器（与 ASR 投喂共存，各自独立接收全量音频） */
    private volatile Consumer<byte[]> rawAudioListener;

    /** 本会话创建的裸音频播放器（会话关闭时统一释放） */
    private final List<MediaStreamPlayer> players = new CopyOnWriteArrayList<>();

    /** 当前播放的停止标志 */
    private volatile AtomicBoolean playStopFlag;

    public MediaStreamSession(AudioSocketConnection connection, String uniqueId) {
        this.connection = connection;
        this.uniqueId = uniqueId;
        connection.setAudioListener(this::onAudio);
        connection.setCloseListener(this::onConnectionClosed);
    }

    /* ==================== 收听端：通道音频 → ASR ==================== */

    /**
     * 开始向 ASR 引擎实时投喂用户语音
     * <br />
     * 数据格式为 WAV（头 + 8kHz 16位线性 PCM），与 MixMonitor 录音文件一致，
     * 现有 AsrClient 实现无需任何改动。
     *
     * @param asrClient ASR 客户端
     * @return ASR 异步结果句柄
     */
    public AsrResult startAsr(AsrClient asrClient) throws InterruptedException {
        stopAsr();
        PipedOutputStream pipeOut = new PipedOutputStream();
        PipedInputStream pipeIn;
        try {
            pipeIn = new PipedInputStream(pipeOut, 512 * 1024);
        } catch (IOException e) {
            throw new IllegalStateException("创建 ASR 管道失败", e);
        }
        synchronized (asrLock) {
            try {
                asrWriter = new WavStreamWriter(pipeOut, AudioSocketProtocol.SAMPLE_RATE, 1, 16);
            } catch (IOException e) {
                throw new IllegalStateException("写入 WAV 头失败", e);
            }
        }
        AsrResult result = asrClient.process(pipeIn);
        // 识别完成后主动关闭写入端，让 ASR 侧收到 EOF
        result.future().whenComplete((r, t) -> stopAsr());
        return result;
    }

    private void onAudio(byte[] pcm) {
        // 1、ASR 投喂
        WavStreamWriter writer;
        synchronized (asrLock) {
            writer = asrWriter;
        }
        if (writer != null) {
            try {
                writer.write(pcm);
            } catch (IOException e) {
                // ASR 侧已关闭管道（识别结束），停止投喂
                stopAsr();
            }
        }
        // 2、裸音频监听器（业务自定义处理：录音、转存、送第三方模型等）
        Consumer<byte[]> rawListener = rawAudioListener;
        if (rawListener != null) {
            try {
                rawListener.accept(pcm);
            } catch (Exception e) {
                log.warn("裸音频监听器处理异常[通道={}]==>>{}", uniqueId, e.getMessage());
            }
        }
    }

    /* ==================== 裸流层：不依赖 ASR/TTS 的原始音频读写 ==================== */

    /**
     * 设置裸音频监听器，直接获取通道音频数据（无 WAV 头）
     * <br />
     * 数据格式：8kHz 16位线性单声道 PCM 小端，与 {@link #startAsr} 的投喂互不干扰。
     * 同一时刻仅生效一个监听器，重复设置覆盖旧的；传 null 移除。
     *
     * @param listener PCM 数据块回调（运行在连接读取线程，回调内不得阻塞）
     */
    public void setRawAudioListener(Consumer<byte[]> listener) {
        this.rawAudioListener = listener;
    }

    /**
     * 开始捕获通道音频并写入指定流（录音/转存等场景的便捷方法）
     *
     * @param out     目标输出流（如文件流），由调用方提供
     * @param wrapWav true=封装 WAV 头（可直接作为 WAV 文件）；false=裸 PCM
     * @return 关闭句柄，关闭时停止捕获并关闭目标流
     */
    public AutoCloseable capture(OutputStream out, boolean wrapWav) {
        if (wrapWav) {
            try {
                new WavStreamWriter(out, AudioSocketProtocol.SAMPLE_RATE, 1, 16);
            } catch (IOException e) {
                throw new IllegalStateException("写入 WAV 头失败", e);
            }
        }
        setRawAudioListener(pcm -> {
            try {
                synchronized (out) {
                    out.write(pcm);
                    out.flush();
                }
            } catch (IOException e) {
                log.warn("音频捕获写入失败[通道={}]==>>{}", uniqueId, e.getMessage());
                setRawAudioListener(null);
            }
        });
        return () -> {
            setRawAudioListener(null);
            IoUtil.close(out);
        };
    }

    /**
     * 创建裸音频播放器（异步队列式，默认缓冲上限 {@value MediaStreamPlayer#DEFAULT_MAX_BUFFER_MS}ms）
     * <br />
     * 用于不经过 TtsClient 的推送场景：外部音频源通过 {@link MediaStreamPlayer#write(byte[])}
     * 非阻塞写入任意采样率的 PCM，框架负责重采样、分帧与实时节奏控制。
     *
     * @param sourceSampleRate 源音频采样率（如大模型输出的 24000）
     * @return 播放器，会话关闭时自动停止
     */
    public MediaStreamPlayer createPlayer(int sourceSampleRate) {
        return createPlayer(sourceSampleRate, MediaStreamPlayer.DEFAULT_MAX_BUFFER_MS);
    }

    /**
     * 创建裸音频播放器（异步队列式）
     *
     * @param sourceSampleRate 源音频采样率
     * @param maxBufferMs      缓冲上限（毫秒），溢出时丢弃最旧数据
     * @return 播放器，会话关闭时自动停止
     */
    public MediaStreamPlayer createPlayer(int sourceSampleRate, int maxBufferMs) {
        MediaStreamPlayer player = new MediaStreamPlayer(connection, uniqueId, sourceSampleRate, maxBufferMs);
        players.add(player);
        player.start();
        return player;
    }

    /**
     * 停止向 ASR 投喂音频（向 ASR 侧发送 EOF）
     */
    public void stopAsr() {
        synchronized (asrLock) {
            if (asrWriter != null) {
                IoUtil.close(asrWriter);
                asrWriter = null;
            }
        }
    }

    /* ==================== 播放端：TTS → 通道 ==================== */

    /**
     * 实时播放 TTS 语音（阻塞方法，直到播放完成、被打断或连接关闭）
     * <br />
     * 同一会话内串行播放：若已有播放正在进行，会先打断旧的再播新的。
     *
     * @param ttsClient     TTS 客户端
     * @param say           播放文本
     * @param interruptible 是否允许外部打断（为 true 时可通过 {@link #stopPlay()} 打断）
     */
    public synchronized void play(TtsClient ttsClient, String say, boolean interruptible) {
        if (isClosed()) {
            return;
        }
        stopPlay();
        AtomicBoolean stopFlag = new AtomicBoolean(false);
        playStopFlag = stopFlag;
        try {
            PipedOutputStream ttsOut = new PipedOutputStream();
            // 先连接管道再启动合成，避免同步写入的 TTS 实现撑满默认管道而阻塞
            PipedInputStream ttsIn = new PipedInputStream(ttsOut, 256 * 1024);
            // TTS 实现类在独立线程中向管道写入 PCM，框架负责消费
            ttsClient.process(say, ttsOut);
            pumpToChannel(ttsIn, ttsClient.getSampleRate(), stopFlag);
        } catch (IOException e) {
            log.error("实时流播放失败[播放内容={}, 通道={}]==>>{}", say, uniqueId, e.getMessage());
        } finally {
            if (playStopFlag == stopFlag) {
                playStopFlag = null;
            }
        }
    }

    /**
     * 从 TTS 管道读取 → 重采样 → 20ms 分帧 → 按实时节奏发送到通道
     */
    private void pumpToChannel(PipedInputStream ttsIn, int sampleRate, AtomicBoolean stopFlag) {
        PcmResampler resampler = new PcmResampler(sampleRate, AudioSocketProtocol.SAMPLE_RATE);
        byte[] readBuf = new byte[4096];
        byte[] acc = new byte[AudioSocketProtocol.FRAME_BYTES];
        int accLen = 0;
        long nextSendTime = System.currentTimeMillis();
        try {
            int len;
            while ((len = ttsIn.read(readBuf)) != -1) {
                byte[] pcm = resampler.process(readBuf, 0, len);
                int off = 0;
                while (off < pcm.length) {
                    if (stopFlag.get() || connection.isClosed()) {
                        drain(ttsIn);
                        return;
                    }
                    int n = Math.min(AudioSocketProtocol.FRAME_BYTES - accLen, pcm.length - off);
                    System.arraycopy(pcm, off, acc, accLen, n);
                    accLen += n;
                    off += n;
                    if (accLen == AudioSocketProtocol.FRAME_BYTES) {
                        connection.sendAudio(acc, 0, accLen);
                        accLen = 0;
                        nextSendTime = pace(nextSendTime);
                    }
                }
            }
            // 尾部不足一帧：补静音后发送，保证语音完整
            if (accLen > 0 && !stopFlag.get() && !connection.isClosed()) {
                Arrays.fill(acc, accLen, AudioSocketProtocol.FRAME_BYTES, (byte) 0);
                connection.sendAudio(acc, 0, AudioSocketProtocol.FRAME_BYTES);
            }
        } catch (IOException e) {
            log.warn("实时流播放 IO 异常[通道={}]==>>{}", uniqueId, e.getMessage());
        }
    }

    /**
     * 实时节奏控制：每 20ms 发送一帧，避免 Asterisk 收到突发数据后快放
     *
     * @param nextSendTime 本帧的计划发送时间
     * @return 下一帧的计划发送时间
     */
    private long pace(long nextSendTime) {
        long sleep = nextSendTime - System.currentTimeMillis();
        if (sleep > 0) {
            ThreadUtil.safeSleep(sleep);
        }
        // 严重滞后（如 GC、网络抖动）时对齐当前时间，避免积压后的追赶播放
        if (System.currentTimeMillis() - nextSendTime > 1000) {
            return System.currentTimeMillis() + AudioSocketProtocol.FRAME_MS;
        }
        return nextSendTime + AudioSocketProtocol.FRAME_MS;
    }

    /**
     * 打断或连接关闭后，静默排空 TTS 管道，
     * 让 TTS 合成线程能正常写完并退出，避免管道写满导致其阻塞或抛出 Broken pipe
     */
    private void drain(PipedInputStream in) {
        byte[] buf = new byte[4096];
        try {
            // 连接已关闭时无需再排空，立即退出释放播放线程
            while (!connection.isClosed() && in.read(buf) != -1) {
                // 丢弃数据
            }
        } catch (IOException ignored) {
            // 管道断开即结束
        }
    }

    /**
     * 打断当前播放（用户说话抢话时调用）
     */
    public void stopPlay() {
        AtomicBoolean flag = playStopFlag;
        if (flag != null) {
            flag.set(true);
        }
    }

    /**
     * 是否正在播放
     */
    public boolean isPlaying() {
        return playStopFlag != null;
    }

    /* ==================== DTMF ==================== */

    /**
     * 设置 DTMF 按键监听器（实时流模式下收号使用）
     */
    public void setDtmfListener(Consumer<Character> listener) {
        connection.setDtmfListener(listener);
    }

    /* ==================== 生命周期 ==================== */

    private void onConnectionClosed() {
        close(false);
    }

    public boolean isClosed() {
        return closed.get() || connection.isClosed();
    }

    @Override
    public void close() {
        close(true);
    }

    private void close(boolean sendTerminate) {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        stopPlay();
        stopAsr();
        // 释放所有裸音频播放器
        players.forEach(MediaStreamPlayer::stop);
        players.clear();
        rawAudioListener = null;
        if (sendTerminate) {
            connection.sendTerminate();
        }
        connection.close();
        log.info("实时媒体流会话已关闭[通道={}]", uniqueId);
    }

}
