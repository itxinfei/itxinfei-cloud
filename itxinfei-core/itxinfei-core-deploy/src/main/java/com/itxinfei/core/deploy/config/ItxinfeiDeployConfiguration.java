package com.itxinfei.core.deploy.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.Ordered;
import com.itxinfei.core.deploy.property.ItxinfeiProperties;

/**
 * 配置类
 *
 * @author itxinfei（心飞为你飞）
 */
@AutoConfiguration
@AutoConfigureOrder(Ordered.HIGHEST_PRECEDENCE)
@EnableConfigurationProperties(ItxinfeiProperties.class)
public class ItxinfeiDeployConfiguration {
}
