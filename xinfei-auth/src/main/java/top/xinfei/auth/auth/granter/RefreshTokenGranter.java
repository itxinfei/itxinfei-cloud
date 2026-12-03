package top.xinfei.auth.auth.granter;

import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import top.xinfei.auth.auth.AuthUserInfo;
import top.xinfei.auth.auth.TokenGranter;
import top.xinfei.auth.dto.TokenParameter;
import top.xinfei.auth.utils.TokenUtil;
import top.xinfei.core.auth.utils.JwtUtil;
import top.xinfei.core.exception.throwable.XinfeiException;
import top.xinfei.core.util.constants.TokenConstant;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.user.api.cache.UserCache;
import top.xinfei.user.api.dto.CoreUserDTO;

import static top.xinfei.auth.auth.granter.RefreshTokenGranter.GRANT_TYPE;

/**
 * 刷新token默认实现类
 *
 * @author mr.g
 **/
@Component(GRANT_TYPE)
public class RefreshTokenGranter implements TokenGranter {

	public static final String GRANT_TYPE = "refresh_token";

	@Autowired(required = false)
	private AuthUserInfo authUserInfo;

	@Override
	public CoreUserDTO grant(TokenParameter tokenParameter) {
		String grantType = tokenParameter.getGrantType();
		String refreshToken = tokenParameter.getRefreshToken();
		//业务扩展字段
		String userType = tokenParameter.getUserType();
		if (Fc.isNoneBlank(grantType, refreshToken) && grantType.equals(TokenConstant.REFRESH_TOKEN)) {
			Claims claims = JwtUtil.parseJwt(refreshToken);
			if (Fc.isNull(claims)){
				throw new XinfeiException(HttpStatus.PROXY_AUTHENTICATION_REQUIRED.value(), TokenUtil.TOKEN_EXPIRED);
			}
			String tokenType = Fc.toStr(claims.get(TokenConstant.TOKEN_TYPE));
			if (tokenType.equals(TokenConstant.REFRESH_TOKEN)) {
				Long userId = Fc.toLong(claims.get(TokenConstant.USER_ID));

				if (!Fc.isNull(authUserInfo)){
					return authUserInfo.getRefreshUserInfo(userType,userId);
				}else {
					return UserCache.getById(userId);
				}
			}
		}
		return null;
	}

}
