package top.xinfei.auth.controller;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.NumberUtil;
import top.xinfei.core.util.support.mail.MailHelper;
import com.wf.captcha.SpecCaptcha;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import top.xinfei.auth.auth.TokenGranterBuilder;
import top.xinfei.auth.auth.granter.RefreshTokenGranter;
import top.xinfei.auth.dto.AuthInfo;
import top.xinfei.auth.dto.TokenParameter;
import top.xinfei.auth.utils.TokenUtil;
import top.xinfei.auth.vo.CaptchaVO;
import top.xinfei.auth.vo.ResetUserVO;
import top.xinfei.common.constants.CacheNames;
import top.xinfei.common.constants.ParamsConstants;
import top.xinfei.common.enums.LoginLimitEnum;
import top.xinfei.common.enums.UserTypeEnum;
import top.xinfei.common.validated.Mobile;
import top.xinfei.core.auth.dto.UserInfo;
import top.xinfei.core.auth.utils.JwtUtil;
import top.xinfei.core.auth.utils.ShieldUtil;
import top.xinfei.core.boot.argument.RequestSingleBody;
import top.xinfei.core.boot.controller.BaseController;
import top.xinfei.core.dbs.tenant.XinfeiTenantProperties;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.redis.cache.RedisService;
import top.xinfei.core.swagger.property.SwaggerProperties;
import top.xinfei.core.util.constants.XinfeiConstants;
import top.xinfei.core.util.constants.StringPool;
import top.xinfei.core.util.rsp.R;
import top.xinfei.core.util.utils.*;
import top.xinfei.resource.api.dto.SmsValidateDTO;
import top.xinfei.resource.api.feign.SmsClient;
import top.xinfei.system.api.cache.SystemCache;
import top.xinfei.system.api.cache.param.ParamCache;
import top.xinfei.system.api.dto.ClientDTO;
import top.xinfei.system.api.dto.TenantDTO;
import top.xinfei.user.api.cache.UserCache;
import top.xinfei.user.api.dto.CoreUserDTO;
import top.xinfei.user.api.feign.UserClient;

import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static top.xinfei.common.constants.CacheNames.TOKEN_USER_KEY;
import static top.xinfei.common.constants.ServiceCodeConstants.*;
import static top.xinfei.core.dbs.tenant.TenantConstant.DEFAULT_TENANT_CODE;
import static top.xinfei.core.dbs.tenant.TenantConstant.getExpireTime;

/**
 * 登录相关
 *
 * @author mr.g
 */
@Tag(name = "授权相关")
@Validated
@RestController
@RequestMapping("/auth")
@SecurityRequirement(name = SwaggerProperties.CLIENT)
@RequiredArgsConstructor
public class AuthController extends BaseController {

    private final RedisService redisService;
    private final XinfeiTenantProperties tenantProperties;
    private final TokenGranterBuilder granterBuilder;
    private final UserClient userClient;
    private final SmsClient smsClient;
    private final MailHelper mailHelper;

    private static final String VALIDATE_SMS_CODE = "validate";

