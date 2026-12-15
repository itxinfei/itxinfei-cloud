package com.itxinfei.system.gen.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 代码生成器配置
 * <p>
 * 使用独立的 FreeMarker Configuration 渲染代码模板，不复用 Spring MVC 的视图配置。
 *
 * @author itxinfei
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(GenProperties.class)
public class GenConfiguration {

    /**
     * 代码模板渲染配置
     **/
    @Bean("genFreeMarkerConfiguration")
    public freemarker.template.Configuration genFreeMarkerConfiguration() {
        freemarker.template.Configuration configuration =
                new freemarker.template.Configuration(freemarker.template.Configuration.VERSION_2_3_32);
        configuration.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "gen/templates");
        configuration.setDefaultEncoding("UTF-8");
        // 雪花 ID 为 19 位 Long，禁止千分位格式化
        configuration.setNumberFormat("computer");
        configuration.setTemplateExceptionHandler(freemarker.template.TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);
        return configuration;
    }
}
