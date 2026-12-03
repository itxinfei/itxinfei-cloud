package top.xinfei.core.log.filter;

import cn.hutool.core.date.TimeInterval;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.xinfei.core.log.property.XinfeiLogProperties;
import top.xinfei.core.util.utils.DateUtil;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.core.util.utils.StringUtil;
import top.xinfei.core.util.utils.WebUtil;

import java.io.IOException;
import java.util.List;

/**
 * 接口请求日志过滤器
 *
 * @author mr.g
 */
@Slf4j
@RequiredArgsConstructor
public class RequestLoggingFilter extends HttpFilter {

    private final XinfeiLogProperties logProperties;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        XinfeiLogProperties.Request config = logProperties.getRequest();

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