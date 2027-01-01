package com.itxinfei.auth.auth.granter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.itxinfei.core.exception.throwable.BusinessException;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.auth.auth.AuthUserInfo;
import com.itxinfei.auth.auth.TokenGranter;
import com.itxinfei.auth.dto.TokenParameter;
import com.itxinfei.user.api.dto.CoreUserDTO;

import static com.itxinfei.auth.auth.granter.OtherCodeTokenGranter.GRANT_TYPE;


/**
 * 第三方Code登录
 *
 * @author itxinfei（心飞为你飞）
 **/
@Slf4j
@Component(GRANT_TYPE)
public class OtherCodeTokenGranter implements TokenGranter {
    public static final String GRANT_TYPE = "otherCode";

    @Autowired(required = false)
    private AuthUserInfo authUserInfo;

    @Override
    public CoreUserDTO grant(TokenParameter tokenParameter) {
        String otherCode = tokenParameter.getOtherCode();
        String tenantCode = tokenParameter.getTenantCode();
        if (Fc.isNotBlank(otherCode)) {

            if (!Fc.isNull(authUserInfo)){
                return authUserInfo.getOtherCodeUserInfo(tokenParameter);
            }else {
//                TbCoreUser result = UserCache.getUserByCode(otherCode,tenantCode);
//                return AuthUtil.toUserInfo(result);
                throw new BusinessException("暂不支持第三方验证码登录");
            }

        }
        return null;
    }

}
