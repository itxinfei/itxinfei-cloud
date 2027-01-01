package com.itxinfei.core.nacos.deploy;

import com.google.auto.service.AutoService;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import com.itxinfei.core.deploy.service.DeployService;
import com.itxinfei.core.nacos.constants.NacosConstants;

import java.util.Collections;

/**
 * Nacos默认配置
 *
 * @author itxinfei（心飞为你飞）
 */
@AutoService(DeployService.class)
public class NacosServiceImpl implements DeployService {

    @Override
    public void deploy(SpringApplication builder, ConfigurableEnvironment properties, String appName, String profile) {
		properties.getPropertySources().addLast(new MapPropertySource("nacosService", Collections.singletonMap("spring.cloud.nacos.config.file-extension", NacosConstants.FILE_EXTENSION)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

}
