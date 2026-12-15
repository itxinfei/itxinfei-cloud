package com.itxinfei.auth.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 登录与验证码频控配置
 * <br> 默认阈值按「不影响正常登录」设置，可按部署规模调整或直接关闭 </br>
 *
 * @author mr.g
 */
@Data
@ConfigurationProperties("itxinfei.auth.limit")
public class AuthLimitProperties {

    /**
     * 是否启用频控
     */
    private Boolean enabled = Boolean.TRUE;

    /**
     * 登录频控：按 IP + 登录账号 计数
     */
    private Rule login = new Rule(60L, 20);

    /**
     * 验证码频控：按 手机号/邮箱 计数
     */
    private Rule captcha = new Rule(60L, 5);

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Rule {

        /**
         * 统计窗口，单位秒
         */
        private Long windowSeconds;

        /**
         * 窗口内允许的最大请求数
         */
        private Integer maxRequests;
    }
}
