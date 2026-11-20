package top.jpower.core.boot.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import top.jpower.core.boot.config.properties.DemoProperties;
import top.jpower.core.util.rsp.R;
import top.jpower.core.util.utils.BeanUtil;
import top.jpower.core.util.utils.Fc;
import top.jpower.core.util.utils.WebUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.function.UnaryOperator;

/**
 * 演示环境允许 GET 请求和白名单接口进入业务处理。
 */
public class DemoRequestFilter extends OncePerRequestFilter {

    private final DemoProperties properties;
    private final UnaryOperator<String> pathNormalizer;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public DemoRequestFilter(DemoProperties properties) {
        this(properties, UnaryOperator.identity());
    }

    public DemoRequestFilter(DemoProperties properties, UnaryOperator<String> pathNormalizer) {
        this.pathNormalizer = pathNormalizer;
        this.properties = BeanUtil.copyProperties(properties, DemoProperties.class);
        if (Fc.isEmpty(this.properties.getSkipUrl())) {
            this.properties.setSkipUrl(new ArrayList<>());
        }
        this.properties.getSkipUrl().add("/auth/**");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String method = request.getMethod();
        if (HttpMethod.GET.matches(method) || isSkipped(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (HttpMethod.HEAD.matches(method)) {
            // HEAD 没有响应体，通过 HTTP 状态告知客户端请求已被拒绝。
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        WebUtil.renderJson(response, R.fail("演示环境不可操作"));
    }

    private boolean isSkipped(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        String pathInfo = request.getPathInfo();
        String path = pathInfo == null ? servletPath : servletPath + pathInfo;
        String normalizedPath = pathNormalizer.apply(path);

        return properties.getSkipUrl().stream().anyMatch(pattern ->
                pathMatcher.match(pattern, normalizedPath) || pathMatcher.match(pattern, path));
    }
}
