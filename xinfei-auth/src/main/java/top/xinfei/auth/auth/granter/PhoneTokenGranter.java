package top.xinfei.auth.auth.granter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.BusinessException;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.auth.auth.AuthUserInfo;
import top.xinfei.auth.auth.TokenGranter;
import top.xinfei.auth.dto.TokenParameter;
import top.xinfei.auth.utils.TokenUtil;
import top.xinfei.resource.api.dto.ValidateDTO;
import top.xinfei.resource.api.feign.SmsClient;
import top.xinfei.user.api.cache.UserCache;
import top.xinfei.user.api.dto.CoreUserDTO;

import static top.xinfei.core.util.constants.XinfeiConstants.VALIDATE_SMS_CODE;
import static top.xinfei.auth.auth.granter.PhoneTokenGranter.GRANT_TYPE;


/**
 * 手机号登录默认实现类
 *
 * @author mr.g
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
                XinfeiAssert.notNull(result, XinfeiError.Business, "用户不存在");
                return result;
            }
        }
        return null;
    }

}
