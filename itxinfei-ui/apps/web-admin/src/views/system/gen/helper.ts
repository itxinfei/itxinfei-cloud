import type { SystemGenApi } from '#/api/system/gen';

/** 配置表单值 */
export interface GenFormValues {
  author?: string;
  className?: string;
  clientCode?: string;
  dataScope?: boolean;
  enableSwitch?: boolean;
  entityVar?: string;
  grantRoles?: string[];
  grantTenantCode?: string;
  icon?: string;
  logicDelete?: boolean;
  menuCode?: string;
  menuName?: string;
  menuSqlMode?: SystemGenApi.GenMenuSqlMode;
  moduleName?: string;
  parentMenuCode?: string;
  sort?: number;
  tenant?: boolean;
}

/** 列配置行，保留类型信息便于页面展示 */
export interface GenColumnRow extends SystemGenApi.GenConfigColumn {
  javaType?: string;
  tsType?: string;
  unique?: boolean;
}

export interface GenConfigDraft {
  columns: GenColumnRow[];
  values: GenFormValues;
}

export interface GenFileTreeNode {
  children?: GenFileTreeNode[];
  label: string;
  path: string;
}

const DEFAULT_ICON = 'carbon:table';
const DEFAULT_MENU_SQL_MODE: SystemGenApi.GenMenuSqlMode = 'FULL';
const DEFAULT_SORT = 100;

function capitalize(value: string) {
  return value.charAt(0).toUpperCase() + value.slice(1);
}

/**
 * 下划线命名转大驼峰
 */
export function pascalCase(value: string) {
  return value
    .split('_')
    .filter(Boolean)
    .map((segment) => capitalize(segment.toLowerCase()))
    .join('');
}

/**
 * 下划线命名转小驼峰
 */
export function camelCase(value: string) {
  const pascal = pascalCase(value);
  return pascal ? pascal.charAt(0).toLowerCase() + pascal.slice(1) : pascal;
}

/**
 * 下划线命名转大写下划线
 */
export function upperSnakeCase(value: string) {
  return value
    .split('_')
    .filter(Boolean)
    .map((segment) => segment.toUpperCase())
    .join('_');
}

/**
 * 根据表信息与全局配置生成配置页默认值
 */
export function createGenDraft(table: SystemGenApi.GenTable, config: SystemGenApi.GenConfig): GenConfigDraft {
  const tableName = table.tableName;
  const className = table.className || pascalCase(tableName);

  return {
    values: {
      author: table.author || '',
      className,
      clientCode: table.clientCode || config.defaultClientCode || '',
      dataScope: false,
      enableSwitch: false,
      entityVar: table.entityVar || camelCase(tableName),
      grantRoles: [],
      grantTenantCode: '',
      icon: table.icon || DEFAULT_ICON,
      logicDelete: true,
      menuCode: table.menuCode || upperSnakeCase(tableName),
      menuName: table.menuName || table.tableComment || className,
      menuSqlMode: DEFAULT_MENU_SQL_MODE,
      moduleName: table.moduleName || config.modules?.[0]?.name || '',
      parentMenuCode: table.parentMenuCode || config.defaultParentMenuCode || '',
      sort: table.sort ?? DEFAULT_SORT,
      tenant: true,
    },
    columns: (table.columns ?? []).map((column) => ({
      columnName: column.columnName,
      dictTypeCode: column.dictTypeCode || '',
      formComponent: column.formComponent || 'Input',
      formFlag: column.formFlag ?? true,
      javaField: column.javaField || camelCase(column.columnName),
      javaType: column.javaType,
      label: column.label || column.columnName,
      listFlag: column.listFlag ?? true,
      queryFlag: column.queryFlag ?? false,
      queryType: column.queryType || 'EQ',
      required: column.required ?? false,
      tsType: column.tsType,
      unique: column.unique,
    })),
  };
}

/**
 * 组装后端代码生成参数
 */
export function buildGenPayload(
  tableName: string,
  values: GenFormValues,
  columns: GenColumnRow[],
): SystemGenApi.GenConfigBO {
  return {
    tableName,
    author: values.author || undefined,
    className: values.className,
    clientCode: values.clientCode || undefined,
    columns: columns.map((column) => ({
      columnName: column.columnName,
      dictTypeCode: column.dictTypeCode || undefined,
      formComponent: column.formComponent,
      formFlag: column.formFlag,
      javaField: column.javaField,
      label: column.label,
      listFlag: column.listFlag,
      queryFlag: column.queryFlag,
      queryType: column.queryType || undefined,
      required: column.required,
    })),
    entityVar: values.entityVar,
    icon: values.icon || undefined,
    menuCode: values.menuCode,
    menuName: values.menuName,
    moduleName: values.moduleName,
    options: {
      dataScope: values.dataScope ?? false,
      enableSwitch: values.enableSwitch ?? false,
      grantRoles: values.grantRoles ?? [],
      grantTenantCode: values.grantTenantCode || undefined,
      logicDelete: values.logicDelete ?? true,
      menuSqlMode: values.menuSqlMode ?? DEFAULT_MENU_SQL_MODE,
      tenant: values.tenant ?? true,
    },
    parentMenuCode: values.parentMenuCode || undefined,
    sort: values.sort,
  };
}

/**
 * 兼容字符串与对象两种告警结构
 */
export function normalizeWarnings(warnings?: Array<string | SystemGenApi.GenWarning>): SystemGenApi.GenWarning[] {
  return (warnings ?? []).map((warning) => {
    if (typeof warning === 'string') {
      return { code: warning };
    }
    return { code: warning.code, message: warning.message };
  });
}

/**
 * 将文件路径列表转换为目录树
 */
export function buildFileTree(files: SystemGenApi.GenPreviewFile[]): GenFileTreeNode[] {
  const tree: GenFileTreeNode[] = [];

  for (const file of files) {
    const segments = file.path.split('/').filter(Boolean);
    let currentLevel = tree;
    let currentPath = '';

    segments.forEach((segment, index) => {
      currentPath = currentPath ? `${currentPath}/${segment}` : segment;
      let node = currentLevel.find((item) => item.label === segment);
      if (!node) {
        node = { label: segment, path: currentPath };
        currentLevel.push(node);
      }
      if (index < segments.length - 1) {
        node.children ??= [];
        currentLevel = node.children;
      }
    });
  }

  return tree;
}
