package com.itxinfei.core.auth.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.itxinfei.core.auth.utils.constant.RoleConstant;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link RoleGrantUtil} 单元测试
 *
 * @author mr.g
 */
class RoleGrantUtilTest {

    @Test
    @DisplayName("超级管理员可以授予超级管理员角色")
    void rootCanGrantRoot() {
        assertTrue(RoleGrantUtil.canGrant(true, List.of(RoleConstant.ROOT_ID, 3L)));
    }

    @Test
    @DisplayName("非超级管理员不能授予超级管理员角色")
    void notRootCanNotGrantRoot() {
        assertFalse(RoleGrantUtil.canGrant(false, List.of(RoleConstant.ROOT_ID)));
        assertFalse(RoleGrantUtil.canGrant(false, List.of(RoleConstant.ROOT_ID, 3L)));
    }

    @Test
    @DisplayName("非超级管理员可以授予普通角色")
    void notRootCanGrantNormalRole() {
        assertTrue(RoleGrantUtil.canGrant(false, List.of(3L, 4L)));
    }

    @Test
    @DisplayName("清空角色时无需校验")
    void emptyRoleIds() {
        assertTrue(RoleGrantUtil.canGrant(false, Collections.emptyList()));
        assertTrue(RoleGrantUtil.canGrant(false, null));
    }
}
