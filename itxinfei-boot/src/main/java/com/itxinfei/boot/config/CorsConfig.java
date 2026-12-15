package com.itxinfei.boot.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import com.itxinfei.core.util.cors.CorsProperties;
import com.itxinfei.core.util.cors.OriginMatcher;

import java.util.List;


/**
 * BOOT项目跨域
 * <br> 只对白名单来源返回跨域头，配置项为 itxinfei.cors.allowed-origins </br>
 **/
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {

    private final CorsProperties corsProperties;

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        List<String> originList = corsProperties.getAllowedOrigins();
        List<String> origins = originList == null ? List.of() : originList;
        // 配置了 * 时浏览器会忽略 Allow-Credentials，这里显式关闭，避免任意来源携带凭证
        boolean allowAll = OriginMatcher.isAllowAll(origins);

        CorsConfiguration config = new CorsConfiguration();
        if (allowAll) {
            config.addAllowedOriginPattern("*");
        } else {
            origins.forEach(config::addAllowedOriginPattern);
        }
        config.setAllowCredentials(Boolean.TRUE.equals(corsProperties.getAllowCredentials()) && !allowAll);
        config.setAllowedMethods(corsProperties.getAllowedMethods());
        config.addAllowedHeader("*");
        config.setExposedHeaders(corsProperties.getExposedHeaders());
        config.setMaxAge(corsProperties.getMaxAge());

        UrlBasedCorsConfigurationSource configSource = new UrlBasedCorsConfigurationSource();
        configSource.registerCorsConfiguration("/**", config);

        FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(configSource));
        bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return bean;

    }

}
