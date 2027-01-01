package com.itxinfei.user;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.deploy.ItxinfeiApplication;

/**
 * 用户管理入口
 *
 * @author itxinfei（心飞为你飞）
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.itxinfei.*.api"})
public class UserStartApplication {

    public static void main(String[] args) {
        ItxinfeiApplication.run(AppConstant.ITXINFEI_USER,UserStartApplication.class,args);
    }

}


