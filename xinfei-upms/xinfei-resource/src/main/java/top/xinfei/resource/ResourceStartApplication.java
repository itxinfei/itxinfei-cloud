package top.xinfei.resource;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.deploy.XinfeiApplication;

/**
 * 资源服务启动类
 * <p>
 * 文件管理微服务的启动入口
 * </p>
 *
 * @author mr.g
 */
@SpringBootApplication
@EnableFeignClients(basePackages = {"top.xinfei.*.api"})
public class ResourceStartApplication {

    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_RESOURCE, ResourceStartApplication.class,args);
    }

}
