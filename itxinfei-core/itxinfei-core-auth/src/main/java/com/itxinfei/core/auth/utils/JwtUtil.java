package com.itxinfei.core.auth.utils;

import cn.hutool.core.util.URLUtil;
import io.jsonwebtoken.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import com.itxinfei.core.auth.properties.AuthProperties;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.constants.TokenConstant;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.SpringUtil;
import com.itxinfei.core.util.utils.StringUtil;
import com.itxinfei.core.util.utils.WebUtil;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.Map;

/**
 * JWT TOKEN 工具
 *
 * @author mr.g
 */
@Slf4j
public class JwtUtil {

    /**
     * token前缀长度
     **/
    public static Integer AUTH_LENGTH = TokenConstant.TOKEN_PREFIX.length()+1;

    /**
     * 解析令牌
     *
     * @author mr.g
     * @param token 令牌
     * @return 令牌解析结果
     */
    public static Claims parseJwt(@NonNull String token) {

        if(Fc.isBlank(token)){
            return null;
        }

        try {
            return Jwts.parser()
					.verifyWith(new SecretKeySpec(TokenConstant.JWT_BASE64_SECURITY, SignatureAlgorithm.HS256.getJcaName()))
					.build()
					.parseSignedClaims(token)
					.getPayload();
        } catch (ExpiredJwtException e) {
            log.debug("令牌已过期：{}", e.getMessage());
            return null;
        } catch (JwtException | IllegalArgumentException e) {
            // 签名不合法、格式错误、算法不符等非法令牌统一按“解析失败”处理，避免上层抛 500
            log.warn("非法令牌：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 解析获取最后的令牌
     *
     * @author mr.g
     * @param authToken 令牌
     * @return 去掉前缀后的令牌
     **/
    public static String parsingToken(@NonNull String authToken) {
        if (StringUtil.isNotBlank(authToken) && authToken.length() > AUTH_LENGTH && authToken.startsWith(TokenConstant.TOKEN_PREFIX)) {
            authToken = authToken.substring(AUTH_LENGTH);
            return authToken;
        }
        return StringPool.EMPTY;
    }

    /**
     * 从Web中获取令牌
     *
     * @author mr.g
     * @param request ServletRequest
     * @return 令牌
     */
    public static String getToken(HttpServletRequest request) {
        if (Fc.isNull(request)) {
            return null;
        }

        String auth = request.getHeader(ItxinfeiConstants.AUTH_HEADER);
        if (StringUtil.isNotBlank(auth)) {
            return parsingToken(auth);
        }

        AuthProperties properties = SpringUtil.getBean(AuthProperties.class);
        if (Fc.notNull(properties) && properties.getCookie()){
            String cookieVal = WebUtil.getCookieVal(request,ItxinfeiConstants.AUTH_HEADER);
            if (Fc.isNotBlank(cookieVal)){
                return cookieVal;
            }
        }

        String parameter = request.getParameter(ItxinfeiConstants.AUTH_HEADER);
        if (StringUtil.isNotBlank(parameter)) {
            return URLUtil.decode(parameter);
        }

        return StringPool.EMPTY;
    }

    /**
     * 创建令牌
     *
     * @author mr.g
     * @param param 令牌参数
     * @param expire 过期时间
     * @return 令牌
     */
    public static String createJwt(Map<String, Object> param, long expire) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        //生成签名密钥
        Key signingKey = new SecretKeySpec(TokenConstant.JWT_BASE64_SECURITY, signatureAlgorithm.getJcaName());

        //添加构成JWT的类
        JwtBuilder builder = Jwts.builder().setHeaderParam("Type", "JsonWebToken")
                .signWith(signatureAlgorithm, signingKey);

        //设置JWT参数
        param.forEach(builder::claim);

        Date exp = new Date(nowMillis + expire * 1000);
        builder.expiration(exp).notBefore(now);
		builder.id(Fc.toStr(param.get("id")));

        return builder.compact();
    }

}
