package com.itxinfei.log;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.deploy.ItxinfeiApplication;

/**
 * 日志服务启动入口
 *
 * @author itxinfei（心飞为你飞）
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"com.itxinfei.*.api"})
public class LogStartApplication {

    public static void main(String[] args) {
        ItxinfeiApplication.run(AppConstant.ITXINFEI_LOG, LogStartApplication.class,args);
    }

}
