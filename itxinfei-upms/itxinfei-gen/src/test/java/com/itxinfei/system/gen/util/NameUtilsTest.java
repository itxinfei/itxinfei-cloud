package com.itxinfei.system.gen.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 命名工具单元测试
 *
 * @author itxinfei
 */
class NameUtilsTest {

    @Test
    void shouldConvertTableNameToClassName() {
        assertEquals("DemoItem", NameUtils.toClassName("tb_demo_item"));
        assertEquals("DemoItem", NameUtils.toClassName("demo_item"));
        assertEquals("GenEntity", NameUtils.toClassName("tb_"));
    }

    @Test
    void shouldConvertClassNameToEntityVar() {
        assertEquals("demoItem", NameUtils.toEntityVar("DemoItem"));
    }

    @Test
    void shouldConvertColumnNameToFieldName() {
        assertEquals("itemName", NameUtils.toFieldName("item_name"));
        assertEquals("status", NameUtils.toFieldName("status"));
    }

    @Test
    void shouldAppendSuffixForJavaKeyword() {
        assertEquals("classField", NameUtils.toFieldName("class"));
        assertEquals("defaultField", NameUtils.toFieldName("default"));
    }

    @Test
    void shouldBuildUpperSnakeMenuCode() {
        assertEquals("DEMO_ITEM", NameUtils.toUpperSnake("tb_demo_item"));
        assertEquals("DEMO_ITEM", NameUtils.toUpperSnakeFromCamel("demoItem"));
    }

    @Test
    void shouldValidateClassNameAndCode() {
        assertTrue(NameUtils.isValidClassName("DemoItem"));
        assertFalse(NameUtils.isValidClassName("demoItem"));
        assertFalse(NameUtils.isValidClassName("1Demo"));
        assertTrue(NameUtils.isValidCode("DEMO_ITEM_ADD"));
        assertFalse(NameUtils.isValidCode("demo_item"));
        assertTrue(NameUtils.isValidVarName("demoItem"));
        assertFalse(NameUtils.isValidVarName("class"));
    }
}
