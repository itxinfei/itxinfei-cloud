package com.itxinfei.admin;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.boot.config.ItxinfeiJacksonConfig;
import com.itxinfei.core.deploy.ItxinfeiApplication;
import com.itxinfei.core.log.config.SkywalkingConfig;

/**
 * spring boot admin启动入口
 *
 * @author itxinfei（心飞为你飞）
 */
@SpringBootApplication(
        exclude = {
			SkywalkingConfig.class,
			ItxinfeiJacksonConfig.class,
        }
)
@EnableAdminServer
public class AdminStartApplication {

    public static void main(String[] args) {
        ItxinfeiApplication.run(AppConstant.ITXINFEI_ADMIN, AdminStartApplication.class, args);
    }

}
