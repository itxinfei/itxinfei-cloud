package com.itxinfei.system.gen.pojo;

import lombok.Data;

import java.util.List;

/**
 * 生成选项
 *
 * @author itxinfei
 */
@Data
public class GenOptionsBO {

    /**
     * 是否租户实体
     **/
    private Boolean tenant;

    /**
     * 是否逻辑删除
     **/
    private Boolean logicDelete;

    /**
     * 是否生成启停接口
     **/
    private Boolean enableSwitch;

    /**
     * 菜单 SQL 模式：FULL / MENU_ONLY
     **/
    private String menuSqlMode;

    /**
     * 是否生成数据权限 SQL
     **/
    private Boolean dataScope;

    /**
     * 授权角色别名
     **/
    private List<String> grantRoles;

    /**
     * 授权租户编码
     **/
    private String grantTenantCode;
}
