package top.xinfei.admin;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.boot.config.XinfeiJacksonConfig;
import top.xinfei.core.deploy.XinfeiApplication;
import top.xinfei.core.log.config.SkywalkingConfig;

/**
 * spring boot admin启动入口
 *
 * @author mr.g
 */
@SpringBootApplication(
        exclude = {
			SkywalkingConfig.class,
			XinfeiJacksonConfig.class,
        }
)
@EnableAdminServer
public class AdminStartApplication {

    public static void main(String[] args) {
        XinfeiApplication.run(AppConstant.XINFEI_ADMIN, AdminStartApplication.class, args);
    }

}
