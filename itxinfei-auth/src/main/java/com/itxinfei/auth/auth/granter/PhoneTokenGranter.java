package com.itxinfei.auth.auth.granter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.BusinessException;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.auth.auth.AuthUserInfo;
import com.itxinfei.auth.auth.TokenGranter;
import com.itxinfei.auth.dto.TokenParameter;
import com.itxinfei.auth.utils.TokenUtil;
import com.itxinfei.resource.api.dto.ValidateDTO;
import com.itxinfei.resource.api.feign.SmsClient;
import com.itxinfei.user.api.cache.UserCache;
import com.itxinfei.user.api.dto.CoreUserDTO;

import static com.itxinfei.core.util.constants.ItxinfeiConstants.VALIDATE_SMS_CODE;
import static com.itxinfei.auth.auth.granter.PhoneTokenGranter.GRANT_TYPE;


/**
 * 手机号登录默认实现类
 *
 * @author itxinfei（心飞为你飞）
 */
@Component(GRANT_TYPE)
public class PhoneTokenGranter implements TokenGranter {

    public static final String GRANT_TYPE = "phone";

    @Autowired(required = false)
    private AuthUserInfo authUserInfo;
    @Autowired
    private SmsClient smsClient;

    @Override
    public CoreUserDTO grant(TokenParameter tokenParameter) {
        String phone = tokenParameter.getPhone();
        String phoneCode = tokenParameter.getPhoneCode();
        String tenantCode = tokenParameter.getTenantCode();
        if (!smsClient.validate(new ValidateDTO().setCode(VALIDATE_SMS_CODE).setPhone(phone).setPhoneCode(phoneCode)).isStatus()){
            throw new BusinessException(TokenUtil.PHONE_NOT_CORRECT);
        }

        if (Fc.isNotBlank(phone)) {

            if (!Fc.isNull(authUserInfo)){
                return authUserInfo.getPhoneUserInfo(tokenParameter);
            }else {
				CoreUserDTO result = UserCache.getUserByPhone(phone,tenantCode);
                ItxinfeiAssert.notNull(result, ItxinfeiError.Business, "用户不存在");
                return result;
            }
        }
        return null;
    }

}