    @Operation(summary = "用户登录",description = "Authorization（客户端识别码）：由clientCode+\":\"+clientSecret组成字符串后用base64编码后获得值，再由Basic +base64编码后的值组成客户端识别码； <br/>" +
            "&nbsp;&nbsp;&nbsp;clientCode和clientSecret的值由后端统一提供，不同的登录客户端值也不一样。<br/>" +
            "token如何使用：tokenType+\" \"+token组成的值要放到header；header头是xinfei-auth；具体写法如下；<br/>" +
            "&nbsp;&nbsp;&nbsp;xinfei-auth=tokenType+\" \"+token")
    @PostMapping(value = "/login",produces="application/json")
    public R<AuthInfo> login(@Valid @RequestBody TokenParameter parameter) {

        if (tenantProperties.getEnable()){
            XinfeiAssert.notEmpty(parameter.getTenantCode(),XinfeiError.Arg,TENANT_CODE_NOT_NULL);
            if (!Fc.equalsValue(DEFAULT_TENANT_CODE,parameter.getTenantCode())){
				TenantDTO tenant = SystemCache.getTenantByCode(parameter.getTenantCode());
                if (Fc.isNull(tenant)){
                    return R.notFind("租户不存在");
                }
                Date expireTime = getExpireTime(tenant.getLicenseKey());
                if (Fc.notNull(tenant.getExpireTime()) && Fc.notNull(expireTime) && DateUtil.compare(DateUtil.date(),expireTime) > 0){
                    return R.busFail("租户已过期");
                }
            }
        }

        parameter.setUserType(Fc.toStr(getRequest().getHeader(TokenUtil.USER_TYPE_HEADER_KEY), TokenUtil.DEFAULT_USER_TYPE));

		CoreUserDTO user = granterBuilder.getGranter(parameter.getGrantType()).grant(parameter);

        if (Fc.isNull(user) || Fc.isNull(user.getId())) {
            return R.fail(TokenUtil.USER_NOT_FOUND);
        }

        //判断单端登录
		ClientDTO client = SystemCache.getClientByClientCode(ShieldUtil.getClientCodeFromHeader());
        if (StringUtil.equalsIgnoreCase(client.getLoginLimit(), LoginLimitEnum.ONE.getValue())){
            Set<String> keys = redisService.keys(TOKEN_USER_KEY+user.getId()+ StringPool.COLON + StringPool.ASTERISK);
            keys.forEach(key->{
                Map<String,Object> map = (Map<String, Object>) redisService.valueOps().get(key);
                if (Fc.equalsValue(MapUtil.getStr(map,"client"),client.getClientCode())){
                    XinfeiAssert.createException(XinfeiError.RateLimit);
                }
            });
        } else if(StringUtil.equalsIgnoreCase(client.getLoginLimit(), LoginLimitEnum.SQUEEZE.getValue())){
            Set<String> keys = redisService.keys(TOKEN_USER_KEY+user.getId()+ StringPool.COLON + StringPool.ASTERISK);
            keys.forEach(key->{
                Map<String,Object> map = (Map<String, Object>) redisService.valueOps().get(key);
                if (Fc.equalsValue(MapUtil.getStr(map,"client"),client.getClientCode())){
                    String token = StringUtil.split(key,StringPool.COLON).get(4);
                    redisService.delete(CacheNames.TOKEN_URL_KEY+token);
                    redisService.delete(CacheNames.TOKEN_DATA_SCOPE_KEY+token);
                    redisService.delete(TOKEN_USER_KEY+user.getId()+ StringPool.COLON +token);
                }
            });
        }

        // 登录成功要刷新用户登录数据
        if (!Fc.equalsValue(parameter.getGrantType(), RefreshTokenGranter.GRANT_TYPE)){
            userClient.updateLoginCount(user.getId());
        }

        return R.data(TokenUtil.createAuthInfo(user));
    }

    @Operation(summary = "退出登录")
    @GetMapping(value = "/logout", produces="application/json")
    public R<String> loginOut(@Parameter(description = "用户ID",required = true) @NotNull(message = "用户ID不可为空") @RequestParam Long userId) {
        UserInfo user = ShieldUtil.getUser();
        if(Fc.notNull(user) && NumberUtil.equals(userId, user.getUserId())){
            getRequest().getSession().invalidate();
            redisService.delete(CacheNames.TOKEN_URL_KEY+ JwtUtil.getToken(getRequest()));
            redisService.delete(CacheNames.TOKEN_DATA_SCOPE_KEY+JwtUtil.getToken(getRequest()));
            redisService.delete(TOKEN_USER_KEY+userId+ StringPool.COLON +JwtUtil.getToken(getRequest()));
            String cookieToken = WebUtil.getCookieVal(XinfeiConstants.AUTH_HEADER);
            if (Fc.isNotBlank(cookieToken)){
                WebUtil.removeCookie(WebUtil.getResponse(), XinfeiConstants.AUTH_HEADER);
            }
		}
		return R.ok();
	}

