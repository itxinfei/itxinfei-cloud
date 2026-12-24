package com.itxinfei.boot.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.alibaba.fastjson2.JSON;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.auth.dto.UserInfo;
import com.itxinfei.core.auth.properties.AuthDefExculdesUrl;
import com.itxinfei.core.auth.properties.AuthProperties;
import com.itxinfei.core.auth.utils.JwtUtil;
import com.itxinfei.core.auth.utils.ShieldUtil;
import com.itxinfei.core.auth.utils.constant.RoleConstant;
import com.itxinfei.core.dbs.datascope.DataScope;
import com.itxinfei.core.deploy.property.ItxinfeiProperties;
import com.itxinfei.core.redis.cache.RedisService;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.constants.TokenConstant;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.core.util.utils.BeanUtil;
import com.itxinfei.core.util.utils.ChainMap;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.WebUtil;
import com.itxinfei.system.api.dto.DataScopeDTO;
import com.itxinfei.system.service.role.CoreDataScopeService;
import com.itxinfei.system.service.role.CoreFunctionService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.itxinfei.core.auth.utils.constant.RoleConstant.ANONYMOUS_ID;
import static com.itxinfei.core.auth.utils.constant.RoleConstant.ROOT_ID;
import static com.itxinfei.core.util.constants.ItxinfeiConstants.HEADER_MENU;


/**
 * @ClassName AuthFilter
 * @Description TODO BOOT项目鉴权登录
 * @Author itxinfei
 * @Date 2020-08-31 16:13
 * @Version 1.0
 */
@RequiredArgsConstructor
@Component
@Order(999)
@Slf4j
public class AuthFilter implements Filter {

    private final RedisService redisUtil;
    private final AuthProperties authProperties;
    private final ItxinfeiProperties itxinfeiProperties;
    private final CoreDataScopeService dataScopeService;
    private final CoreFunctionService coreFunctionService;

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    /** 测试环境是否需要进行权限验证 **/
    @Value("${itxinfei.test.is-login:false}")
    private boolean isLogin;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest)request;
//        开发环境不走鉴权，测试环境判断是否开启了鉴权
        if (Fc.equals(itxinfeiProperties.getEnv(), ItxinfeiConstants.DEV_CODE) || (Fc.equals(itxinfeiProperties.getEnv(), ItxinfeiConstants.TEST_CODE) && Fc.equals(isLogin,false))){
            chain.doFilter(request, response);
            return;
        }

        String currentPath = httpRequest.getServletPath();

        //不鉴权得URL
        if (isSkip(currentPath)){
            chain.doFilter(request, response);
            return;
        }

        String token = JwtUtil.getToken(httpRequest);
        if (Fc.isNotBlank(token)){

            if (!redisUtil.exist(CacheNames.TOKEN_URL_KEY + token)){
                R<String> responseData = R.print(HttpStatus.PROXY_AUTHENTICATION_REQUIRED.value(),"令牌已过期，请重新登录",false);
				((HttpServletResponse) response).setStatus(HttpStatus.UNAUTHORIZED.value());
                WebUtil.renderJson((HttpServletResponse) response,responseData);
                return;
            }

            UserInfo user = ShieldUtil.getUser(httpRequest);
            if (Fc.isNull(user) || !isAuthByToken(token, currentPath)) {
                R<String> responseData = R.print(HttpStatus.FORBIDDEN.value(),"请求未授权",false);
                WebUtil.renderJson((HttpServletResponse) response,responseData);
                return;
            }

            Object dataAuth = redisUtil.valueOps().get(CacheNames.TOKEN_DATA_SCOPE_KEY + token);
            Map<String,List> map = Fc.isNull(dataAuth) ? ChainMap.<String,List>create().build() : (Map<String, List>) dataAuth;
            chain.doFilter(addHeader(httpRequest, StringPool.EMPTY, JSON.toJSONString(map.getOrDefault(httpRequest.getHeader(HEADER_MENU), ListUtil.empty()))), response);
            return;
        }else {
            //白名单
            String ip = WebUtil.getIp(httpRequest);
            if (Fc.contains(authProperties.getWhileIp(),ip)){
                chain.doFilter(addHeader(httpRequest,ip, StringPool.EMPTY), response);
                return;
            }

            //匿名用户
            List<String> listUrl = coreFunctionService.getUrlsByRoleIds(Collections.singletonList(ANONYMOUS_ID), ShieldUtil.getClientCodeFromHeader());
            if(isAuth(listUrl, currentPath)){

                String menuCode = httpRequest.getHeader(HEADER_MENU);
                List<DataScope> dataScopes = null;
                if (Fc.isNotBlank(menuCode)){
                    List<DataScopeDTO> list = dataScopeService.getDataScopeByRoleAndMenu(Collections.singletonList(RoleConstant.ANONYMOUS_ID), menuCode);
                    dataScopes = BeanUtil.copyToList(list,DataScope.class);
                }

                chain.doFilter(addHeader(httpRequest, RoleConstant.ANONYMOUS, Fc.isNotEmpty(dataScopes)?JSON.toJSONString(dataScopes):StringPool.EMPTY), response);
                return;
            }
        }

        R<String> responseData = R.print(HttpStatus.UNAUTHORIZED.value(),"缺失令牌，鉴权失败",false);
        WebUtil.renderJson((HttpServletResponse) response,responseData);

    }

    /**
     * 是否拥有权限
     * @Author 心飞为你飞
     * @param token TOKEN
     * @param currentPath 请求地址
     * @return boolean
     **/
    private boolean isAuthByToken(String token,String currentPath){
        Object o = redisUtil.valueOps().get(CacheNames.TOKEN_URL_KEY + token);
        List<String> listUrl = Fc.isNull(o)?new ArrayList<>():(List<String>) o;
        return isAuth(listUrl, currentPath);
    }

    /**
     * 是否拥有权限
     * @Author 心飞为你飞
     * @param listUrl url
     * @param currentPath 请求地址
     * @return boolean
     **/
    private boolean isAuth(List<String> listUrl,String currentPath){
        if (CollUtil.safeContains(ShieldUtil.getUserRole(), ROOT_ID)){
            return Boolean.TRUE;
        }
        // BOOT模式下，去除请求路径中的服务前缀，以便与数据库中存储的权限URL匹配
        String normalizedPath = AppConstant.stripServicePrefix(currentPath);
        return listUrl.stream().anyMatch(pattern -> antPathMatcher.match(pattern, normalizedPath));
    }

    private boolean isSkip(String path) {
        // BOOT模式下去除服务前缀，统一使用无前缀路径匹配跳过规则
        String normalizedPath = AppConstant.stripServicePrefix(path);
        return AuthDefExculdesUrl.getExculudesUrl().stream().anyMatch(pattern -> antPathMatcher.match(pattern, normalizedPath))
                || authProperties.getSkipUrl().stream().anyMatch(pattern -> antPathMatcher.match(pattern, normalizedPath));
    }

    private ServletRequest addHeader(HttpServletRequest request,String value, String dataScope) {
        MutableHttpServletRequest mutableRequest = new MutableHttpServletRequest(request);
        mutableRequest.putHeader(TokenConstant.PASS_HEADER_NAME, value);
        mutableRequest.putHeader(TokenConstant.DATA_SCOPE_NAME,dataScope);
        return mutableRequest;
    }

}
