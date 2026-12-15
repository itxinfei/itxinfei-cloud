package com.itxinfei.core.util.cors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link OriginMatcher} 单元测试
 *
 * @author mr.g
 */
class OriginMatcherTest {

    private static final List<String> ORIGINS = List.of(
            "http://localhost:5777",
            "http://127.0.0.1:5777",
            "https://*.example.com");

    @Test
    @DisplayName("精确匹配白名单来源")
    void exactMatch() {
        assertTrue(OriginMatcher.matches(ORIGINS, "http://localhost:5777"));
        assertTrue(OriginMatcher.matches(ORIGINS, "http://127.0.0.1:5777"));
    }

    @Test
    @DisplayName("通配符匹配子域名来源")
    void wildcardMatch() {
        assertTrue(OriginMatcher.matches(ORIGINS, "https://admin.example.com"));
        assertTrue(OriginMatcher.matches(ORIGINS, "https://a.b.example.com"));
        assertFalse(OriginMatcher.matches(ORIGINS, "https://example.com"));
        assertFalse(OriginMatcher.matches(ORIGINS, "http://admin.example.com"));
    }

    @Test
    @DisplayName("非白名单来源不匹配")
    void rejectUnknownOrigin() {
        assertFalse(OriginMatcher.matches(ORIGINS, "https://evil.com"));
        assertFalse(OriginMatcher.matches(ORIGINS, "http://localhost:5778"));
        assertFalse(OriginMatcher.matches(ORIGINS, null));
        assertFalse(OriginMatcher.matches(ORIGINS, " "));
        assertFalse(OriginMatcher.matches(null, "http://localhost:5777"));
        assertFalse(OriginMatcher.matches(Collections.emptyList(), "http://localhost:5777"));
    }

    @Test
    @DisplayName("通配符 * 表示允许全部来源")
    void allowAll() {
        List<String> origins = new ArrayList<>();
        origins.add("*");
        assertTrue(OriginMatcher.matches(origins, "https://any.example.com"));
        assertTrue(OriginMatcher.isAllowAll(origins));
        assertFalse(OriginMatcher.isAllowAll(ORIGINS));
    }
}
