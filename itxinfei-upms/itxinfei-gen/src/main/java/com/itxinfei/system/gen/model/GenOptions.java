package com.itxinfei.system.gen.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 生成选项
 *
 * @author itxinfei
 */
@Data
public class GenOptions {

    /**
     * 是否租户实体
     **/
    private boolean tenant = true;

    /**
     * 是否逻辑删除
     **/
    private boolean logicDelete = true;

    /**
     * 是否生成启停接口
     **/
    private boolean enableSwitch = true;

    /**
     * 菜单 SQL 模式：FULL 完整 / MENU_ONLY 仅菜单
     **/
    private String menuSqlMode = "FULL";

    /**
     * 是否生成数据权限 SQL
     **/
    private boolean dataScope;

    /**
     * 需要授权的角色别名
     **/
    private List<String> grantRoles = new ArrayList<>(List.of("ADMIN"));

    /**
     * 角色授权租户
     **/
    private String grantTenantCode = "000000";
}
