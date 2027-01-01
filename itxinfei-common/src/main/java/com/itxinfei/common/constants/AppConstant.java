package com.itxinfei.common.constants;

import lombok.Data;
import com.itxinfei.core.auth.utils.constant.ClientNameConstant;
import com.itxinfei.core.exception.enums.constants.LogConstant;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 服务名常量
 *
 * @author itxinfei（心飞为你飞）
 **/
@Data
public class AppConstant implements LogConstant, ClientNameConstant {

    /** 项目名称 **/
    public static final String ITXINFEI = "itxinfei";

    /** spring boot admin **/
    public static final String ITXINFEI_ADMIN = ITXINFEI + "-admin";

    /** swagger聚合文档 **/
    public static final String ITXINFEI_DOC = ITXINFEI + "-doc";

    /** 日志服务 **/
    public static final String ITXINFEI_LOG = ITXINFEI + "-log";

    /** 网关模块名称 **/
    public static final String ITXINFEI_GATEWAY = ITXINFEI + "-gateway";

    /** 系统模块名称 **/
    public static final String ITXINFEI_SYSTEM = ITXINFEI + "-system";

    /** 鉴权模块 **/
    public static final String ITXINFEI_AUTH = ITXINFEI + "-auth";

    /** 用户模块 **/
    public static final String ITXINFEI_USER = ITXINFEI + "-user";

    /** 文件模块名称 **/
    public static final String ITXINFEI_RESOURCE = ITXINFEI + "-resource";

    /**
     * 单体模块
     **/
    public static final String ITXINFEI_BOOT = ITXINFEI + "-boot";

    /**
     * BOOT模式下服务前缀与包名的映射关系。
     * key: 包名前缀（用于匹配Controller所在包）
     * value: 对应的URL路径前缀（服务名称）
     */
    public static final Map<String, String> SERVICE_PREFIX_MAP;

    static {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("com.itxinfei.system", ITXINFEI_SYSTEM);
        map.put("com.itxinfei.user", ITXINFEI_USER);
        map.put("com.itxinfei.resource", ITXINFEI_RESOURCE);
        map.put("com.itxinfei.log", ITXINFEI_LOG);
        map.put("com.itxinfei.auth", ITXINFEI_AUTH);
        SERVICE_PREFIX_MAP = Collections.unmodifiableMap(map);
    }

    /**
     * 从请求路径中去除BOOT模式下的服务前缀。
     * 用于BOOT模式下将实际请求路径（如 /itxinfei-system/core/xxx）
     * 转换为权限匹配路径（如 /core/xxx），以便与数据库中存储的权限URL匹配。
     *
     * @param path 原始请求路径
     * @return 去除服务前缀后的路径
     */
    public static String stripServicePrefix(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        for (String prefix : SERVICE_PREFIX_MAP.values()) {
            String prefixWithSlash = "/" + prefix;
            if (path.startsWith(prefixWithSlash)) {
                return path.substring(prefixWithSlash.length());
            }
        }
        return path;
    }

    @Override
    public String getItxinfeiLog() {
        return ITXINFEI_LOG;
    }

    @Override
    public String getItxinfeiSystem() {
        return ITXINFEI_SYSTEM;
    }
}
