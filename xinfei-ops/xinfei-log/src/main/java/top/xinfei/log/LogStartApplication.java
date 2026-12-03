package top.xinfei.log;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 日志服务启动入口
 *
 * @author mr.g
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"top.xinfei.*.api"})
public class LogStartApplication {

    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_LOG, LogStartApplication.class,args);
    }

}
