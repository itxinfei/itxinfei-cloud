package com.itxinfei.system.gen.service.impl;

import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.system.gen.config.GenProperties;
import com.itxinfei.system.gen.metadata.MetadataReader;
import com.itxinfei.system.gen.model.GenColumn;
import com.itxinfei.system.gen.model.GenConfig;
import com.itxinfei.system.gen.model.GenFile;
import com.itxinfei.system.gen.model.GenOptions;
import com.itxinfei.system.gen.model.GenTable;
import com.itxinfei.system.gen.model.GenWarning;
import com.itxinfei.system.gen.pojo.GenColumnBO;
import com.itxinfei.system.gen.pojo.GenConfigBO;
import com.itxinfei.system.gen.pojo.GenOptionsBO;
import com.itxinfei.system.gen.service.GenService;
import com.itxinfei.system.gen.template.TemplateEngine;
import com.itxinfei.system.gen.util.NameUtils;
import com.itxinfei.system.gen.vo.GenConfigVO;
import com.itxinfei.system.gen.vo.GenFileVO;
import com.itxinfei.system.gen.vo.GenModuleVO;
import com.itxinfei.system.gen.vo.GenPreviewVO;
import com.itxinfei.system.gen.vo.GenTableVO;
import com.itxinfei.system.gen.vo.GenWarningVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 代码生成服务实现
 *
 * @author itxinfei
 */
@Service
@RequiredArgsConstructor
public class GenServiceImpl implements GenService {

    private static final Set<String> QUERY_TYPES = Set.of("LIKE", "EQ", "LEFT_LIKE", "RIGHT_LIKE", "GT", "GE", "LT", "LE");

    private static final Set<String> FORM_COMPONENTS = Set.of(
            "Input", "InputNumber", "Switch", "DatePicker", "TimePicker", "Textarea", "ApiSelect");

    private static final Set<String> MENU_SQL_MODES = Set.of("FULL", "MENU_ONLY");

    private final GenProperties properties;

    private final MetadataReader metadataReader;

    private final TemplateEngine templateEngine;

    @Override
    public GenConfigVO getConfig() {
        GenConfigVO vo = new GenConfigVO();
        for (GenProperties.Module module : properties.getAllowedModules()) {
            GenModuleVO moduleVO = new GenModuleVO();
            moduleVO.setName(module.getName());
            moduleVO.setPackageName(module.getPackageName());
            moduleVO.setApiPrefixEnv(module.getApiPrefixEnv());
            moduleVO.setApiBase(module.getApiBase());
            moduleVO.setViewDir(module.getViewDir());
            vo.getModules().add(moduleVO);
        }
        vo.setDefaultClientCode(properties.getDefaultClientCode());
        vo.setDefaultParentMenuCode(properties.getDefaultParentMenuCode());
        vo.setExcludedTablePrefixes(properties.getExcludedTablePrefixes());
        // 数据权限存在公共契约缺口（DataScopeDTO 无 scopeTables），当前不承诺过滤生效
        vo.setDataScopeEnabled(false);
        return vo;
    }

    @Override
    public List<GenTableVO> listTables(String tableName, String tableComment, Boolean includeInternal) {
        List<GenTableVO> result = new ArrayList<>();
        for (GenTable table : metadataReader.listTables(tableName, tableComment)) {
            if (!Boolean.TRUE.equals(includeInternal) && isInternalTable(table.getTableName())) {
                continue;
            }
            result.add(GenTableVO.of(table));
        }
        return result;
    }

    @Override
    public GenTableVO getTable(String tableName) {
        GenTable table = metadataReader.readTable(tableName);
        GenConfigBO config = new GenConfigBO();
        config.setTableName(tableName);
        Normalized normalized = normalize(table, config);

        GenTableVO vo = GenTableVO.of(normalized.config().getTable());
        vo.setModuleName(normalized.config().getModule().getName());
        vo.setWarnings(toWarningVOs(normalized.warnings()));
        return vo;
    }

