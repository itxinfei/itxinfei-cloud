package com.itxinfei.core.dbs.config;

import com.alibaba.druid.support.jakarta.WebStatFilter;
import com.alibaba.druid.support.jakarta.StatViewServlet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import com.itxinfei.core.dbs.config.properties.DruidProperties;
import com.itxinfei.core.util.utils.Fc;

/**
 * 连接池配置
 *
 * @author mr.g
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(DruidProperties.class)
public class DruidConfig {

    /**
     * 主要实现web监控的配置处理
     * <br> 未配置登录账号密码时不注册监控页，避免匿名访问数据源、SQL、Session 等信息 </br>
     *
     * @param druidProperties 配置文件
     * @return
     */
    @Bean
    public ServletRegistrationBean<StatViewServlet> druidServlet(DruidProperties druidProperties) {
        if (Fc.isBlank(druidProperties.getLoginUsername()) || Fc.isBlank(druidProperties.getLoginPassword())) {
            log.warn("未配置 itxinfei.druid.login-username/login-password，Druid 监控页已关闭");
            return null;
        }
        ServletRegistrationBean<StatViewServlet> servletRegistrationBean = new ServletRegistrationBean<>(
                //表示进行druid监控的配置处理操作
                new StatViewServlet(), "/druid/*");
        //白名单
        if (Fc.isNotBlank(druidProperties.getAllow())){
            servletRegistrationBean.addInitParameter("allow", druidProperties.getAllow());
        }
        //黑名单
        if (Fc.isNotBlank(druidProperties.getDeny())){
            servletRegistrationBean.addInitParameter("deny", druidProperties.getDeny());
        }
        //用户名
        servletRegistrationBean.addInitParameter("loginUsername", druidProperties.getLoginUsername());
        //密码
        servletRegistrationBean.addInitParameter("loginPassword", druidProperties.getLoginPassword());
        //是否可以重置数据源，默认关闭
        servletRegistrationBean.addInitParameter("resetEnable", Fc.toStr(Fc.toBool(druidProperties.getResetEnable())));
        return servletRegistrationBean;

    }

    /**
     * 监控
     *
     * @author mr.g
     */
    @Bean
    public FilterRegistrationBean<WebStatFilter> filterRegistrationBean() {
        FilterRegistrationBean<WebStatFilter> filterRegistrationBean = new FilterRegistrationBean<>(new WebStatFilter());
        //所有请求进行监控处理
        filterRegistrationBean.addUrlPatterns("/*");
        //排除
        filterRegistrationBean.addInitParameter("exclusions", "/static/*,*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*");
        return filterRegistrationBean;
    }

}
