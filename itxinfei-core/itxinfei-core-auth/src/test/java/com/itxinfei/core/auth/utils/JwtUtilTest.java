package com.itxinfei.core.auth.utils;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.itxinfei.core.auth.properties.AuthProperties;
import com.itxinfei.core.util.constants.TokenConstant;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link JwtUtil} 单元测试
 *
 * @author mr.g
 */
class JwtUtilTest {

    /**
     * 构建令牌参数
     */
    private Map<String, Object> tokenParam() {
        Map<String, Object> param = new HashMap<>(4);
        param.put("id", "1234567890");
        param.put("userId", 1234567890L);
        param.put("loginId", "admin");
        return param;
    }

    @Test
    @DisplayName("创建令牌后可以解析出原始声明")
    void createAndParseJwt() {
        String token = JwtUtil.createJwt(tokenParam(), 60L);
        assertNotNull(token);

        Claims claims = JwtUtil.parseJwt(token);
        assertNotNull(claims);
        assertEquals("1234567890", claims.getId());
        assertEquals("admin", claims.get("loginId"));
        assertEquals(1234567890L, ((Number) claims.get("userId")).longValue());
        assertNotNull(claims.getExpiration());
        assertNotNull(claims.getNotBefore());
        assertTrue(claims.getExpiration().after(claims.getNotBefore()));
    }

    @Test
    @DisplayName("过期令牌解析返回null")
    void parseExpiredJwt() {
        String token = JwtUtil.createJwt(tokenParam(), -10L);
        assertNull(JwtUtil.parseJwt(token));
    }

    @Test
    @DisplayName("非法令牌解析返回null而不是抛出异常")
    void parseIllegalJwt() {
        assertNull(JwtUtil.parseJwt("not-a-jwt"));
        assertNull(JwtUtil.parseJwt("a.b.c"));
        assertNull(JwtUtil.parseJwt(" "));
    }

    @Test
    @DisplayName("篡改令牌签名后解析失败")
    void parseTamperedJwt() {
        String token = JwtUtil.createJwt(tokenParam(), 60L);
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertNull(JwtUtil.parseJwt(tampered));
    }

    @Test
    @DisplayName("令牌前缀可被正确剥离")
    void parsingToken() {
        assertEquals("abc", JwtUtil.parsingToken("itxinfei abc"));
        assertEquals("", JwtUtil.parsingToken("abc"));
        assertEquals("", JwtUtil.parsingToken(""));
    }

    @Test
    @DisplayName("未配置 jwt-secret 时回退到内置默认密钥")
    void signKeyFallback() {
        assertArrayEquals(TokenConstant.JWT_BASE64_SECURITY, JwtUtil.signKey(null));
        assertArrayEquals(TokenConstant.JWT_BASE64_SECURITY, JwtUtil.signKey(new AuthProperties()));
        AuthProperties blank = new AuthProperties();
        blank.setJwtSecret(" ");
        assertArrayEquals(TokenConstant.JWT_BASE64_SECURITY, JwtUtil.signKey(blank));
    }

    @Test
    @DisplayName("配置 jwt-secret 后使用配置的密钥")
    void signKeyFromProperties() {
        AuthProperties properties = new AuthProperties();
        properties.setJwtSecret("itxinfei-unit-test-secret-0123456789abcdef");
        assertArrayEquals(properties.getJwtSecret().getBytes(StandardCharsets.UTF_8), JwtUtil.signKey(properties));
    }
}
