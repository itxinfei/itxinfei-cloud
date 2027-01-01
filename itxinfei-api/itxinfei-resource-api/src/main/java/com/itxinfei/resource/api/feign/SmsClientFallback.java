package com.itxinfei.resource.api.feign;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.resource.api.dto.SmsValidateDTO;
import com.itxinfei.resource.api.dto.ValidateDTO;

import static com.itxinfei.core.util.constants.ReturnConstants.RECODE_SYSTEM;

/**
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Component
public class SmsClientFallback implements FallbackFactory<SmsClient> {
    @Override
    public SmsClient create(Throwable cause) {
        return new SmsClient() {

            @Override
            public R<Boolean> sendValidate(SmsValidateDTO smsValidateDTO) {
				ItxinfeiAssert.createException(ItxinfeiError.Rpc, RECODE_SYSTEM, cause.getMessage());
                return R.fail("短信发送失败");
            }

            @Override
            public R<Boolean> validate(ValidateDTO validateDTO) {
				ItxinfeiAssert.createException(ItxinfeiError.Rpc, RECODE_SYSTEM, cause.getMessage());
				return R.fail("短信验证失败");
            }
        };
    }
}
