package com.itxinfei.core.util.cors;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 跨域配置
 * <br> 网关与单体形态共用，只对白名单内的来源返回跨域响应头，避免任意 Origin 反射配合 credentials 带来的跨站读取风险 </br>
 *
 * @author mr.g
 */
@Data
@ConfigurationProperties("itxinfei.cors")
public class CorsProperties {

    /**
     * 允许跨域的来源，支持通配符（如 https://*.example.com）；配置 * 表示允许全部来源，此时不会返回 Allow-Credentials
     */
    private List<String> allowedOrigins = new ArrayList<>(List.of(
            "http://localhost:5173",
            "http://127.0.0.1:5173",
            "http://localhost:5174",
            "http://127.0.0.1:5174",
            "http://localhost:5777",
            "http://127.0.0.1:5777",
            "http://localhost:5778",
            "http://127.0.0.1:5778",
            "http://localhost:5555",
            "http://127.0.0.1:5555",
            "http://localhost:8080",
            "http://127.0.0.1:8080"));

    /**
     * 允许跨域的请求方法
     */
    private List<String> allowedMethods = new ArrayList<>(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"));

    /**
     * 允许前端读取的响应头
     */
    private List<String> exposedHeaders = new ArrayList<>(List.of("*"));

    /**
     * 是否允许携带凭证（cookie）；当 allowedOrigins 配置为 * 时强制不生效
     */
    private Boolean allowCredentials = Boolean.TRUE;

    /**
     * 预检结果缓存秒数
     */
    private Long maxAge = 3600L;
}
