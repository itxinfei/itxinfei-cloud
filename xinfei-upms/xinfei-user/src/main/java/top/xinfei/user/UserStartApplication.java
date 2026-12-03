package top.xinfei.user;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 用户管理入口
 *
 * @author mr.g
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"top.xinfei.*.api"})
public class UserStartApplication {

    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_USER,UserStartApplication.class,args);
    }

}


