package com.itxinfei.system.gen.model;

import com.itxinfei.system.gen.config.GenProperties;
import lombok.Data;

import java.util.List;

/**
 * 预览与下载共用的生成配置（无状态）
 *
 * @author itxinfei
 */
@Data
public class GenConfig {

    /**
     * 目标模块
     **/
    private GenProperties.Module module;

    /**
     * 表名
     **/
    private String tableName;

    /**
     * 表注释
     **/
    private String tableComment;

    /**
     * 基础包名
     **/
    private String packageName;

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
    private int sort;

    /**
     * 作者
     **/
    private String author;

    /**
     * 入参对象后缀
     **/
    private String inputSuffix = "BO";

    /**
     * 生成选项
     **/
    private GenOptions options = new GenOptions();

    /**
     * 表元数据
     **/
    private GenTable table;

    /**
     * 模块根目录
     **/
    public String getModuleRoot() {
        return "itxinfei-upms/itxinfei-" + module.getName();
    }

    /**
     * 接口基础路径
     **/
    public String getApiBase() {
        return module.getApiBase();
    }

    /**
     * 前端视图目录
     **/
    public String getViewDir() {
        return module.getViewDir();
    }

    /**
     * 前端 API 前缀环境变量
     **/
    public String getApiPrefixEnv() {
        return module.getApiPrefixEnv();
    }

    /**
     * 业务接口路径
     **/
    public String getApiPath() {
        return getApiBase() + "/" + entityVar;
    }

    /**
     * 菜单地址
     **/
    public String getMenuUrl() {
        return getApiPath();
    }

    /**
     * 菜单组件路径
     **/
    public String getMenuRoute() {
        return "/" + getViewDir() + "/" + entityVar + "/index";
    }

    /**
     * 小写下划线名称，用于语言文件与权限编码
     **/
    public String getSnakeName() {
        return entityVar.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    /**
     * 是否租户模式
     **/
    public boolean isTenant() {
        return options.isTenant();
    }

    /**
     * 是否生成启停接口
     **/
    public boolean isEnableSwitch() {
        return options.isEnableSwitch() && table.isEnableSwitch();
    }

    /**
     * 菜单 SQL 模式
     **/
    public String getMenuSqlMode() {
        return options.getMenuSqlMode() == null ? "FULL" : options.getMenuSqlMode();
    }

    /**
     * 是否完整菜单 SQL
     **/
    public boolean isMenuSqlFull() {
        return "FULL".equalsIgnoreCase(getMenuSqlMode());
    }

    /**
     * 业务字段
     **/
    public List<GenColumn> getBizColumns() {
        return table.getBizColumns();
    }

    /**
     * 列表字段
     **/
    public List<GenColumn> getListColumns() {
        return table.getListColumns();
    }

    /**
     * 查询字段
     **/
    public List<GenColumn> getQueryColumns() {
        return table.getQueryColumns();
    }

    /**
     * 表单字段
     **/
    public List<GenColumn> getFormColumns() {
        return table.getFormColumns();
    }

    /**
     * 字典字段
     **/
    public List<GenColumn> getDictColumns() {
        return table.getDictColumns();
    }

    /**
     * 启停字段
     **/
    public GenColumn getEnableField() {
        return table.getEnableField();
    }

    /**
     * 唯一校验字段
     **/
    public GenColumn getUniqueField() {
        return table.getUniqueField();
    }

    /**
     * 是否生成唯一校验
     **/
    public boolean isUniqueCheck() {
        return table.isUniqueCheck();
    }

    /**
     * 主键字段
     **/
    public String getPkField() {
        return table.getPkField();
    }

    /**
     * 主键类型
     **/
    public String getPkJavaType() {
        return table.getPkJavaType();
    }
}
