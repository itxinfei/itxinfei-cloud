package com.itxinfei.core.boot.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.task.ThreadPoolTaskExecutorBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 异步请求支持配置。
 *
 * @author itxinfei（心飞为你飞）
 */
@AutoConfiguration(before = TaskExecutionAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class AsyncSupportConfig implements WebMvcConfigurer {

    private final ApplicationContext applicationContext;

    public AsyncSupportConfig(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 补齐 Spring Boot 约定的 {@code applicationTaskExecutor}，命名与别名保持与框架一致，
     * 同时供 Spring MVC 异步处理与 {@code @Async} 复用。
     * <p>
     * 仅当容器中不存在同名 Bean 时才创建：若 Spring Boot 已正常装配则直接复用，避免 Bean 名称冲突。
     *
     * @param builder Spring Boot 提供的线程池构建器，已应用 {@code spring.task.execution.*} 配置
     * @return org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor 异步任务线程池
     */
    @Bean(name = {TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME, "taskExecutor"})
    @ConditionalOnMissingBean(name = TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME)
    public ThreadPoolTaskExecutor applicationTaskExecutor(ThreadPoolTaskExecutorBuilder builder) {
        return builder.build();
    }

    /**
     * 显式为 Spring MVC 指定异步任务执行器，替代默认的 {@code SimpleAsyncTaskExecutor}。
     *
     * @param configurer 异步支持配置器
     */
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        String beanName = TaskExecutionAutoConfiguration.APPLICATION_TASK_EXECUTOR_BEAN_NAME;
        if (applicationContext.containsBean(beanName)) {
            configurer.setTaskExecutor(applicationContext.getBean(beanName, AsyncTaskExecutor.class));
        }
    }

}
