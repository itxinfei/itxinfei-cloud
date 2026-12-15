package com.itxinfei.gateway.gateway.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConverters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.cors.reactive.CorsUtils;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;
import com.itxinfei.core.util.cors.CorsProperties;
import com.itxinfei.core.util.cors.OriginMatcher;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 跨域
 * <br> 只对白名单来源返回跨域头，配置项为 itxinfei.cors.allowed-origins </br>
 *
 * @author mr.g
 */
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(CorsProperties.class)
public class CorsConfig {

    private final CorsProperties corsProperties;

    /**
     * @Author 郭丁志
     * @Description attention:简单跨域就是GET，HEAD和POST请求，但是POST请求的"Content-Type"只能是application/x-www-form-urlencoded, multipart/form-data 或 text/plain
     *              反之，就是非简单跨域，此跨域有一个预检机制，说直白点，就是会发两次请求，一次OPTIONS请求，一次真正的请求
     * @Date 14:55 2020-08-27
     **/
    @Bean
    public WebFilter corsFilter() {
        return (ctx, chain) -> {
            ServerHttpRequest request = ctx.getRequest();
            if (!CorsUtils.isCorsRequest(request)) {
                return chain.filter(ctx);
            }

            ServerHttpResponse response = ctx.getResponse();
            String origin = request.getHeaders().getOrigin();
            // 只允许白名单内的来源跨域：预检直接拒绝，普通请求不返回跨域头由浏览器拦截响应
            if (!OriginMatcher.matches(corsProperties.getAllowedOrigins(), origin)) {
                if (request.getMethod() == HttpMethod.OPTIONS) {
                    response.setStatusCode(HttpStatus.FORBIDDEN);
                    return Mono.empty();
                }
                return chain.filter(ctx);
            }

            HttpHeaders headers = response.getHeaders();
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin);
            headers.set(HttpHeaders.VARY, HttpHeaders.ORIGIN);
            headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, String.join(",", corsProperties.getAllowedMethods()));

            List<String> requestHeaders = request.getHeaders().getAccessControlRequestHeaders();
            if (requestHeaders != null && !requestHeaders.isEmpty()) {
                headers.setAccessControlAllowHeaders(requestHeaders);
            }
            List<String> exposedHeaders = corsProperties.getExposedHeaders();
            if (exposedHeaders != null && !exposedHeaders.isEmpty()) {
                headers.setAccessControlExposeHeaders(exposedHeaders);
            }
            // 配置了 * 时浏览器会忽略 Allow-Credentials，这里显式不再返回，避免任意来源携带凭证
            if (Boolean.TRUE.equals(corsProperties.getAllowCredentials()) && !OriginMatcher.isAllowAll(corsProperties.getAllowedOrigins())) {
                headers.set(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true");
            }
            headers.set(HttpHeaders.ACCESS_CONTROL_MAX_AGE, String.valueOf(corsProperties.getMaxAge()));

            if (request.getMethod() == HttpMethod.OPTIONS) {
                response.setStatusCode(HttpStatus.OK);
                return Mono.empty();
            }
            return chain.filter(ctx);
        };
    }

    /**
     * @author 郭丁志
     * @Description // 手动注入feign得转换器
     * @date 18:54 2020/8/30 0030
     */
    @Bean
    @ConditionalOnMissingBean
    public HttpMessageConverters messageConverters(ObjectProvider<HttpMessageConverter<?>> converters) {
        return new HttpMessageConverters(converters.orderedStream().collect(Collectors.toList()));
    }

}
