package com.itxinfei.core.redis.deploy;

import com.google.auto.service.AutoService;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import com.itxinfei.core.deploy.service.DeployService;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.utils.Fc;

import java.util.Collections;

/**
 * 启动初始化
 *
 * @author itxinfei（心飞为你飞）
 * @date 2024-11-7 22:50
 */
@AutoService(DeployService.class)
public class RedisServiceImpl implements DeployService {

    @Override
    public void deploy(SpringApplication builder, ConfigurableEnvironment properties, String appName, String profile) {
        if (Fc.equalsValue(profile, ItxinfeiConstants.PROD_CODE)){
			properties.getPropertySources()
					.addLast(new MapPropertySource("redisDeploy", Collections.singletonMap("itxinfei.redis.log", false)));
        }
    }

}
