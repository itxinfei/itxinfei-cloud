package top.xinfei.auth;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 登录服务入口
 *
 * @author mr.g
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"top.xinfei.*.api"})
public class AuthStartApplication {
    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_AUTH,AuthStartApplication.class,args);
    }
}
