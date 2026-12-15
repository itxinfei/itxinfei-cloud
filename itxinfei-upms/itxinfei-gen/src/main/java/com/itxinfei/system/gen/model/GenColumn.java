package com.itxinfei.system.gen.model;

import lombok.Data;

/**
 * 表字段元数据与生成本配置
 *
 * @author itxinfei
 */
@Data
public class GenColumn {

    /**
     * 列名
     **/
    private String columnName;

    /**
     * 列注释
     **/
    private String columnComment;

    /**
     * 列类型，如 varchar(100)
     **/
    private String columnType;

    /**
     * 数据类型，如 varchar
     **/
    private String dataType;

    /**
     * 是否可为空
     **/
    private boolean nullable;

    /**
     * 是否主键
     **/
    private boolean primaryKey;

    /**
     * 是否自增
     **/
    private boolean autoIncrement;

    /**
     * 长度
     **/
    private Integer length;

    /**
     * Java 类型
     **/
    private String javaType;

    /**
     * Java 字段名
     **/
    private String javaField;

    /**
     * 展示名称
     **/
    private String label;

    /**
     * 是否唯一索引列
     **/
    private boolean unique;

    /**
     * 查询方式：LIKE/EQ/LEFT_LIKE/RIGHT_LIKE/GT/GE/LT/LE
     **/
    private String queryType = "LIKE";

    /**
     * 是否作为查询条件
     **/
    private boolean queryFlag;

    /**
     * 是否出现在列表
     **/
    private boolean listFlag;

    /**
     * 是否出现在表单
     **/
    private boolean formFlag;

    /**
     * 表单组件
     **/
    private String formComponent;

    /**
     * 字典类型编码
     **/
    private String dictTypeCode;

    /**
     * 是否必填
     **/
    private boolean required;

    /**
     * TypeScript 类型
     **/
    private String tsType;

    /**
     * 是否框架公共字段（主键、审计字段、租户字段）
     **/
    private boolean auditColumn;

    /**
     * 是否租户字段
     **/
    private boolean tenantColumn;

    /**
     * 是否字符串类型
     **/
    public boolean isStringType() {
        return "String".equals(javaType);
    }

    /**
     * 是否数值类型
     **/
    public boolean isNumberType() {
        return "Long".equals(javaType) || "Integer".equals(javaType)
                || "BigDecimal".equals(javaType) || "Double".equals(javaType);
    }

    /**
     * 是否布尔类型
     **/
    public boolean isBooleanType() {
        return "Boolean".equals(javaType);
    }

    /**
     * 是否日期时间类型
     **/
    public boolean isDateType() {
        return "LocalDateTime".equals(javaType) || "LocalDate".equals(javaType) || "LocalTime".equals(javaType);
    }

    /**
     * 是否长文本
     **/
    public boolean isTextType() {
        return "Textarea".equals(formComponent);
    }

    /**
     * 是否配置了字典
     **/
    public boolean isDict() {
        return dictTypeCode != null && !dictTypeCode.isBlank();
    }

    /**
     * 日期选择器类型
     **/
    public String getPickerType() {
        return switch (javaType == null ? "" : javaType) {
            case "LocalDateTime" -> "datetime";
            case "LocalTime" -> "time";
            default -> "date";
        };
    }

    /**
     * 查询参数名（按仓库动态查询后缀约定）
     **/
    public String getQueryField() {
        String type = queryType == null ? "LIKE" : queryType;
        return switch (type) {
            case "EQ" -> javaField + "_eq";
            case "LEFT_LIKE" -> javaField + "_leftlike";
            case "RIGHT_LIKE" -> javaField + "_rightlike";
            case "GT" -> javaField + "_gt";
            case "GE" -> javaField + "_ge";
            case "LT" -> javaField + "_lt";
            case "LE" -> javaField + "_le";
            default -> javaField;
        };
    }

    /**
     * 字段名的大写下划线形式，用于常量
     **/
    public String getUpperSnakeName() {
        return javaField == null ? null : javaField.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase();
    }
}