    @Override
    public GenPreviewVO preview(GenConfigBO config) {
        Normalized normalized = normalize(metadataReader.readTable(config.getTableName()), config);
        List<GenFile> files = templateEngine.renderAll(normalized.config());

        GenPreviewVO vo = new GenPreviewVO();
        vo.setTableName(normalized.config().getTableName());
        vo.setConfig(toConfigBO(normalized.config()));
        vo.setFiles(files.stream().map(GenFileVO::of).toList());
        vo.setWarnings(toWarningVOs(normalized.warnings()));
        return vo;
    }

    @Override
    public byte[] download(GenConfigBO config) {
        Normalized normalized = normalize(metadataReader.readTable(config.getTableName()), config);
        return templateEngine.zip(templateEngine.renderAll(normalized.config()));
    }

    /**
     * 合并元数据与前端配置，生成无状态配置
     **/
    private Normalized normalize(GenTable table, GenConfigBO config) {
        List<GenWarning> warnings = new ArrayList<>();
        GenProperties.Module module = resolveModule(config.getModuleName());

        String className = isBlank(config.getClassName()) ? table.getClassName() : config.getClassName().trim();
        ItxinfeiAssert.isTrue(NameUtils.isValidClassName(className), ItxinfeiError.Arg,
                "类名[" + className + "]不合法，需为大驼峰且以字母开头");

        String entityVar = isBlank(config.getEntityVar())
                ? NameUtils.toEntityVar(className) : config.getEntityVar().trim();
        ItxinfeiAssert.isTrue(NameUtils.isValidVarName(entityVar), ItxinfeiError.Arg,
                "变量名[" + entityVar + "]不合法，需为小驼峰且不能是 Java 保留字");

        String menuCode = isBlank(config.getMenuCode()) ? table.getMenuCode() : config.getMenuCode().trim();
        ItxinfeiAssert.isTrue(NameUtils.isValidCode(menuCode), ItxinfeiError.Arg,
                "菜单编码[" + menuCode + "]不合法，需为大写下划线");

        String menuName = isBlank(config.getMenuName()) ? table.getTableComment() : config.getMenuName().trim();
        String parentMenuCode = isBlank(config.getParentMenuCode())
                ? properties.getDefaultParentMenuCode() : config.getParentMenuCode().trim();
        String clientCode = isBlank(config.getClientCode())
                ? properties.getDefaultClientCode() : config.getClientCode().trim();
        String author = isBlank(config.getAuthor()) ? properties.getAuthor() : config.getAuthor().trim();
        String icon = isBlank(config.getIcon()) ? "carbon:data-table" : config.getIcon().trim();

        ItxinfeiAssert.isTrue(parentMenuCode.matches("[A-Za-z0-9_]+"), ItxinfeiError.Arg,
                "父菜单编码[" + parentMenuCode + "]不合法");
        ItxinfeiAssert.isTrue(clientCode.matches("[A-Za-z0-9_-]+"), ItxinfeiError.Arg,
                "客户端编码[" + clientCode + "]不合法");
        ItxinfeiAssert.isTrue(icon.matches("[A-Za-z0-9:_-]+"), ItxinfeiError.Arg,
                "菜单图标[" + icon + "]不合法");

        GenOptions options = buildOptions(table, config.getOptions(), warnings);
        applyColumnOverrides(table, config.getColumns());

        table.setClassName(className);
        table.setEntityVar(entityVar);
        table.setMenuName(menuName);
        table.setMenuCode(menuCode);
        table.setModuleName(module.getName());

        GenConfig genConfig = new GenConfig();
        genConfig.setModule(module);
        genConfig.setPackageName(module.getPackageName());
        genConfig.setTableName(table.getTableName());
        genConfig.setTableComment(table.getTableComment());
        genConfig.setClassName(className);
        genConfig.setEntityVar(entityVar);
        genConfig.setMenuName(menuName);
        genConfig.setMenuCode(menuCode);
        genConfig.setParentMenuCode(parentMenuCode);
        genConfig.setClientCode(clientCode);
        genConfig.setIcon(icon);
        genConfig.setSort(config.getSort() == null ? 10 : config.getSort());
        genConfig.setAuthor(author);
        genConfig.setInputSuffix(inputSuffix());
        genConfig.setOptions(options);
        genConfig.setTable(table);

        addMenuWarnings(menuCode, parentMenuCode, options, warnings);
        return new Normalized(genConfig, warnings);
    }

