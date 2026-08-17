package top.jpower.core.asterisk.media;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import top.jpower.core.asterisk.properties.AsteriskMediaProperties;

/**
 * 实时媒体流自动配置
 * <br />
 * {@code asterisk.media.stream.enabled=true} 时启动 AudioSocket 服务端，
 * AGI 的播放/收听自动切换为实时流模式；未启用时仅注册会话管理器，行为与原文件模式完全一致。
 *
 * @author mr.g
 */
@AutoConfiguration
@EnableConfigurationProperties(AsteriskMediaProperties.class)
public class MediaStreamConfig {

    @Bean
    @ConditionalOnMissingBean
    public AudioSocketSessionManager audioSocketSessionManager() {
        return new AudioSocketSessionManager();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "asterisk.media.stream", name = "enabled", havingValue = "true")
    public AudioSocketServer audioSocketServer(AsteriskMediaProperties properties, AudioSocketSessionManager sessionManager) {
        return new AudioSocketServer(properties, sessionManager);
    }

}
