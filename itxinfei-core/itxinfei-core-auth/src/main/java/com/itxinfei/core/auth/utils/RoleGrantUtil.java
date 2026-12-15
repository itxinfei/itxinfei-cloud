package com.itxinfei.core.auth.utils;

import com.itxinfei.core.auth.utils.constant.RoleConstant;

import java.util.Collection;

/**
 * 角色授予校验
 * <br> 超级管理员角色只能由超级管理员授予，避免拥有「设置角色」权限的普通账号自我提权 </br>
 *
 * @author mr.g
 */
public final class RoleGrantUtil {

    private RoleGrantUtil() {
    }

    /**
     * 是否可以授予指定角色
     *
     * @param currentUserIsRoot 当前登录用户是否为超级管理员
     * @param roleIds 待授予的角色ID
     * @return 是否可以授予
     */
    public static boolean canGrant(boolean currentUserIsRoot, Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return true;
        }
        return currentUserIsRoot || !roleIds.contains(RoleConstant.ROOT_ID);
    }
}
