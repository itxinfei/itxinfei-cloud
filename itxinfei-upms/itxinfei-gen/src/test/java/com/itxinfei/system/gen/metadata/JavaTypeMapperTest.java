package com.itxinfei.system.gen.metadata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 类型映射单元测试
 *
 * @author itxinfei
 */
class JavaTypeMapperTest {

    @Test
    void shouldMapNumericTypes() {
        assertEquals("Long", JavaTypeMapper.javaType("bigint", "bigint"));
        assertEquals("Integer", JavaTypeMapper.javaType("int", "int"));
        assertEquals("Integer", JavaTypeMapper.javaType("tinyint", "tinyint(4)"));
        assertEquals("Boolean", JavaTypeMapper.javaType("tinyint", "tinyint(1)"));
        assertEquals("Boolean", JavaTypeMapper.javaType("bit", "bit(1)"));
    }

    @Test
    void shouldMapDateAndTextTypes() {
        assertEquals("LocalDateTime", JavaTypeMapper.javaType("datetime", "datetime"));
        assertEquals("LocalDate", JavaTypeMapper.javaType("date", "date"));
        assertEquals("LocalTime", JavaTypeMapper.javaType("time", "time"));
        assertEquals("String", JavaTypeMapper.javaType("varchar", "varchar(100)"));
        assertEquals("String", JavaTypeMapper.javaType("json", "json"));
        assertEquals("byte[]", JavaTypeMapper.javaType("blob", "blob"));
    }

    @Test
    void shouldMapFormComponent() {
        assertEquals("Input", JavaTypeMapper.formComponent("varchar", "String"));
        assertEquals("Textarea", JavaTypeMapper.formComponent("text", "String"));
        assertEquals("Switch", JavaTypeMapper.formComponent("tinyint", "Boolean"));
        assertEquals("InputNumber", JavaTypeMapper.formComponent("bigint", "Long"));
        assertEquals("DatePicker", JavaTypeMapper.formComponent("datetime", "LocalDateTime"));
        assertEquals("TimePicker", JavaTypeMapper.formComponent("time", "LocalTime"));
        assertNull(JavaTypeMapper.formComponent("blob", "byte[]"));
    }

    @Test
    void shouldMapTsType() {
        assertEquals("string", JavaTypeMapper.tsType("Long"));
        assertEquals("number", JavaTypeMapper.tsType("Integer"));
        assertEquals("boolean", JavaTypeMapper.tsType("Boolean"));
        assertEquals("string", JavaTypeMapper.tsType("LocalDateTime"));
    }
}
