import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const resourcePrefixUrl = import.meta.env.VITE_RESOURCE_PREFIX_URL;

// ======================== 类型定义 ========================

export namespace ResourceFileApi {
  /** 文件信息 */
  export interface ResourceFile {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 文件名称 */
    name: string;
    /** 文件标识（加密ID，用于下载/外链） */
    mark: string;
    /** 文件类型（image/video/other） */
    fileType: string;
    /** 文件大小（字节） */
    fileSize: number;
    /** 存储类型 */
    storageType: string;
    /** 存储类型名称 */
    storageTypeStr?: string;
    /** 分组ID */
    groupId?: string;
    /** 创建时间 */
    createTime: string;
    /** 扩展参数 */
    params?: Record<string, any>;
  }

  /** 文件分组 */
  export interface FileGroup {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 分组名称 */
    name: string;
  }

  /** 存储类型选项 */
  export interface StorageTypeOption {
    code: string;
    name: string;
  }
}

// ======================== 文件操作 ========================

/**
 * 获取文件列表（分页）
 */
async function getFileList(params: Recordable<any>) {
  return requestClient.get(`${resourcePrefixUrl}/file/listPage`, {
    params,
  });
}

/**
 * 获取文件详情
 */
async function getFileDetail(id: string) {
  return requestClient.get<ResourceFileApi.ResourceFile>(`${resourcePrefixUrl}/file/get`, { params: { id } });
}

/**
 * 删除文件
 * @param ids 文件ID，多个用逗号分隔
 */
async function deleteFile(ids: string) {
  return requestClient.delete(`${resourcePrefixUrl}/file/delete`, {
    params: { ids },
  });
}

/**
 * 更新文件信息
 */
async function updateFile(data: Partial<ResourceFileApi.ResourceFile>) {
  return requestClient.put(`${resourcePrefixUrl}/file/update`, data);
}

/**
 * 获取文件外链
 * @param id
 */
async function getFileUrl(id: string) {
  return requestClient.get<string>(`${resourcePrefixUrl}/file/url/${id}`);
}

export const downloadUrl = `${resourcePrefixUrl}/file/download/`;

/**
 * 下载文件
 * @param row
 */
async function downloadFile(id: string) {
  return await requestClient.download(`${downloadUrl}${id}`, {
    method: 'GET',
  });
}

/**
 * 上传文件
 * @param data
 */
async function uploadFile(data: { file: File; groupId?: string; storageType: string }) {
  return requestClient.upload(`${resourcePrefixUrl}/file/upload`, data);
}

/**
 * 获取存储类型列表
 */
async function getStorageTypeList() {
  return requestClient.get<ResourceFileApi.StorageTypeOption[]>(`${resourcePrefixUrl}/file/storageType`);
}

/**
 * 移动文件到分组
 */
async function moveFile(data: { groupId: string; ids: string[] }) {
  return requestClient.post(`${resourcePrefixUrl}/file/move`, data);
}

// ======================== 文件分组 ========================

/**
 * 获取文件分组列表
 */
async function getGroupList(params?: Recordable<any>) {
  return requestClient.get<ResourceFileApi.FileGroup[]>(`${resourcePrefixUrl}/file/group/list`, { params });
}

/**
 * 新增文件分组
 */
async function addGroup(data: Partial<ResourceFileApi.FileGroup>) {
  return requestClient.post(`${resourcePrefixUrl}/file/group/add`, data);
}

/**
 * 更新文件分组
 */
async function updateGroup(data: ResourceFileApi.FileGroup) {
  return requestClient.put(`${resourcePrefixUrl}/file/group/update`, data);
}

/**
 * 删除文件分组
 */
async function deleteGroup(id: string) {
  return requestClient.delete(`${resourcePrefixUrl}/file/group/delete/${id}`);
}

export {
  addGroup,
  deleteFile,
  deleteGroup,
  downloadFile,
  getFileDetail,
  getFileList,
  getFileUrl,
  getGroupList,
  getStorageTypeList,
  moveFile,
  updateFile,
  updateGroup,
  uploadFile,
};
