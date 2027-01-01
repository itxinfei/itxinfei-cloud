package com.itxinfei.core.asterisk.deploy;

import com.google.auto.service.AutoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import com.itxinfei.core.asterisk.properties.AsteriskAmiProperties;
import com.itxinfei.core.deploy.service.DeployService;
import com.itxinfei.core.util.utils.ChainMap;
import com.itxinfei.core.util.utils.Fc;

import java.util.Map;

/**
 * 启动初始化 asterisk
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@AutoService(DeployService.class)
public class AsteriskDeployServiceImpl implements DeployService {

    @Override
    public void deploy(SpringApplication builder, ConfigurableEnvironment properties, String appName, String profile) {

        AsteriskAmiProperties amiProperties = properties.getProperty("asterisk.ami", AsteriskAmiProperties.class);
        if (Fc.isNotEmpty(amiProperties)) {
            Map<String, Object> map = ChainMap.<String, Object>create()
                    .put("camel.component.asterisk.enabled", true)
                    .put("camel.component.asterisk.host", amiProperties.getHost())
                    .put("camel.component.asterisk.port", amiProperties.getPort())
                    .put("camel.component.asterisk.username", amiProperties.getUsername())
                    .put("camel.component.asterisk.password", amiProperties.getPassword())
                    .map();

            properties.getPropertySources().addLast(new MapPropertySource("asteriskDeployService", map));
        }
    }

}
