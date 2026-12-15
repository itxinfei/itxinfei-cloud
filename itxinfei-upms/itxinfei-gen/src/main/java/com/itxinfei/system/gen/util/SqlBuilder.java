package com.itxinfei.system.gen.util;

import cn.hutool.core.util.IdUtil;
import com.itxinfei.system.gen.model.GenConfig;
import com.itxinfei.system.gen.model.GenFunctionRow;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单/权限 SQL 上下文构建
 *
 * @author itxinfei
 */
public final class SqlBuilder {

    /**
     * 按钮
     **/
    public static final int TYPE_BTN = 0;

    /**
     * 菜单
     **/
    public static final int TYPE_MENU = 1;

    /**
     * 接口
     **/
    public static final int TYPE_INTERFACE = 2;

    private SqlBuilder() {
    }

    /**
     * 构建菜单与按钮行，菜单 SQL 模板只负责渲染
     *
     * @param config 生成配置
     * @return 功能行（菜单永远在第一位）
     **/
    public static List<GenFunctionRow> buildFunctions(GenConfig config) {
        List<GenFunctionRow> rows = new ArrayList<>();
        String menuCode = config.getMenuCode();
        rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), config.getMenuName(),
                menuCode, TYPE_MENU, config.getMenuUrl(), config.getSort()));

        if (!config.isMenuSqlFull()) {
            return rows;
        }

        String apiPath = config.getApiPath();
        rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), "列表",
                menuCode + "_LIST", TYPE_INTERFACE, apiPath + "/list", 0));
        rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), "详情",
                menuCode + "_DETAIL", TYPE_BTN, apiPath + "/get/{id}", 0));
        rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), "新增",
                menuCode + "_ADD", TYPE_BTN, apiPath + "/add", 0));
        rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), "修改",
                menuCode + "_UPDATE", TYPE_BTN, apiPath + "/update", 0));
        rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), "删除",
                menuCode + "_DELETE", TYPE_BTN, apiPath + "/delete", 0));
        if (config.isEnableSwitch()) {
            rows.add(new GenFunctionRow(IdUtil.getSnowflakeNextId(), "启用停用",
                    menuCode + "_ENABLE", TYPE_BTN, apiPath + "/enable/{id}", 0));
        }
        return rows;
    }

    /**
     * 数据权限编码
     **/
    public static String dataScopeCode(GenConfig config) {
        return config.getMenuCode() + "_ORG";
    }

    /**
     * 数据权限 Mapper 方法全限定名
     **/
    public static String dataScopeClass(GenConfig config) {
        return config.getPackageName() + ".dbs.dao.mapper." + config.getClassName() + "Mapper.selectPage";
    }

    /**
     * 拼接 SQL 字符串字面量，单引号转义
     **/
    public static String quote(String value) {
        if (value == null) {
            return "NULL";
        }
        return "'" + value.replace("'", "''") + "'";
    }
}
