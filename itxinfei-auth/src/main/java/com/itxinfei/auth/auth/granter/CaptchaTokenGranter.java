package com.itxinfei.auth.auth.granter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.exception.throwable.BusinessException;
import com.itxinfei.core.redis.cache.RedisService;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.StringUtil;
import com.itxinfei.auth.auth.AuthUserInfo;
import com.itxinfei.auth.auth.TokenGranter;
import com.itxinfei.auth.dto.TokenParameter;
import com.itxinfei.auth.utils.TokenUtil;
import com.itxinfei.user.api.dto.CoreUserDTO;

import static com.itxinfei.auth.auth.granter.CaptchaTokenGranter.GRANT_TYPE;

/**
 * 验证码登录默认实现类
 *
 * @author 郭丁志
 **/
@Component(GRANT_TYPE)
public class CaptchaTokenGranter implements TokenGranter {

	public static final String GRANT_TYPE = "captcha";

	@Autowired
	private RedisService redisService;
	@Autowired
	private PasswordTokenGranter passwordTokenGranter;
	@Autowired(required = false)
	private AuthUserInfo authUserInfo;

	@Override
	public CoreUserDTO grant(TokenParameter tokenParameter) {

		String key = tokenParameter.getCaptchaKey();
		String code = tokenParameter.getCaptchaCode();
		// 获取验证码
		String redisCode = redisService.valueOps(String.class).get(CacheNames.CAPTCHA_KEY + key);
		// 判断验证码
		if (code == null || !StringUtil.equalsIgnoreCase(redisCode, code)) {
			throw new BusinessException(TokenUtil.CAPTCHA_NOT_CORRECT);
		}
		// 验证码一次性使用，校验通过后立即失效，避免被重复使用
		redisService.delete(CacheNames.CAPTCHA_KEY + key);

		if (Fc.notNull(authUserInfo)){
			if (Fc.isNoneBlank(tokenParameter.getLoginId(), tokenParameter.getPassWord())) {
				return authUserInfo.getCaptchaUserInfo(tokenParameter);
			}
		}else {
			return passwordTokenGranter.grant(tokenParameter);
		}

		return null;
	}
}
