package com.itxinfei.system.gen.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 菜单/按钮/接口行
 *
 * @author itxinfei
 */
@Data
@AllArgsConstructor
public class GenFunctionRow {

    /**
     * 主键（雪花 ID）
     **/
    private long id;

    /**
     * 名称
     **/
    private String name;

    /**
     * 权限编码
     **/
    private String code;

    /**
     * 功能类型：0 按钮、1 菜单、2 接口
     **/
    private int functionType;

    /**
     * 资源地址
     **/
    private String url;

    /**
     * 排序
     **/
    private int sort;

    /**
     * SQL 字面量中的名称（单引号转义）
     **/
    public String getSqlName() {
        return name == null ? "" : name.replace("'", "''");
    }
}
