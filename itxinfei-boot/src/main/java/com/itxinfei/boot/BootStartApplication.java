package com.itxinfei.boot;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.deploy.ItxinfeiApplication;

/**
 * 单体版本启动器，运行此模块即可启动整个系统
 *
 * @author itxinfei（心飞为你飞）
 **/
@SpringBootApplication(scanBasePackages = "com.itxinfei")
@EnableFeignClients(basePackages = "com.itxinfei.*.api")
public class BootStartApplication {
    public static void main(String[] args) {
        ItxinfeiApplication.run(AppConstant.ITXINFEI_BOOT, BootStartApplication.class, args);
    }
}