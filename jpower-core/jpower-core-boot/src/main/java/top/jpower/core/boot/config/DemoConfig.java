package top.jpower.core.boot.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.filter.OrderedFilter;
import org.springframework.context.annotation.Bean;
import top.jpower.core.boot.config.properties.DemoProperties;
import top.jpower.core.boot.filter.DemoRequestFilter;

import java.util.function.UnaryOperator;

/**
 * 演示环境接口拦截配置。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "jpower.demo", name = "enable", havingValue = "true")
@EnableConfigurationProperties(DemoProperties.class)
public class DemoConfig {

    @Bean
    public FilterRegistrationBean<DemoRequestFilter> demoRequestFilter(
            DemoProperties properties,
            @Qualifier("demoRequestPathNormalizer") ObjectProvider<UnaryOperator<String>> pathNormalizer) {
        FilterRegistrationBean<DemoRequestFilter> registration =
                new FilterRegistrationBean<>(new DemoRequestFilter(properties,
                        pathNormalizer.getIfAvailable(UnaryOperator::identity)));
        registration.setOrder(OrderedFilter.REQUEST_WRAPPER_FILTER_MAX_ORDER + 1);
        return registration;
    }
}
