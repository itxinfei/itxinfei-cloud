package top.xinfei.boot;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 单体版本启动器，运行此模块即可启动整个系统
 *
 * @author mr.g
 **/
@SpringBootApplication(scanBasePackages = "top.xinfei")
@EnableFeignClients(basePackages = "top.xinfei.*.api")
public class BootStartApplication {
    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_BOOT, BootStartApplication.class, args);
    }
}