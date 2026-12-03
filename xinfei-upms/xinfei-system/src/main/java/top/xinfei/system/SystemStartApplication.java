package top.xinfei.system;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 系统管理入口
 *
 * @author mr.g
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"top.xinfei.*.api"})
public class SystemStartApplication {

    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_SYSTEM,SystemStartApplication.class,args);
    }

}
