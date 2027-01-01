package com.itxinfei.core.feign.config;

import com.alibaba.csp.sentinel.adapter.spring.webmvc_v6x.callback.BlockExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import com.itxinfei.core.auth.utils.ShieldUtil;
import com.itxinfei.core.feign.sentinel.handler.OriginParserHandler;
import com.itxinfei.core.feign.sentinel.handler.UrlBlockHandler;
import com.itxinfei.core.feign.sentinel.handler.UrlCleanerHandler;

/**
 * feign sentinel配置
 *
 * @author itxinfei（心飞为你飞）
 * @date 2021-03-10 11:39
 */
@AutoConfiguration
public class ItxinfeiFeignConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public BlockExceptionHandler blockExceptionHandler() {
        return new UrlBlockHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(ShieldUtil.class)
    public OriginParserHandler originParserHandler() {
        return new OriginParserHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public UrlCleanerHandler urlCleanerHandler() {
        return new UrlCleanerHandler();
    }

}