    private GenOptions buildOptions(GenTable table, GenOptionsBO source, List<GenWarning> warnings) {
        GenOptions options = new GenOptions();

        boolean tenant = source == null || source.getTenant() == null ? table.isTenant() : source.getTenant();
        if (tenant && !table.isTenant()) {
            warnings.add(new GenWarning("NO_TENANT_COLUMN",
                    "表缺少 tenant_code，已按非租户模式生成；若该表属于租户数据请先补字段，否则请加入 itxinfei.tenant.exclude-tables"));
            tenant = false;
        } else if (!tenant) {
            warnings.add(new GenWarning("NON_TENANT_MODE",
                    "已按非租户模式生成（实体继承 BaseEntity），请确认该表已加入 itxinfei.tenant.exclude-tables"));
        }
        options.setTenant(tenant);

        boolean logicDelete = source == null || source.getLogicDelete() == null || source.getLogicDelete();
        if (logicDelete && table.getColumns().stream().noneMatch(column -> "delete_time".equals(column.getColumnName()))) {
            warnings.add(new GenWarning("NO_LOGIC_DELETE_COLUMN", "表缺少 delete_time，逻辑删除不会生效"));
            logicDelete = false;
        }
        options.setLogicDelete(logicDelete);

        boolean enableSwitch = source == null || source.getEnableSwitch() == null
                ? table.isEnableSwitch() : source.getEnableSwitch();
        if (enableSwitch && !table.isEnableSwitch()) {
            warnings.add(new GenWarning("NO_ENABLE_COLUMN",
                    "表没有 status/is_stop/is_enable 字段，已跳过启停接口与启停按钮"));
            enableSwitch = false;
        }
        options.setEnableSwitch(enableSwitch);

        String menuSqlMode = source == null || isBlank(source.getMenuSqlMode())
                ? "FULL" : source.getMenuSqlMode().trim().toUpperCase(Locale.ROOT);
        ItxinfeiAssert.isTrue(MENU_SQL_MODES.contains(menuSqlMode), ItxinfeiError.Arg,
                "菜单 SQL 模式[" + menuSqlMode + "]不支持，只允许 FULL 或 MENU_ONLY");
        options.setMenuSqlMode(menuSqlMode);
        if ("MENU_ONLY".equals(menuSqlMode)) {
            warnings.add(new GenWarning("MENU_ONLY_MODE",
                    "菜单 SQL 只插入菜单行，按钮/接口需要执行菜单管理的功能点同步补齐"));
        }

        options.setDataScope(source != null && Boolean.TRUE.equals(source.getDataScope()));
        if (options.isDataScope()) {
            warnings.add(new GenWarning("DATA_SCOPE_CONTRACT_GAP",
                    "数据权限存在公共契约缺口（DataScopeDTO 无 scopeTables），生成的 tb_core_data_scope 记录当前不会真正过滤数据"));
        }

        List<String> grantRoles = source == null ? null : source.getGrantRoles();
        if (grantRoles == null || grantRoles.stream().allMatch(this::isBlank)) {
            grantRoles = List.of("ADMIN");
        } else {
            grantRoles = grantRoles.stream().filter(role -> !isBlank(role)).map(String::trim).toList();
        }
        for (String role : grantRoles) {
            ItxinfeiAssert.isTrue(role.matches("[A-Za-z0-9_]+"), ItxinfeiError.Arg, "角色别名[" + role + "]不合法");
        }
        options.setGrantRoles(grantRoles);

        String grantTenantCode = source == null || isBlank(source.getGrantTenantCode())
                ? "000000" : source.getGrantTenantCode().trim();
        ItxinfeiAssert.isTrue(grantTenantCode.matches("[A-Za-z0-9]{1,20}"), ItxinfeiError.Arg,
                "授权租户编码[" + grantTenantCode + "]不合法");
        options.setGrantTenantCode(grantTenantCode);

        if (table.getUniqueColumn() == null) {
            warnings.add(new GenWarning("NO_UNIQUE_COLUMN",
                    "未找到单列唯一索引，新增/修改不生成唯一性校验，请在业务代码中自行补充"));
        }
        return options;
    }

