package com.itxinfei.system.gen.util;

import java.util.Set;

/**
 * 代码生成器常量与命名工具
 *
 * @author itxinfei
 */
public final class NameUtils {

    /**
     * Java 保留字，冲突时字段名追加 Field
     **/
    private static final Set<String> JAVA_KEYWORDS = Set.of(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
            "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
            "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
            "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp",
            "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void",
            "volatile", "while", "true", "false", "null", "record", "var", "yield"
    );

    private static final Set<String> TYPE_SUFFIXES = Set.of(
            "BO", "VO", "DTO", "DO", "PO", "Entity", "Mapper", "Dao", "Service", "Controller"
    );

    private NameUtils() {
    }

    /**
     * 去掉表前缀
     *
     * @param tableName 表名
     * @return 去掉 tb_ 前缀后的名称
     **/
    public static String removeTablePrefix(String tableName) {
        if (tableName == null) {
            return null;
        }
        return tableName.startsWith("tb_") ? tableName.substring(3) : tableName;
    }

    /**
     * 下划线转大驼峰
     **/
    public static String toClassName(String tableName) {
        String name = removeTablePrefix(tableName);
        StringBuilder builder = new StringBuilder();
        for (String part : name.split("_")) {
            if (part.isEmpty()) {
                continue;
            }
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase());
        }
        String className = builder.toString();
        return className.isEmpty() ? "GenEntity" : className;
    }

    /**
     * 类名转变量名
     **/
    public static String toEntityVar(String className) {
        if (className == null || className.isEmpty()) {
            return className;
        }
        return Character.toLowerCase(className.charAt(0)) + className.substring(1);
    }

    /**
     * 下划线转小驼峰，Java 保留字追加 Field
     **/
    public static String toFieldName(String columnName) {
        String name = columnName;
        if (JAVA_KEYWORDS.contains(name)) {
            return name + "Field";
        }
        StringBuilder builder = new StringBuilder();
        boolean upper = false;
        for (char c : name.toCharArray()) {
            if (c == '_') {
                upper = true;
                continue;
            }
            builder.append(upper ? Character.toUpperCase(c) : c);
            upper = false;
        }
        String field = builder.toString();
        if (field.isEmpty()) {
            return name;
        }
        if (JAVA_KEYWORDS.contains(field)) {
            return field + "Field";
        }
        return field;
    }

    /**
     * 表名转大写下划线编码，如 tb_demo_item -> DEMO_ITEM
     **/
    public static String toUpperSnake(String tableName) {
        return removeTablePrefix(tableName).toUpperCase();
    }

    /**
     * 转大写下划线，如 demoItem -> DEMO_ITEM
     **/
    public static String toUpperSnakeFromCamel(String value) {
        return value.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase();
    }

    /**
     * 转小写下划线，如 demoItem -> demo_item
     **/
    public static String toLowerSnake(String value) {
        return value.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase();
    }

    /**
     * 是否合法 Java 类名
     **/
    public static boolean isValidClassName(String className) {
        return className != null && className.matches("[A-Z][A-Za-z0-9]*");
    }

    /**
     * 是否合法 Java 变量名
     **/
    public static boolean isValidVarName(String varName) {
        return varName != null && varName.matches("[a-z][A-Za-z0-9]*")
                && !JAVA_KEYWORDS.contains(varName) && !TYPE_SUFFIXES.contains(varName);
    }

    /**
     * 是否合法权限编码
     **/
    public static boolean isValidCode(String code) {
        return code != null && code.matches("[A-Z][A-Z0-9_]*");
    }

    /**
     * 类名首字母小写
     **/
    public static String lowerFirst(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }
}
