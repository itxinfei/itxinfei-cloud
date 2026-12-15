package com.itxinfei.system.gen.template;

import com.itxinfei.system.gen.config.GenConfiguration;
import com.itxinfei.system.gen.config.GenProperties;
import com.itxinfei.system.gen.metadata.JavaTypeMapper;
import com.itxinfei.system.gen.model.GenColumn;
import com.itxinfei.system.gen.model.GenConfig;
import com.itxinfei.system.gen.model.GenFile;
import com.itxinfei.system.gen.model.GenOptions;
import com.itxinfei.system.gen.model.GenTable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 模板渲染单元测试
 *
 * @author itxinfei
 */
class TemplateEngineTest {

    private TemplateEngine engine;

    @BeforeEach
    void setUp() {
        GenProperties properties = new GenProperties();
        engine = new TemplateEngine(new GenConfiguration().genFreeMarkerConfiguration(), properties);
    }

    @Test
    void shouldRenderAllTemplates() {
        List<GenFile> files = engine.renderAll(config());
        assertEquals(16, files.size());

        Map<String, String> content = files.stream()
                .collect(Collectors.toMap(GenFile::getPath, GenFile::getContent, (a, b) -> b));

        String entity = content.get("itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/dbs/entity/DemoItem.java");
        assertNotNull(entity);
        assertTrue(entity.contains("extends TenantEntity"));
        assertTrue(entity.contains("@Dict(name = \"DEMO_ITEM_TYPE\")"));
        assertTrue(entity.contains("private String itemName;"));
        assertFalse(entity.contains("${"));

        String controller = content.get("itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/controller/DemoItemController.java");
        assertNotNull(controller);
        assertTrue(controller.contains("@RequestMapping(\"/core/demoItem\")"));
        assertTrue(controller.contains("DEMO_ITEM_ADD"));
        assertTrue(controller.contains("Menu.TYPE.BTN"));

        String serviceImpl = content.get("itxinfei-upms/itxinfei-user/src/main/java/com/itxinfei/user/service/impl/DemoItemServiceImpl.java");
        assertNotNull(serviceImpl);
        assertTrue(serviceImpl.contains("CODE_EXIST"));
        assertTrue(serviceImpl.contains("setStatus(status)"));

        String menuSql = content.get("sql/tb_demo_item_menu.sql");
        assertNotNull(menuSql);
        assertTrue(menuSql.contains("NOT EXISTS (SELECT 1 FROM tb_core_function WHERE code = 'DEMO_ITEM')"));
        assertTrue(menuSql.contains("INSERT IGNORE INTO tb_core_role_function"));
        assertTrue(menuSql.contains("tb_core_data_scope"));
        assertTrue(menuSql.contains("@menu_id"));
        assertFalse(menuSql.contains("${"));

        String locale = content.get("itxinfei-ui/apps/web-admin/src/locales/langs/zh-CN/gen_demo_item.json");
        assertNotNull(locale);
        assertTrue(locale.contains("\"itemName\""));
        assertFalse(locale.contains("${"));

        String readme = content.get("README.txt");
        assertNotNull(readme);
        assertTrue(readme.contains("功能点同步"));
        assertTrue(readme.contains("DataScopeDTO"));
    }