    private void applyColumnOverrides(GenTable table, List<GenColumnBO> columns) {
        if (columns == null || columns.isEmpty()) {
            return;
        }
        Map<String, GenColumnBO> overrides = new LinkedHashMap<>();
        for (GenColumnBO column : columns) {
            if (column != null && !isBlank(column.getColumnName())) {
                overrides.put(column.getColumnName(), column);
            }
        }
        for (GenColumn column : table.getColumns()) {
            GenColumnBO override = overrides.get(column.getColumnName());
            if (override == null || column.isAuditColumn() || column.isPrimaryKey()) {
                continue;
            }
            if (!isBlank(override.getJavaField())) {
                String javaField = override.getJavaField().trim();
                ItxinfeiAssert.isTrue(NameUtils.isValidVarName(javaField), ItxinfeiError.Arg,
                        "字段名[" + javaField + "]不合法，需为小驼峰且不能是 Java 保留字");
                column.setJavaField(javaField);
            }
            if (!isBlank(override.getLabel())) {
                column.setLabel(override.getLabel().trim());
            }
            if (!isBlank(override.getQueryType())) {
                String queryType = override.getQueryType().trim().toUpperCase(Locale.ROOT);
                ItxinfeiAssert.isTrue(QUERY_TYPES.contains(queryType), ItxinfeiError.Arg,
                        "查询方式[" + queryType + "]不支持");
                column.setQueryType(queryType);
            }
            if (override.getQueryFlag() != null) {
                column.setQueryFlag(override.getQueryFlag());
            }
            if (override.getListFlag() != null) {
                column.setListFlag(override.getListFlag());
            }
            if (override.getFormFlag() != null) {
                column.setFormFlag(override.getFormFlag() && !"byte[]".equals(column.getJavaType()));
            }
            if (!isBlank(override.getFormComponent())) {
                String formComponent = override.getFormComponent().trim();
                ItxinfeiAssert.isTrue(FORM_COMPONENTS.contains(formComponent), ItxinfeiError.Arg,
                        "表单组件[" + formComponent + "]不支持");
                column.setFormComponent(formComponent);
            }
            if (override.getRequired() != null) {
                column.setRequired(override.getRequired());
            }
            if (override.getDictTypeCode() != null) {
                String dictTypeCode = override.getDictTypeCode().trim();
                if (dictTypeCode.isEmpty()) {
                    column.setDictTypeCode(null);
                } else {
                    ItxinfeiAssert.isTrue(dictTypeCode.matches("[A-Za-z0-9_]+"), ItxinfeiError.Arg,
                            "字典类型编码[" + dictTypeCode + "]不合法");
                    column.setDictTypeCode(dictTypeCode);
                }
            }
        }
    }

    private void addMenuWarnings(String menuCode, String parentMenuCode, GenOptions options, List<GenWarning> warnings) {
        if (metadataReader.functionExists(menuCode)) {
            warnings.add(new GenWarning("MENU_CODE_EXISTS",
                    "菜单编码[" + menuCode + "]已存在，SQL 不会重复插入；如需重建请先确认现有菜单"));
        }
        if (!metadataReader.functionExists(parentMenuCode)) {
            warnings.add(new GenWarning("PARENT_MENU_MISSING",
                    "父菜单编码[" + parentMenuCode + "]不存在，菜单 SQL 中的菜单将不会插入，请修正父菜单"));
        } else if (!metadataReader.functionMounted(parentMenuCode)) {
            warnings.add(new GenWarning("PARENT_MENU_NOT_MOUNTED",
                    "父菜单[" + parentMenuCode + "]未挂载到任何顶级菜单，新菜单可能不会出现在导航中"));
        }
        if (options.isDataScope()) {
            warnings.add(new GenWarning("DATA_SCOPE_SQL_READY",
                    "已生成 tb_core_data_scope 记录，但契约修复前仅作为字段与 SQL 就绪"));
        }
    }

