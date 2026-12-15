package com.itxinfei.system.gen.pojo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 预览与下载共用的生成配置入参
 *
 * @author itxinfei
 */
@Data
public class GenConfigBO {

    /**
     * 表名
     **/
    @NotBlank(message = "表名不可为空")
    private String tableName;

    /**
     * 目标模块
     **/
    private String moduleName;

    /**
     * 类名
     **/
    private String className;

    /**
     * 变量名
     **/
    private String entityVar;

    /**
     * 菜单名称
     **/
    private String menuName;

    /**
     * 菜单编码
     **/
    private String menuCode;

    /**
     * 父菜单编码
     **/
    private String parentMenuCode;

    /**
     * 客户端编码
     **/
    private String clientCode;

    /**
     * 菜单图标
     **/
    private String icon;

    /**
     * 菜单排序
     **/
    private Integer sort;

    /**
     * 作者
     **/
    private String author;

    /**
     * 生成选项
     **/
    private GenOptionsBO options;

    /**
     * 列配置
     **/
    @Valid
    private List<GenColumnBO> columns;
}
