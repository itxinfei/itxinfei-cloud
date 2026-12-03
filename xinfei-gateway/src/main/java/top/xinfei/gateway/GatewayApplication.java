package top.xinfei.gateway;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 网关启动
 *
 * @author mr.g
 **/
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_GATEWAY, GatewayApplication.class, args);
    }

}
