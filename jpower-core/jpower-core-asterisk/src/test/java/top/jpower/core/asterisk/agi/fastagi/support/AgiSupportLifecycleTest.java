package top.jpower.core.asterisk.agi.fastagi.support;

import cn.hutool.extra.spring.SpringUtil;
import org.asteriskjava.fastagi.AgiChannel;
import org.asteriskjava.fastagi.AgiRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import top.jpower.core.asterisk.audio.AsrClient;
import top.jpower.core.asterisk.audio.AsrResult;
import top.jpower.core.asterisk.audio.TtsClient;
import top.jpower.core.asterisk.media.AudioSocketConnection;
import top.jpower.core.asterisk.media.AudioSocketSessionManager;
import top.jpower.core.asterisk.properties.AsteriskMediaProperties;
import top.jpower.core.asterisk.properties.AsteriskProperties;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** 不连接电话或厂商，验证真实支撑层的初始化和释放顺序。 */
@Timeout(10)
class AgiSupportLifecycleTest {
    private final AgiChannel channel = mock(AgiChannel.class);
    private final AgiHangupEventManager hangups = mock(AgiHangupEventManager.class);
    private final AudioSocketSessionManager streams = mock(AudioSocketSessionManager.class);
    private final AsteriskMediaProperties media = new AsteriskMediaProperties();
    private final AsrClient asr = mock(AsrClient.class);
    private final TtsClient tts = mock(TtsClient.class);
    private TestSupport support;
    private CountDownLatch applicationStopped;
    private CountDownLatch allowApplicationReturn;
    private CountDownLatch connectionClosed;

    private TestSupport create(Supplier<AsrClient> asrFactory, Supplier<TtsClient> ttsFactory) {
        when(channel.getUniqueId()).thenReturn("test-call");
        media.getStream().setHost("127.0.0.1");
        try (var spring = mockStatic(SpringUtil.class)) {
            spring.when(() -> SpringUtil.getBean(AgiHangupEventManager.class)).thenReturn(hangups);
            spring.when(() -> SpringUtil.getBean(AsteriskMediaProperties.class)).thenReturn(media);
            spring.when(() -> SpringUtil.getBean(AsteriskProperties.class)).thenReturn(new AsteriskProperties());
            spring.when(() -> SpringUtil.getBean(AudioSocketSessionManager.class)).thenReturn(streams);
            support = new TestSupport(channel, asrFactory, ttsFactory);
            return support;
        }
    }

    private AudioSocketConnection prepareMedia() throws Exception {
        AudioSocketConnection connection = mock(AudioSocketConnection.class);
        AtomicBoolean closed = new AtomicBoolean();
        CountDownLatch applicationStarted = new CountDownLatch(1);
        connectionClosed = new CountDownLatch(1);
        applicationStopped = new CountDownLatch(1);
        allowApplicationReturn = new CountDownLatch(0);
        when(connection.isClosed()).thenAnswer(ignored -> closed.get());
        doAnswer(ignored -> {
            closed.set(true);
            connectionClosed.countDown();
            return null;
        }).when(connection).close();
        when(streams.register()).thenReturn("test-uuid");
        when(streams.await(eq("test-uuid"), anyLong())).thenAnswer(ignored -> {
            assertTrue(applicationStarted.await(3, TimeUnit.SECONDS));
            return connection;
        });
        when(channel.exec(eq("AudioSocket"), anyString(), anyString())).thenAnswer(ignored -> {
            applicationStarted.countDown();
            try {
                assertTrue(connectionClosed.await(5, TimeUnit.SECONDS));
                assertTrue(allowApplicationReturn.await(3, TimeUnit.SECONDS));
                return 0;
            } finally {
                applicationStopped.countDown();
            }
        });
        return connection;
    }

    @AfterEach
    void close() throws Exception {
        if (allowApplicationReturn != null) { allowApplicationReturn.countDown(); }
        if (support != null) { support.clear(); }
        if (applicationStopped != null) {
            assertTrue(applicationStopped.await(3, TimeUnit.SECONDS), "媒体应用未退出");
        }
    }

    @Test
    void constructionAndUnusedClearDoNotInitializeClients() {
        AtomicInteger created = new AtomicInteger();
        create(() -> { created.incrementAndGet(); return asr; },
                () -> { created.incrementAndGet(); return tts; });
        assertEquals(0, created.get());
        support.clear();
        support.clear();
        assertEquals(0, created.get());
        verifyNoInteractions(asr, tts, streams);
        verify(hangups).removeAgi("test-call");
    }

