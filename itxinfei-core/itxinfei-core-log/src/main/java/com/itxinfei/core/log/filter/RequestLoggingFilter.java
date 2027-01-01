package com.itxinfei.core.log.filter;

import cn.hutool.core.date.TimeInterval;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.itxinfei.core.log.property.ItxinfeiLogProperties;
import com.itxinfei.core.util.utils.DateUtil;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.StringUtil;
import com.itxinfei.core.util.utils.WebUtil;

import java.io.IOException;
import java.util.List;

/**
 * 接口请求日志过滤器
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@RequiredArgsConstructor
public class RequestLoggingFilter extends HttpFilter {

    private final ItxinfeiLogProperties logProperties;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        ItxinfeiLogProperties.Request config = logProperties.getRequest();

        // 未开启、异步请求或命中排除路径，直接放行
        if (!config.isEnable() || request.isAsyncStarted() || excludeUrl(config.getExcludes(), request.getServletPath())) {
            chain.doFilter(request, response);
            return;
        }

        // 请求进入日志
        log.info(">>> 请求开始 | {} {} | query={} | ip={}",
                request.getMethod(), request.getRequestURI(), request.getQueryString(), WebUtil.getIp(request));

        TimeInterval timeInterval = DateUtil.timer();
        timeInterval.start();

        try {
            chain.doFilter(request, response);
        } finally {
            log.info("<<< 请求结束 | {} {} | 状态码={} | 耗时={}",
                    request.getMethod(), request.getRequestURI(), response.getStatus(), timeInterval.intervalPretty());
        }
    }

    private boolean excludeUrl(List<String> list, String url) {
        if (Fc.isEmpty(list)) {
            return false;
        }
        for (String pattern : list) {
            if (Fc.isNotBlank(pattern) && Fc.isNotBlank(url) && !Fc.equalsValue(url, "/")) {
                if (StringUtil.wildcardEquals(pattern, url)) {
                    return true;
                }
            }
        }
        return false;
    }
}