package top.jpower.core.boot.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 演示环境 HTTP 接口拦截配置。
 */
@Data
@ConfigurationProperties(prefix = "jpower.demo")
public class DemoProperties {

    /** 是否开启演示环境拦截。 */
    private boolean enable = false;

    /** 放行的接口路径，支持 Ant 路径模式。 */
    private List<String> skipUrl = new ArrayList<>();
}
