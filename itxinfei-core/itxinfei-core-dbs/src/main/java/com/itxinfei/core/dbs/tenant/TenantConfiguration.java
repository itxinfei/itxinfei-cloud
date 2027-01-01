package com.itxinfei.core.dbs.tenant;

import com.mybatisflex.core.tenant.TenantFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import com.itxinfei.core.dbs.config.MybatisFlexConfig;

/**
 * 多租户配置
 *
 * @author itxinfei（心飞为你飞）
 * @date 2020-10-14 20:54
 */
@AutoConfiguration
@AutoConfigureBefore({MybatisFlexConfig.class})
@EnableConfigurationProperties({ItxinfeiTenantProperties.class})
public class TenantConfiguration {

    @Bean
    @ConditionalOnMissingBean({TenantFactory.class})
	@ConditionalOnProperty(value = {"itxinfei.tenant.enable"}, matchIfMissing = true)
    public TenantFactory tenantHandler(ItxinfeiTenantProperties properties) {
        return new ItxinfeiTenantHandler(properties);
    }

}