    @Test
    void gettersInitializeIndependentlyAndOnlyOnce() {
        AtomicInteger asrCount = new AtomicInteger();
        AtomicInteger ttsCount = new AtomicInteger();
        create(() -> { asrCount.incrementAndGet(); return asr; },
                () -> { ttsCount.incrementAndGet(); return tts; });
        assertSame(asr, support.asrClient());
        assertSame(asr, support.asrClient());
        assertEquals(0, ttsCount.get());
        assertSame(tts, support.ttsClient());
        assertSame(tts, support.ttsClient());
        assertEquals(1, asrCount.get());
        assertEquals(1, ttsCount.get());
    }

    @Test
    void nullClientIsACompletedInitialization() {
        AtomicInteger count = new AtomicInteger();
        create(() -> { count.incrementAndGet(); return null; }, () -> tts);
        assertNull(support.asrClient());
        assertNull(support.asrClient());
        assertEquals(1, count.get());
    }

    @Test
    void concurrentGettersShareOneClient() throws Exception {
        AtomicInteger count = new AtomicInteger();
        create(() -> { count.incrementAndGet(); return asr; }, () -> tts);
        try (ExecutorService tasks = Executors.newVirtualThreadPerTaskExecutor()) {
            var results = new ArrayList<Future<AsrClient>>();
            for (int i = 0; i < 32; i++) { results.add(tasks.submit(support::asrClient)); }
            for (var result : results) { assertSame(asr, result.get(3, TimeUnit.SECONDS)); }
        }
        assertEquals(1, count.get());
    }

    @Test
    void initializedClientsAreClosedOnceAndCannotBeRecreated() {
        create(() -> asr, () -> tts);
        support.asrClient();
        support.ttsClient();
        support.clear();
        support.clear();
        verify(asr).close();
        verify(tts).close();
        assertThrows(IllegalStateException.class, support::asrClient);
        assertThrows(IllegalStateException.class, support::ttsClient);
        assertNull(support.streamSession());
        verifyNoInteractions(streams);
    }

    @Test
    void oneCloseFailureDoesNotSkipOtherResources() {
        create(() -> asr, () -> tts);
        support.asrClient();
        support.ttsClient();
        doThrow(new IllegalStateException("synthetic-close-failure")).when(tts).close();
        assertDoesNotThrow(support::clear);
        support.clear();
        verify(asr).close();
        verify(tts).close();
    }

    @Test
    void failedInitializationDoesNotPublishAPartialClient() {
        AtomicInteger count = new AtomicInteger();
        create(() -> {
            if (count.incrementAndGet() == 1) { throw new IllegalStateException("synthetic-init-failure"); }
            return asr;
        }, () -> tts);
        assertThrows(IllegalStateException.class, support::asrClient);
        assertSame(asr, support.asrClient());
        assertEquals(2, count.get());
    }

    @Test
    void clearDuringInitializationCannotLeakLateClient() throws Exception {
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        create(() -> {
            entered.countDown();
            try { assertTrue(release.await(3, TimeUnit.SECONDS)); }
            catch (InterruptedException e) { throw new IllegalStateException(e); }
            return asr;
        }, () -> tts);
        try (ExecutorService tasks = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<?> init = tasks.submit(() -> {
                try { support.asrClient(); } catch (IllegalStateException ignored) { }
            });
            assertTrue(entered.await(3, TimeUnit.SECONDS));
            Future<?> clear = tasks.submit(support::clear);
            release.countDown();
            init.get(3, TimeUnit.SECONDS);
            clear.get(3, TimeUnit.SECONDS);
        }
        verify(asr).close();
        assertThrows(IllegalStateException.class, support::asrClient);
    }

    @Test
    void rawMediaDoesNotInitializeSpeechClients() throws Exception {
        create(() -> asr, () -> tts);
        prepareMedia();
        assertNotNull(support.streamSession());
        verifyNoInteractions(asr, tts);
        assertEquals(0, support.asrInitializations);
        assertEquals(0, support.ttsInitializations);
    }

    @Test
    void playbackInitializesOnlyTtsBeforeStartingMedia() throws Exception {
        create(() -> asr, () -> {
            support.getVariable("tts-option");
            return tts;
        });
        AudioSocketConnection connection = prepareMedia();
        when(tts.getSampleRate()).thenReturn(8000);
        when(tts.process(eq("测试播报"), any())).thenAnswer(call -> {
            call.<OutputStream>getArgument(1).write(new byte[]{1, 0, 2, 0});
            return null;
        });
        support.playback("测试播报");
        var order = inOrder(channel, streams);
        order.verify(channel).getVariable("tts-option");
        order.verify(streams).register();
        verify(connection).sendAudio(any(), eq(0), eq(320));
        assertEquals(0, support.asrInitializations);
        assertEquals(1, support.ttsInitializations);
    }

