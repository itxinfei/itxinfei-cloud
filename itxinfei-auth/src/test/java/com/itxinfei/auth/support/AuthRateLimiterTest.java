package com.itxinfei.auth.support;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ValueOperations;
import com.itxinfei.auth.properties.AuthLimitProperties;
import com.itxinfei.core.exception.throwable.ItxinfeiException;
import com.itxinfei.core.redis.cache.RedisService;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * {@link AuthRateLimiter} 单元测试
 *
 * @author mr.g
 */
@ExtendWith(MockitoExtension.class)
class AuthRateLimiterTest {

    @Mock
    private RedisService redisService;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private AuthLimitProperties properties;

    private AuthRateLimiter authRateLimiter;

    @BeforeEach
    void setUp() {
        properties = new AuthLimitProperties();
        authRateLimiter = new AuthRateLimiter(redisService, properties);
    }

    @Test
    @DisplayName("窗口内首次请求设置过期时间且放行")
    void firstRequestPass() {
        when(redisService.valueOps()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(1L);

        assertDoesNotThrow(() -> authRateLimiter.checkLogin("127.0.0.1", "admin"));
        verify(redisService).expire(anyString(), eq(60L), eq(TimeUnit.SECONDS));
    }

    @Test
    @DisplayName("达到阈值内不限制，超过阈值抛出限流异常")
    void overLimitReject() {
        when(redisService.valueOps()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(21L);
        when(redisService.getExpire(anyString(), eq(TimeUnit.SECONDS))).thenReturn(30L);

        ItxinfeiException exception = assertThrows(ItxinfeiException.class,
                () -> authRateLimiter.checkLogin("127.0.0.1", "admin"));
        assertTrue(exception.getMessage().contains("30"));
    }

    @Test
    @DisplayName("验证码使用独立的更严格阈值")
    void captchaLimit() {
        when(redisService.valueOps()).thenReturn(valueOperations);
        when(valueOperations.increment(anyString())).thenReturn(6L, 5L);
        when(redisService.getExpire(anyString(), eq(TimeUnit.SECONDS))).thenReturn(50L);

        assertThrows(ItxinfeiException.class, () -> authRateLimiter.checkCaptcha("phone", "13800000000"));
        assertDoesNotThrow(() -> authRateLimiter.checkCaptcha("email", "a@b.com"));
    }

    @Test
    @DisplayName("关闭频控后不访问Redis")
    void disabled() {
        properties.setEnabled(Boolean.FALSE);

        assertDoesNotThrow(() -> authRateLimiter.checkLogin("127.0.0.1", "admin"));
        verifyNoInteractions(redisService);
    }

    @Test
    @DisplayName("阈值为0表示不限制")
    void zeroThresholdDisabled() {
        properties.setLogin(new AuthLimitProperties.Rule(60L, 0));

        assertDoesNotThrow(() -> authRateLimiter.checkLogin("127.0.0.1", "admin"));
        verify(redisService, never()).valueOps();
        verify(redisService, never()).expire(anyString(), anyLong(), eq(TimeUnit.SECONDS));
    }
}
