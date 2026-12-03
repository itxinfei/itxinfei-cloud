import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const resourcePrefixUrl = import.meta.env.VITE_RESOURCE_PREFIX_URL;

// ======================== 类型定义 ========================

export namespace ResourceOssApi {
  /** 对象存储配置 */
  export interface OssConfig {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 名称 */
    name: string;
    /** 编号 */
    code: string;
    /** 是否内置数据 */
    isSystem: boolean;
    /** 是否默认 */
    isDefault: boolean;
    /** 分类（ali/qiniu/aws/minio等） */
    category: string;
    /** accessKey */
    accessKey: string;
    /** secretKey */
    secretKey: string;
    /** 资源地址 */
    internalAddress?: string;
    /** 外链地址 */
    externalAddress?: string;
    /** 存储桶 */
    bucketName: string;
    /** 区域 */
    region?: string;
    /** 扩展参数 */
    params?: Record<string, any>;
  }
}

// ======================== 接口函数 ========================

/**
 * 获取对象存储列表
 */
async function getOssList(params: Recordable<any>) {
  return requestClient.get(`${resourcePrefixUrl}/oss/list`, {
    params,
  });
}

/**
 * 新增对象存储配置
 */
async function createOss(data: Omit<ResourceOssApi.OssConfig, 'id'>) {
  return requestClient.post(`${resourcePrefixUrl}/oss/add`, data);
}

/**
 * 更新对象存储配置
 */
async function updateOss(data: ResourceOssApi.OssConfig) {
  return requestClient.put(`${resourcePrefixUrl}/oss/update`, data);
}

/**
 * 设置默认对象存储配置
 */
async function setDefault(id: string) {
  return requestClient.post(`${resourcePrefixUrl}/oss/default/${id}`);
}

/**
 * 删除对象存储配置
 * @param ids 配置ID，多个用逗号分隔
 */
async function deleteOss(ids: string) {
  return requestClient.delete(`${resourcePrefixUrl}/oss/delete/${ids}`);
}

export { createOss, deleteOss, getOssList, setDefault, updateOss };