    @Test
    void recognitionWithoutPromptInitializesOnlyAsrBeforeMedia() throws Exception {
        create(() -> {
            support.getVariable("asr-option");
            return asr;
        }, () -> tts);
        prepareMedia();
        when(asr.process(any())).thenReturn(new AsrResult(CompletableFuture.completedFuture("测试识别"),
                new AtomicBoolean(), new AtomicReference<>(), new AtomicReference<>()));
        assertEquals("测试识别", support.radio());
        var order = inOrder(channel, streams);
        order.verify(channel).getVariable("asr-option");
        order.verify(streams).register();
        assertEquals(1, support.asrInitializations);
        assertEquals(0, support.ttsInitializations);
    }

    @Test
    void commandWaitsForApplicationReturnNotOnlySocketClose() throws Exception {
        create(() -> asr, () -> tts);
        prepareMedia();
        allowApplicationReturn = new CountDownLatch(1);
        assertNotNull(support.streamSession());
        try (ExecutorService tasks = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<?> release = tasks.submit(() -> {
                try {
                    assertTrue(connectionClosed.await(3, TimeUnit.SECONDS));
                    verify(channel, after(100).never()).exec("Queue");
                } catch (Exception e) { throw new IllegalStateException(e); }
                finally { allowApplicationReturn.countDown(); }
            });
            support.exec("Queue");
            release.get(3, TimeUnit.SECONDS);
        }
        assertEquals(0, applicationStopped.getCount());
        verify(channel).exec("Queue");
    }

    @Test
    void releaseTimeoutRejectsCommandWithoutPretendingExecutionStopped() throws Exception {
        create(() -> asr, () -> tts);
        prepareMedia();
        allowApplicationReturn = new CountDownLatch(1);
        media.getStream().setCommandReleaseTimeout(30);
        assertNotNull(support.streamSession());
        assertThrows(IllegalStateException.class, () -> support.exec("Queue"));
        verify(channel, never()).exec("Queue");
        assertEquals(1, applicationStopped.getCount());
        allowApplicationReturn.countDown();
        assertTrue(applicationStopped.await(3, TimeUnit.SECONDS));
        support.exec("Queue");
        verify(channel).exec("Queue");
    }

    @Test
    void backgroundCommandsCannotCloseMediaOrWriteAgi() throws Exception {
        create(() -> asr, () -> tts);
        AudioSocketConnection connection = prepareMedia();
        assertNotNull(support.streamSession());
        try (ExecutorService tasks = Executors.newVirtualThreadPerTaskExecutor()) {
            tasks.submit(() -> {
                assertThrows(IllegalStateException.class, support::answer);
                assertThrows(IllegalStateException.class, support::hangup);
                assertThrows(IllegalStateException.class, () -> support.exec("Queue"));
                assertThrows(IllegalStateException.class, () -> support.exec("Dial", "PJSIP/test"));
                assertThrows(IllegalStateException.class, () -> support.getVariable("test"));
                assertThrows(IllegalStateException.class, () -> support.setVariable("test", "1"));
            }).get(3, TimeUnit.SECONDS);
        }
        verify(connection, never()).close();
        verify(channel, never()).hangup();
        verify(channel, never()).answer();
        verify(channel, never()).exec("Queue");
        verify(channel, never()).getVariable("test");
    }

    @Test
    void terminalClearPreservesInterruptionWithoutReinitializing() {
        create(() -> asr, () -> tts);
        Thread.currentThread().interrupt();
        try {
            support.clear();
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
        assertThrows(IllegalStateException.class, support::answer);
        verifyNoInteractions(streams, asr, tts);
    }

    private static final class TestSupport extends AgiSupport {
        private final Supplier<AsrClient> asrFactory;
        private final Supplier<TtsClient> ttsFactory;
        private int asrInitializations;
        private int ttsInitializations;

        private TestSupport(AgiChannel channel, Supplier<AsrClient> asrFactory, Supplier<TtsClient> ttsFactory) {
            super(channel, mock(AgiRequest.class), Thread.currentThread());
            this.asrFactory = asrFactory;
            this.ttsFactory = ttsFactory;
        }

        @Override protected AsrClient initAsr() { asrInitializations++; return asrFactory.get(); }
        @Override protected TtsClient initTts() { ttsInitializations++; return ttsFactory.get(); }
        @Override public void realtimeData(Boolean bot, byte[] pcm, String text) { }
    }
}
