package com.itxinfei.system.gen.util;

import com.itxinfei.system.gen.config.GenProperties;
import com.itxinfei.system.gen.model.GenConfig;
import com.itxinfei.system.gen.model.GenColumn;
import com.itxinfei.system.gen.model.GenFunctionRow;
import com.itxinfei.system.gen.model.GenOptions;
import com.itxinfei.system.gen.model.GenTable;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 菜单 SQL 上下文单元测试
 *
 * @author itxinfei
 */
class SqlBuilderTest {

    @Test
    void shouldBuildFullFunctions() {
        List<GenFunctionRow> rows = SqlBuilder.buildFunctions(config("FULL"));

        assertEquals(7, rows.size());
        assertEquals("DEMO_ITEM", rows.get(0).getCode());
        assertEquals(1, rows.get(0).getFunctionType());
        assertEquals("/core/demoItem", rows.get(0).getUrl());
        assertEquals("DEMO_ITEM_LIST", rows.get(1).getCode());
        assertEquals(2, rows.get(1).getFunctionType());
        assertEquals("DEMO_ITEM_ENABLE", rows.get(6).getCode());
        assertEquals(0, rows.get(6).getFunctionType());
        assertEquals("/core/demoItem/enable/{id}", rows.get(6).getUrl());
        assertEquals(rows.size(), rows.stream().map(GenFunctionRow::getId).distinct().count());
    }

    @Test
    void shouldBuildMenuOnlyFunctions() {
        List<GenFunctionRow> rows = SqlBuilder.buildFunctions(config("MENU_ONLY"));

        assertEquals(1, rows.size());
        assertEquals("DEMO_ITEM", rows.get(0).getCode());
    }

    @Test
    void shouldQuoteSqlLiteral() {
        assertEquals("'a''b'", SqlBuilder.quote("a'b"));
        assertEquals("NULL", SqlBuilder.quote(null));
    }

    @Test
    void shouldBuildDataScopeNames() {
        GenConfig config = config("FULL");
        assertEquals("DEMO_ITEM_ORG", SqlBuilder.dataScopeCode(config));
        assertTrue(SqlBuilder.dataScopeClass(config).contains("DemoItemMapper.selectPage"));
    }

    private GenConfig config(String menuSqlMode) {
        GenProperties properties = new GenProperties();
        GenTable table = new GenTable();
        table.setTableName("tb_demo_item");
        table.setTableComment("演示项");
        table.setClassName("DemoItem");
        table.setEntityVar("demoItem");
        table.setMenuName("演示项");
        table.setMenuCode("DEMO_ITEM");
        table.setEnableColumn("status");
        GenColumn status = new GenColumn();
        status.setColumnName("status");
        status.setJavaField("status");
        status.setJavaType("Boolean");
        table.setColumns(List.of(status));

        GenOptions options = new GenOptions();
        options.setMenuSqlMode(menuSqlMode);

        GenConfig config = new GenConfig();
        config.setModule(properties.getAllowedModules().get(1));
        config.setPackageName("com.itxinfei.user");
        config.setTableName(table.getTableName());
        config.setTableComment(table.getTableComment());
        config.setClassName(table.getClassName());
        config.setEntityVar(table.getEntityVar());
        config.setMenuName(table.getMenuName());
        config.setMenuCode(table.getMenuCode());
        config.setParentMenuCode("SYSTEM");
        config.setClientCode("admin");
        config.setIcon("carbon:data-table");
        config.setSort(10);
        config.setAuthor("itxinfei");
        config.setOptions(options);
        config.setTable(table);
        return config;
    }
}
