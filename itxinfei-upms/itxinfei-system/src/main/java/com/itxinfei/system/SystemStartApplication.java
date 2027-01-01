package com.itxinfei.system;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.deploy.ItxinfeiApplication;

/**
 * 系统管理入口
 *
 * @author itxinfei（心飞为你飞）
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.itxinfei.*.api"})
public class SystemStartApplication {

    public static void main(String[] args) {
        ItxinfeiApplication.run(AppConstant.ITXINFEI_SYSTEM,SystemStartApplication.class,args);
    }

}
