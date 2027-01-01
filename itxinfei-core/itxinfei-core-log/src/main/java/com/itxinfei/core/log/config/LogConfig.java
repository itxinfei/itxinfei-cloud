package com.itxinfei.core.log.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.itxinfei.core.log.property.ItxinfeiLogProperties;

/**
 * 启用ItxinfeiLogProperties配置
 *
 * @author itxinfei（心飞为你飞）
 * @date 2025-7-21 22:57
 */
@AutoConfiguration
@EnableConfigurationProperties(ItxinfeiLogProperties.class)
public class LogConfig {
}