    @Operation(summary = "获取验证码")
    @GetMapping("/captcha")
    public R<CaptchaVO> captcha() {
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 4);
        String verCode = specCaptcha.text().toLowerCase();
        String key = Fc.randomUUID();
        // 存入redis并设置过期时间为30分钟
        redisService.valueOps().set(CacheNames.CAPTCHA_KEY + key, verCode, 30L, TimeUnit.MINUTES);
        // 将key和base64返回给前端
        return R.data(new CaptchaVO().setKey(key).setImage(specCaptcha.toBase64()));
    }

    @Operation(summary = "发送手机验证码")
    @GetMapping(value = "/captcha/{phone}",produces="application/json")
    public R<Boolean> phoneCaptcha(@Parameter(description = "手机号", required = true) @Mobile @PathVariable("phone") String phone) {
		return smsClient.sendValidate(new SmsValidateDTO().setCode(VALIDATE_SMS_CODE).setPhone(phone));
    }

    @Operation(summary = "发送邮箱验证码")
    @GetMapping(value = "/sendEmailCode/{email}",produces="application/json")
    public R<String> sendEmailCode(@Parameter(description = "邮箱", required = true) @PathVariable("email") String email) {

        XinfeiAssert.isTrue(Validator.isEmail(email), XinfeiError.Business, "邮箱 不合法");

        String code = RandomUtil.random6Num();
        String msgId = mailHelper.sendText(email, "Xinfei邮件", "您得验证码："+code+",五分钟内有效");
        redisService.valueOps().set("email:"+email+":"+msgId, code ,5L, TimeUnit.MINUTES);
        return R.data(msgId);
    }

	@Operation(summary = "发送忘记密码链接")
	@PostMapping(value = "/sendForgetPasswordLink",produces="application/json")
	public R<ResetUserVO> sendForgetPasswordLink(@Parameter(description = "邮箱", required = true) @RequestSingleBody("email") String email,
												 @Parameter(description = "域名", required = true) @RequestSingleBody("domain") String domain,
												 @Parameter(description = "租户编码", required = true) @RequestSingleBody("tenantCode") String tenantCode) {
		XinfeiAssert.isTrue(Validator.isEmail(email), XinfeiError.Business, "邮箱 不合法");
		if (!ParamCache.getBoolean(ParamsConstants.IS_FORGET_PASSWORD,Boolean.FALSE)){
			return R.fail(NOT_OPEN_FORGET_PASSWORD);
		}

		R<CoreUserDTO> r = userClient.queryUserByEmail(email, tenantCode);
		if (r.isStatus() && r.getData() != null) {
			String msgId = mailHelper.sendHtml(email, "Xinfei邮件", "点击<a href='"+domain+"/auth/reset-password'>这里</a>重置密码，五分钟内有效");
			redisService.valueOps().set("email:"+r.getData().getId(), msgId ,5L, TimeUnit.MINUTES);
			return R.data(new ResetUserVO().setUserId(r.getData().getId()).setNickName(r.getData().getNickName()).setMsgId(msgId));
		}
		return r.isStatus() ? R.fail(EMAIL_NOT_FOUND_USER) : R.fail(r.getMessage());
	}

	@Operation(summary = "忘记密码")
	@PutMapping(value = "/forgetPassword")
	public R<Boolean> forgetPassword(@Parameter(description = "用户ID", required = true) @NotNull(message = "用户ID不可为空") @RequestSingleBody("userId") Long userId,
									 @Parameter(description = "新密码", required = true) @NotBlank(message = "新密码不可为空") @RequestSingleBody("password") String password,
									 @Parameter(description = "发送ID", required = true) @NotBlank(message = "发送ID不可为空") @RequestSingleBody("msgId") String msgLocalId) {
		if (!ParamCache.getBoolean(ParamsConstants.IS_FORGET_PASSWORD,Boolean.FALSE)){
			return R.fail(NOT_OPEN_FORGET_PASSWORD);
		}

		String msgId = redisService.valueOps(String.class).get("email:"+userId);
		XinfeiAssert.isTrue(Fc.isNotBlank(msgId), XinfeiError.Business, LINK_EXPIRE);
		XinfeiAssert.isTrue(Fc.equalsValue(msgId, msgLocalId), XinfeiError.Business, PASSWORD_RESET_DEVICE);

		return userClient.updatePasswordById(userId, password);
	}

    @Operation(summary = "用户注册")
    @PostMapping(value = "/register")
    public R<Long> register(@Validated @RequestBody CoreUserDTO coreUser) {

        if (!ParamCache.getBoolean(ParamsConstants.IS_REGISTER,Boolean.FALSE)){
            return R.fail(NOT_OPEN_REGISTER);
        }

        if (tenantProperties.getEnable()){
            XinfeiAssert.notEmpty(coreUser.getTenantCode(),XinfeiError.Arg,TENANT_CODE_NOT_NULL);
        }
        coreUser.setUserType(UserTypeEnum.USER_TYPE_GENERAL.getValue());

		CoreUserDTO user = UserCache.getUserByLoginId(coreUser.getLoginId(), coreUser.getTenantCode());
        if (Fc.notNull(user)){
            return R.fail(USER_EXIST);
        }

        coreUser.setRoleIds(Collections.singletonList(ParamCache.getLong(ParamsConstants.REGISTER_ROLE_ID)));
        return userClient.saveUser(coreUser);
    }

}
