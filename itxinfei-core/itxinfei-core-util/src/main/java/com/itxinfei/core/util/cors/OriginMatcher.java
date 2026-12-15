package com.itxinfei.core.util.cors;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 跨域来源匹配
 * <br> 支持精确匹配与通配符匹配（如 https://*.example.com） </br>
 *
 * @author mr.g
 */
public final class OriginMatcher {

    private static final String ALL = "*";

    private static final Map<String, Pattern> PATTERN_CACHE = new ConcurrentHashMap<>();

    private OriginMatcher() {
    }

    /**
     * 来源是否命中白名单
     *
     * @param patterns 白名单
     * @param origin 请求来源
     * @return 是否命中
     */
    public static boolean matches(Collection<String> patterns, String origin) {
        if (origin == null || origin.isBlank() || patterns == null) {
            return false;
        }
        for (String item : patterns) {
            if (item == null || item.isBlank()) {
                continue;
            }
            String pattern = item.trim();
            if (ALL.equals(pattern) || pattern.equalsIgnoreCase(origin)) {
                return true;
            }
            if (pattern.indexOf('*') >= 0
                    && PATTERN_CACHE.computeIfAbsent(pattern, OriginMatcher::toPattern).matcher(origin).matches()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 是否允许全部来源
     *
     * @param patterns 白名单
     * @return 是否允许全部来源
     */
    public static boolean isAllowAll(Collection<String> patterns) {
        if (patterns == null) {
            return false;
        }
        return patterns.stream().anyMatch(item -> item != null && ALL.equals(item.trim()));
    }

    private static Pattern toPattern(String pattern) {
        StringBuilder regex = new StringBuilder();
        for (String part : pattern.split("\\*", -1)) {
            if (!regex.isEmpty()) {
                regex.append(".*");
            }
            if (!part.isEmpty()) {
                regex.append(Pattern.quote(part));
            }
        }
        return Pattern.compile("^" + regex + "$", Pattern.CASE_INSENSITIVE);
    }
}
