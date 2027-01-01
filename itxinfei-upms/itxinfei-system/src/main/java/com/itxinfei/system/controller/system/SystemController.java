package com.itxinfei.system.controller.system;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.itxinfei.common.constants.ParamsConstants;
import com.itxinfei.core.boot.controller.BaseController;
import com.itxinfei.core.dbs.tenant.ItxinfeiTenantProperties;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.core.util.utils.ChainMap;
import com.itxinfei.system.api.cache.param.ParamCache;

import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static com.itxinfei.core.auth.utils.constant.RoleConstant.ANONYMOUS_ID;
import static com.itxinfei.core.auth.utils.constant.RoleConstant.ROOT_ID;

/**
 * 系统设置控制器
 * 
 * @author itxinfei（心飞为你飞）
 */
@Tag(name = "系统设置")
@RestController
@RequestMapping("/core/system")
@RequiredArgsConstructor
public class SystemController extends BaseController {

    private final ItxinfeiTenantProperties tenantProperties;

    @Operation(summary = "前端配置")
    @GetMapping(value = "/configure" , produces = APPLICATION_JSON_VALUE)
    public R<Map<String,Object>> configure(){
        return R.data(ChainMap.<String,Object>create()
				.put("anonymousRoleId", ANONYMOUS_ID)
				.put("rootRoleId", ROOT_ID)
				.put("menuCodeHeader", ItxinfeiConstants.HEADER_MENU)
				.put("tenantCodeHeader", ItxinfeiConstants.HEADER_TENANT)
                .put("languageCodeHeader", ItxinfeiConstants.I18N_KEY)
                .put("enableTenant", tenantProperties.getEnable())
                .put("enableRegister", ParamCache.getBoolean(ParamsConstants.IS_REGISTER,Boolean.FALSE))
                .put("enableForgetPassword", ParamCache.getBoolean(ParamsConstants.IS_FORGET_PASSWORD,Boolean.FALSE))
				.build());
    }

}
