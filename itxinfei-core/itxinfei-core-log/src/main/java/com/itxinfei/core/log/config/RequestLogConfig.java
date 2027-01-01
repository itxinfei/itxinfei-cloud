package com.itxinfei.core.log.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import com.itxinfei.core.log.filter.RequestLoggingFilter;
import com.itxinfei.core.log.property.ItxinfeiLogProperties;

/**
 * 接口请求日志自动装配
 *
 * @author itxinfei（心飞为你飞）
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "itxinfei.log.request", name = "enable", havingValue = "true", matchIfMissing = true)
public class RequestLogConfig {

    /**
     * 接口请求日志过滤器
     *
     * @author itxinfei（心飞为你飞）
     * @param properties 日志配置
     * @return org.springframework.boot.web.servlet.FilterRegistrationBean 过滤器注册
     **/
    @Bean
    @ConditionalOnMissingBean(RequestLoggingFilter.class)
    public FilterRegistrationBean<RequestLoggingFilter> requestLoggingFilter(ItxinfeiLogProperties properties) {
        FilterRegistrationBean<RequestLoggingFilter> registration = new FilterRegistrationBean<>(new RequestLoggingFilter(properties));
        registration.addUrlPatterns("/*");
        registration.setName("requestLoggingFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 100);
        return registration;
    }
}