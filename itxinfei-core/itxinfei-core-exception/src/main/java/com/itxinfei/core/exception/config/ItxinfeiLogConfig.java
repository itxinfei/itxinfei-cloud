package com.itxinfei.core.exception.config;

import feign.Feign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import com.itxinfei.core.deploy.property.ItxinfeiProperties;
import com.itxinfei.core.exception.aspectj.OperateLogAspect;
import com.itxinfei.core.exception.client.FeignLogClient;
import com.itxinfei.core.exception.client.JdbcLogClient;
import com.itxinfei.core.exception.client.LogClient;
import com.itxinfei.core.exception.feign.LogTraceClient;
import com.itxinfei.core.exception.listener.ErrorLogListener;
import com.itxinfei.core.exception.listener.OperateLogListener;
import com.itxinfei.core.feign.config.DynamicFeignConfig;
import com.itxinfei.core.util.user.UserConfig;

/**
 * 日志工具配置
 *
 * @Author 心飞为你飞
 * @Date 2021/5/1 0001 0:16
 */
@AutoConfiguration
@ConditionalOnWebApplication
public class ItxinfeiLogConfig {

    @Bean
    public OperateLogAspect apiLogAspect(@Autowired(required = false) UserConfig userConfig) {
        return new OperateLogAspect(userConfig);
    }

    @Bean
    public OperateLogListener operateLogListener(ItxinfeiProperties itxinfeiProperties, @Autowired(required = false) LogClient logClient) {
        return new OperateLogListener(itxinfeiProperties, logClient);
    }

    @Bean
    public ErrorLogListener errorLogListener(ItxinfeiProperties itxinfeiProperties, @Autowired(required = false) LogClient logClient) {
        return new ErrorLogListener(itxinfeiProperties, logClient);
    }

    @AutoConfiguration
    @ConditionalOnClass({DynamicFeignConfig.class, Feign.class})
    @ConditionalOnMissingBean(LogClient.class)
    @EnableFeignClients(clients = LogTraceClient.class)
    @ConditionalOnProperty(prefix = "itxinfei", name = "server", havingValue = "CLOUD")
    public static class FeignLogClientConfiguration {

        @Bean
        public LogClient logClient(LogTraceClient logTraceClient) {
            return new FeignLogClient(logTraceClient);
        }

    }

    @AutoConfiguration
    @ConditionalOnMissingBean(LogClient.class)
    @ConditionalOnClass(JdbcTemplate.class)
    @ConditionalOnBean(JdbcTemplate.class)
    @ConditionalOnProperty(prefix = "itxinfei", name = "server", havingValue = "BOOT", matchIfMissing = true)
    public static class JdbcLogClientConfiguration {

        @Bean
        public LogClient logClient(JdbcTemplate jdbcTemplate) {
            return new JdbcLogClient(jdbcTemplate);
        }

    }

}