    @Test
    void shouldPackageZipWithSafePaths() throws IOException {
        List<GenFile> files = engine.renderAll(config());
        byte[] zip = engine.zip(files);

        Set<String> entries = new HashSet<>();
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(zip), StandardCharsets.UTF_8)) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                entries.add(entry.getName());
                assertFalse(entry.getName().startsWith("/"));
                assertFalse(entry.getName().contains(".."));
            }
        }
        assertEquals(16, entries.size());
        assertTrue(entries.contains("README.txt"));
        assertTrue(entries.contains("sql/tb_demo_item_menu.sql"));
    }

    @Test
    void shouldCompileGeneratedJava(@TempDir Path outputDir) throws IOException {
        List<GenFile> javaFiles = engine.renderAll(config()).stream()
                .filter(file -> "java".equals(file.getLanguage()))
                .toList();
        assertEquals(8, javaFiles.size());

        // 写入临时目录，并在临时目录根放置 lombok.config，保证与仓库一致的链式 setter 配置
        Files.writeString(outputDir.resolve("lombok.config"),
                "config.stopBubbling = true\nlombok.accessors.chain=true\n", StandardCharsets.UTF_8);
        List<File> sources = new ArrayList<>();
        for (GenFile file : javaFiles) {
            String relative = file.getPath().substring(file.getPath().indexOf("/src/main/java/") + "/src/main/java/".length());
            Path source = outputDir.resolve("src").resolve(relative);
            Files.createDirectories(source.getParent());
            Files.writeString(source, file.getContent(), StandardCharsets.UTF_8);
            sources.add(source.toFile());
        }

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, Locale.CHINA, StandardCharsets.UTF_8)) {
            List<String> options = List.of(
                    "-proc:full",
                    "-classpath", System.getProperty("java.class.path"),
                    "-d", outputDir.resolve("classes").toString());
            Boolean success = compiler.getTask(null, fileManager, diagnostics, options, null,
                    fileManager.getJavaFileObjectsFromFiles(sources)).call();
            assertTrue(Boolean.TRUE.equals(success), () -> diagnostics.getDiagnostics().toString());
        }
    }

    private GenConfig config() {
        GenProperties properties = new GenProperties();
        GenTable table = new GenTable();
        table.setTableName("tb_demo_item");
        table.setTableComment("演示项");
        table.setClassName("DemoItem");
        table.setEntityVar("demoItem");
        table.setMenuName("演示项");
        table.setMenuCode("DEMO_ITEM");
        table.setTenant(true);
        table.setEnableColumn("status");
        table.setUniqueColumn("item_name");
        table.setPkField("id");
        table.setPkJavaType("Long");

        List<GenColumn> columns = new ArrayList<>();
        columns.add(column("id", "主键", "bigint", "bigint", "Long", "id", null, true, true, null));
        columns.add(column("item_name", "名称", "varchar", "varchar(100)", "String", "itemName", "Input", false, false, "DEMO_ITEM_TYPE"));
        columns.add(column("status", "状态", "tinyint", "tinyint(1)", "Boolean", "status", "Switch", false, false, null));
        columns.add(column("remark", "备注", "text", "text", "String", "remark", "Textarea", false, false, null));
        columns.add(column("create_time", "创建时间", "datetime", "datetime", "LocalDateTime", "createTime", "DatePicker", false, true, null));
        columns.add(column("tenant_code", "租户编码", "varchar", "varchar(6)", "String", "tenantCode", null, false, true, null));
        table.setColumns(columns);

        GenOptions options = new GenOptions();
        options.setTenant(true);
        options.setLogicDelete(true);
        options.setEnableSwitch(true);
        options.setMenuSqlMode("FULL");
        options.setDataScope(true);
        options.setGrantRoles(List.of("ADMIN"));
        options.setGrantTenantCode("000000");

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

    private GenColumn column(String columnName, String label, String dataType, String columnType,
                             String javaType, String javaField, String formComponent,
                             boolean primaryKey, boolean audit, String dictTypeCode) {
        GenColumn column = new GenColumn();
        column.setColumnName(columnName);
        column.setColumnComment(label);
        column.setLabel(label);
        column.setDataType(dataType);
        column.setColumnType(columnType);
        column.setJavaType(javaType);
        column.setJavaField(javaField);
        column.setTsType(JavaTypeMapper.tsType(javaType));
        column.setFormComponent(formComponent);
        column.setPrimaryKey(primaryKey);
        column.setAuditColumn(audit);
        column.setTenantColumn("tenant_code".equals(columnName));
        column.setDictTypeCode(dictTypeCode);
        column.setNullable(false);
        column.setRequired(false);
        column.setListFlag(!audit && !"Textarea".equals(formComponent));
        column.setFormFlag(!audit && formComponent != null);
        column.setQueryFlag(!audit && ("String".equals(javaType) || "Boolean".equals(javaType) || "LocalDateTime".equals(javaType)));
        column.setQueryType("String".equals(javaType) ? "LIKE" : "EQ");
        column.setUnique("item_name".equals(columnName));
        return column;
    }
}
