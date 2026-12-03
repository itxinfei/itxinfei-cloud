package top.xinfei.core.log.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import top.xinfei.core.log.property.XinfeiLogProperties;

/**
 * 启用XinfeiLogProperties配置
 *
 * @author mr.g
 * @date 2025-7-21 22:57
 */
@AutoConfiguration
@EnableConfigurationProperties(XinfeiLogProperties.class)
public class LogConfig {
}
