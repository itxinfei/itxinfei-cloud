package top.xinfei.resource.api.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.util.rsp.R;
import top.xinfei.resource.api.dto.SmsValidateDTO;
import top.xinfei.resource.api.dto.ValidateDTO;

import static top.xinfei.core.util.constants.ReturnConstants.RECODE_SYSTEM;

/**
 * @author mr.g
 */
@Slf4j
@Component
public class SmsClientFallback implements FallbackFactory<SmsClient> {
    @Override
    public SmsClient create(Throwable cause) {
        return new SmsClient() {

            @Override
            public R<Boolean> sendValidate(SmsValidateDTO smsValidateDTO) {
				XinfeiAssert.createException(XinfeiError.Rpc, RECODE_SYSTEM, cause.getMessage());
                return R.fail("短信发送失败");
            }

            @Override
            public R<Boolean> validate(ValidateDTO validateDTO) {
				XinfeiAssert.createException(XinfeiError.Rpc, RECODE_SYSTEM, cause.getMessage());
				return R.fail("短信验证失败");
            }
        };
    }
}
