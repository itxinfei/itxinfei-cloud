package top.xinfei.core.feign.config;

import com.alibaba.csp.sentinel.adapter.spring.webmvc_v6x.callback.BlockExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import top.xinfei.core.auth.utils.ShieldUtil;
import top.xinfei.core.feign.sentinel.handler.OriginParserHandler;
import top.xinfei.core.feign.sentinel.handler.UrlBlockHandler;
import top.xinfei.core.feign.sentinel.handler.UrlCleanerHandler;

/**
 * feign sentinel配置
 *
 * @author goo
 * @date 2021-03-10 11:39
 */
@AutoConfiguration
public class XinfeiFeignConfiguration {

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