    private GenProperties.Module resolveModule(String moduleName) {
        List<GenProperties.Module> modules = properties.getAllowedModules();
        ItxinfeiAssert.notEmpty(modules, ItxinfeiError.Arg, "未配置允许生成的目标模块（itxinfei.gen.allowed-modules）");
        if (isBlank(moduleName)) {
            return modules.get(0);
        }
        for (GenProperties.Module module : modules) {
            if (Objects.equals(moduleName.trim(), module.getName())) {
                return module;
            }
        }
        ItxinfeiAssert.createException(ItxinfeiError.Arg, "目标模块[" + moduleName + "]不在允许范围内");
        return modules.get(0);
    }

    private boolean isInternalTable(String tableName) {
        return properties.getExcludedTables().contains(tableName)
                || properties.getExcludedTablePrefixes().stream().anyMatch(tableName::startsWith);
    }

    /**
     * 入参对象后缀，仅允许字母
     **/
    private String inputSuffix() {
        String suffix = isBlank(properties.getInputSuffix()) ? "BO" : properties.getInputSuffix().trim();
        ItxinfeiAssert.isTrue(suffix.matches("[A-Z][A-Za-z0-9]{0,15}"), ItxinfeiError.Arg,
                "入参对象后缀[" + suffix + "]不合法");
        return suffix;
    }

    private GenConfigBO toConfigBO(GenConfig config) {
        GenConfigBO bo = new GenConfigBO();
        bo.setTableName(config.getTableName());
        bo.setModuleName(config.getModule().getName());
        bo.setClassName(config.getClassName());
        bo.setEntityVar(config.getEntityVar());
        bo.setMenuName(config.getMenuName());
        bo.setMenuCode(config.getMenuCode());
        bo.setParentMenuCode(config.getParentMenuCode());
        bo.setClientCode(config.getClientCode());
        bo.setIcon(config.getIcon());
        bo.setSort(config.getSort());
        bo.setAuthor(config.getAuthor());

        GenOptionsBO options = new GenOptionsBO();
        options.setTenant(config.getOptions().isTenant());
        options.setLogicDelete(config.getOptions().isLogicDelete());
        options.setEnableSwitch(config.getOptions().isEnableSwitch());
        options.setMenuSqlMode(config.getOptions().getMenuSqlMode());
        options.setDataScope(config.getOptions().isDataScope());
        options.setGrantRoles(config.getOptions().getGrantRoles());
        options.setGrantTenantCode(config.getOptions().getGrantTenantCode());
        bo.setOptions(options);

        List<GenColumnBO> columns = new ArrayList<>();
        for (GenColumn column : config.getTable().getColumns()) {
            GenColumnBO columnBO = new GenColumnBO();
            columnBO.setColumnName(column.getColumnName());
            columnBO.setJavaField(column.getJavaField());
            columnBO.setLabel(column.getLabel());
            columnBO.setQueryType(column.getQueryType());
            columnBO.setQueryFlag(column.isQueryFlag());
            columnBO.setListFlag(column.isListFlag());
            columnBO.setFormFlag(column.isFormFlag());
            columnBO.setFormComponent(column.getFormComponent());
            columnBO.setDictTypeCode(column.getDictTypeCode());
            columnBO.setRequired(column.isRequired());
            columns.add(columnBO);
        }
        bo.setColumns(columns);
        return bo;
    }

    private List<GenWarningVO> toWarningVOs(List<GenWarning> warnings) {
        return warnings.stream().map(GenWarningVO::of).toList();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 规范化结果
     **/
    private record Normalized(GenConfig config, List<GenWarning> warnings) {
    }
}
