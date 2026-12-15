package com.itxinfei.system.gen.metadata;

import java.util.Locale;

/**
 * 数据库类型到 Java/前端类型的映射
 *
 * @author itxinfei
 */
public final class JavaTypeMapper {

    private JavaTypeMapper() {
    }

    /**
     * 数据库类型转 Java 类型
     **/
    public static String javaType(String dataType, String columnType) {
        String type = dataType == null ? "" : dataType.toLowerCase(Locale.ROOT);
        String fullType = columnType == null ? "" : columnType.toLowerCase(Locale.ROOT);
        return switch (type) {
            case "bigint" -> "Long";
            case "int", "integer", "mediumint", "smallint" -> "Integer";
            case "tinyint" -> fullType.startsWith("tinyint(1)") ? "Boolean" : "Integer";
            case "bit" -> fullType.startsWith("bit(1)") ? "Boolean" : "Integer";
            case "decimal", "numeric" -> "BigDecimal";
            case "float", "double" -> "Double";
            case "datetime", "timestamp" -> "LocalDateTime";
            case "date" -> "LocalDate";
            case "time" -> "LocalTime";
            case "blob", "tinyblob", "mediumblob", "longblob", "binary", "varbinary" -> "byte[]";
            default -> "String";
        };
    }

    /**
     * Java 类型转 TypeScript 类型（Long 由后端序列化为字符串）
     **/
    public static String tsType(String javaType) {
        return switch (javaType) {
            case "Long" -> "string";
            case "Integer", "Double", "BigDecimal" -> "number";
            case "Boolean" -> "boolean";
            case "byte[]" -> "string";
            default -> "string";
        };
    }

    /**
     * 表单组件
     **/
    public static String formComponent(String dataType, String javaType) {
        String type = dataType == null ? "" : dataType.toLowerCase(Locale.ROOT);
        if ("byte[]".equals(javaType)) {
            return null;
        }
        if ("text".equals(type) || "mediumtext".equals(type) || "longtext".equals(type)
                || "tinytext".equals(type) || "json".equals(type)) {
            return "Textarea";
        }
        return switch (javaType) {
            case "Boolean" -> "Switch";
            case "LocalDateTime", "LocalDate" -> "DatePicker";
            case "LocalTime" -> "TimePicker";
            case "Integer", "Long", "BigDecimal", "Double" -> "InputNumber";
            default -> "Input";
        };
    }

    /**
     * 是否数值类型
     **/
    public static boolean isNumeric(String javaType) {
        return "Integer".equals(javaType) || "Long".equals(javaType)
                || "BigDecimal".equals(javaType) || "Double".equals(javaType);
    }

    /**
     * 是否日期类型
     **/
    public static boolean isDate(String javaType) {
        return "LocalDateTime".equals(javaType) || "LocalDate".equals(javaType) || "LocalTime".equals(javaType);
    }
}
