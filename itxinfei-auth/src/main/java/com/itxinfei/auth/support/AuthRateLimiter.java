package com.itxinfei.auth.support;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import com.itxinfei.auth.properties.AuthLimitProperties;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiException;
import com.itxinfei.core.redis.cache.RedisService;
import com.itxinfei.core.util.utils.Fc;

import java.util.concurrent.TimeUnit;

/**
 * 登录与验证码频控
 * <br> 使用 Redis 固定窗口计数，默认阈值宽松，可通过 itxinfei.auth.limit 调整或关闭 </br>
 *
 * @author mr.g
 */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(AuthLimitProperties.class)
public class AuthRateLimiter {

    /** 频控KEY前缀 **/
    private static final String KEY_PREFIX = "itxinfei:auth:limit:";

    private final RedisService redisService;
    private final AuthLimitProperties authLimitProperties;

    /**
     * 登录频控
     *
     * @param ip 请求IP
     * @param loginId 登录账号
     */
    public void checkLogin(String ip, String loginId) {
        check("login", Fc.toStr(ip, "unknown") + ":" + Fc.toStr(loginId, "unknown"), authLimitProperties.getLogin());
    }

    /**
     * 验证码发送频控
     *
     * @param scene 场景（phone、email）
     * @param target 手机号或邮箱
     */
    public void checkCaptcha(String scene, String target) {
        check(scene, Fc.toStr(target, "unknown"), authLimitProperties.getCaptcha());
    }

    /**
     * 计数并校验
     *
     * @param scene 场景
     * @param target 计数目标
     * @param rule 频控规则
     */
    void check(String scene, String target, AuthLimitProperties.Rule rule) {
        if (!Boolean.TRUE.equals(authLimitProperties.getEnabled())
                || rule == null || rule.getMaxRequests() == null || rule.getMaxRequests() <= 0) {
            return;
        }

        long window = rule.getWindowSeconds() == null || rule.getWindowSeconds() <= 0 ? 60L : rule.getWindowSeconds();
        String key = KEY_PREFIX + scene + ":" + target;

        Long count = redisService.valueOps().increment(key);
        if (count != null && count == 1L) {
            redisService.expire(key, window, TimeUnit.SECONDS);
        }

        if (count != null && count > rule.getMaxRequests()) {
            Long expire = redisService.getExpire(key, TimeUnit.SECONDS);
            long wait = expire == null || expire <= 0 ? window : expire;
            log.warn("触发频控：scene={}，target={}，count={}", scene, target, count);
            throw new ItxinfeiException(ItxinfeiError.RateLimit.getCode(), "操作过于频繁，请" + wait + "秒后再试");
        }
    }
}
