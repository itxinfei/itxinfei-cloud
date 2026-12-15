package com.itxinfei.system.gen.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 表元数据
 *
 * @author itxinfei
 */
@Data
public class GenTable {

    /**
     * 表名
     **/
    private String tableName;

    /**
     * 表注释
     **/
    private String tableComment;

    /**
     * 类名
     **/
    private String className;

    /**
     * 变量名/路由名
     **/
    private String entityVar;

    /**
     * 目标模块名
     **/
    private String moduleName;

    /**
     * 菜单名称
     **/
    private String menuName;

    /**
     * 菜单编码
     **/
    private String menuCode;

    /**
     * 是否包含 tenant_code
     **/
    private boolean tenant;

    /**
     * 启停字段名（status/is_stop/is_enable），没有则为 null
     **/
    private String enableColumn;

    /**
     * 可做唯一校验的列名，没有则为 null
     **/
    private String uniqueColumn;

    /**
     * 主键字段名
     **/
    private String pkField = "id";

    /**
     * 主键 Java 类型
     **/
    private String pkJavaType = "Long";

    /**
     * 列
     **/
    private List<GenColumn> columns = new ArrayList<>();

    /**
     * 业务字段（排除主键与框架公共字段）
     **/
    public List<GenColumn> getBizColumns() {
        return columns.stream()
                .filter(column -> !column.isAuditColumn())
                .filter(column -> !column.isPrimaryKey())
                .filter(column -> !"byte[]".equals(column.getJavaType()))
                .collect(Collectors.toList());
    }

    /**
     * 列表展示字段
     **/
    public List<GenColumn> getListColumns() {
        return getBizColumns().stream().filter(GenColumn::isListFlag).collect(Collectors.toList());
    }

    /**
     * 查询条件字段
     **/
    public List<GenColumn> getQueryColumns() {
        return getBizColumns().stream().filter(GenColumn::isQueryFlag).collect(Collectors.toList());
    }

    /**
     * 表单字段
     **/
    public List<GenColumn> getFormColumns() {
        return getBizColumns().stream().filter(GenColumn::isFormFlag).collect(Collectors.toList());
    }

    /**
     * 字典字段
     **/
    public List<GenColumn> getDictColumns() {
        return getBizColumns().stream().filter(GenColumn::isDict).collect(Collectors.toList());
    }

    /**
     * 主键列
     **/
    public GenColumn getPkColumn() {
        return columns.stream().filter(GenColumn::isPrimaryKey).findFirst().orElse(null);
    }

    /**
     * 启停字段
     **/
    public GenColumn getEnableField() {
        if (enableColumn == null) {
            return null;
        }
        return columns.stream().filter(column -> Objects.equals(enableColumn, column.getColumnName())).findFirst().orElse(null);
    }

    /**
     * 是否有可用的启停字段
     **/
    public boolean isEnableSwitch() {
        return getEnableField() != null;
    }

    /**
     * 唯一校验字段
     **/
    public GenColumn getUniqueField() {
        if (uniqueColumn == null) {
            return null;
        }
        return columns.stream().filter(column -> Objects.equals(uniqueColumn, column.getColumnName())).findFirst().orElse(null);
    }

    /**
     * 是否有唯一校验字段
     **/
    public boolean isUniqueCheck() {
        return getUniqueField() != null;
    }
}
