package com.itxinfei.core.auth.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import com.itxinfei.core.auth.properties.AuthProperties;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.StringUtil;

/**
 * JWT 密钥启动检查
 * <br> 未配置 itxinfei.auth.jwt-secret 时回退到内置演示密钥，非开发环境启动输出安全告警 </br>
 *
 * @author mr.g
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties({AuthProperties.class})
public class JwtSecretAutoConfiguration {

    @Bean
    public ApplicationRunner jwtSecretWarner(AuthProperties authProperties, Environment environment) {
        return args -> {
            if (StringUtil.isNotBlank(authProperties.getJwtSecret())) {
                return;
            }
            String env = Fc.toStr(environment.getProperty("itxinfei.env"), String.join(",", environment.getActiveProfiles()));
            if (Fc.equalsValue(ItxinfeiConstants.DEV_CODE, env)) {
                log.info("当前使用内置默认 JWT 密钥（开发环境）。上线前请配置 itxinfei.auth.jwt-secret，轮换步骤见 BACKEND-REVIEW.md");
                return;
            }
            log.warn("========================================================================");
            log.warn("安全告警：未配置 itxinfei.auth.jwt-secret，当前使用源码内置的演示 JWT 密钥（环境：{}）", Fc.isBlank(env) ? "unknown" : env);
            log.warn("内置密钥随源码公开，任何人可伪造令牌；请在 Nacos 或环境变量中配置独立随机密钥后重启全部服务");
            log.warn("密钥轮换步骤见仓库根目录 BACKEND-REVIEW.md「JWT 密钥外置与轮换」");
            log.warn("========================================================================");
        };
    }
}
