package com.itxinfei.gateway;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.deploy.ItxinfeiApplication;

/**
 * 网关启动
 *
 * @author itxinfei（心飞为你飞）
 **/
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        ItxinfeiApplication.run(AppConstant.ITXINFEI_GATEWAY, GatewayApplication.class, args);
    }

}
