package com.itxinfei.core.boot.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import com.itxinfei.core.boot.xss.XssFilter;
import com.itxinfei.core.boot.xss.XssProperties;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024-8-24 21:38
 * @description
 */
@AutoConfiguration
@EnableConfigurationProperties({XssProperties.class})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class XssConfig {

    @Bean
    @ConditionalOnMissingBean
    public XssFilter xssFilter(XssProperties xssProperties){
        return new XssFilter(xssProperties);
    }

}
