import { downloadFileFromBlobPart } from '@vben/utils';

import { requestClient } from '#/api/request';

const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace SystemGenApi {
  /** 代码生成模块配置 */
  export interface GenModule {
    name: string;
    packageName?: string;
    apiPrefixEnv?: string;
    apiBase?: string;
    viewDir?: string;
  }

  /** 代码生成全局配置 */
  export interface GenConfig {
    modules: GenModule[];
    defaultClientCode?: string;
    defaultParentMenuCode?: string;
    excludedTablePrefixes?: string[];
    dataScopeEnabled?: boolean;
  }

  /** 菜单脚本生成模式 */
  export type GenMenuSqlMode = 'FULL' | 'MENU_ONLY';

  /** 生成告警 */
  export interface GenWarning {
    code: string;
    message?: string;
  }

  /** 表字段 */
  export interface GenColumn {
    columnName: string;
    javaType?: string;
    javaField?: string;
    label?: string;
    unique?: boolean;
    queryType?: string;
    queryFlag?: boolean;
    listFlag?: boolean;
    formFlag?: boolean;
    formComponent?: string;
    dictTypeCode?: string;
    required?: boolean;
    tsType?: string;
  }

  /** 数据表信息 */
  export interface GenTable {
    tableName: string;
    tableComment?: string;
    className?: string;
    entityVar?: string;
    moduleName?: string;
    menuName?: string;
    menuCode?: string;
    parentMenuCode?: string;
    clientCode?: string;
    icon?: string;
    sort?: number;
    author?: string;
    columns?: GenColumn[];
    warnings?: Array<GenWarning | string>;
  }

  /** 生成选项 */
  export interface GenOptions {
    tenant?: boolean;
    logicDelete?: boolean;
    enableSwitch?: boolean;
    menuSqlMode?: GenMenuSqlMode;
    dataScope?: boolean;
    grantRoles?: string[];
    grantTenantCode?: string;
  }

  /** 列生成配置 */
  export interface GenConfigColumn {
    columnName: string;
    javaField?: string;
    label?: string;
    queryType?: string;
    queryFlag?: boolean;
    listFlag?: boolean;
    formFlag?: boolean;
    formComponent?: string;
    dictTypeCode?: string;
    required?: boolean;
  }

  /** 代码生成参数 */
  export interface GenConfigBO {
    tableName: string;
    moduleName?: string;
    className?: string;
    entityVar?: string;
    menuName?: string;
    menuCode?: string;
    parentMenuCode?: string;
    clientCode?: string;
    icon?: string;
    sort?: number;
    author?: string;
    options?: GenOptions;
    columns: GenConfigColumn[];
  }

  /** 预览文件 */
  export interface GenPreviewFile {
    path: string;
    language?: string;
    content: string;
  }

  /** 预览结果 */
  export interface GenPreview {
    config?: GenConfigBO;
    files: GenPreviewFile[];
    warnings: GenWarning[];
  }
}

/**
 * 获取代码生成配置
 */
async function getGenConfig() {
  return requestClient.get<SystemGenApi.GenConfig>(`${systemPrefixUrl}/core/gen/config`);
}

/**
 * 获取可生成的表列表
 */
async function getGenTableList(params: { includeInternal?: boolean; tableComment?: string; tableName?: string }) {
  return requestClient.get<Array<SystemGenApi.GenTable>>(`${systemPrefixUrl}/core/gen/table/list`, {
    params,
  });
}

/**
 * 获取表结构详情
 * @param tableName 表名
 */
async function getGenTableDetail(tableName: string) {
  return requestClient.get<SystemGenApi.GenTable>(`${systemPrefixUrl}/core/gen/table/${encodeURIComponent(tableName)}`);
}

/**
 * 预览生成代码
 */
async function previewGen(data: SystemGenApi.GenConfigBO) {
  return requestClient.post<SystemGenApi.GenPreview>(`${systemPrefixUrl}/core/gen/preview`, data);
}

/**
 * 下载生成代码（zip）
 */
async function downloadGen(data: SystemGenApi.GenConfigBO) {
  const blob = await requestClient.download(`${systemPrefixUrl}/core/gen/download`, {
    data,
    method: 'POST',
  });
  downloadFileFromBlobPart({
    fileName: `${data.tableName}.zip`,
    source: blob as Blob,
  });
}

export { downloadGen, getGenConfig, getGenTableDetail, getGenTableList, previewGen };
