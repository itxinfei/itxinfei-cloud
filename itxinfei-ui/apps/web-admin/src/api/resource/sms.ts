import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const resourcePrefixUrl = import.meta.env.VITE_RESOURCE_PREFIX_URL;

// ======================== 类型定义 ========================

export namespace ResourceSmsApi {
  /** 短信配置 */
  export interface SmsConfig {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 名称 */
    name: string;
    /** 编号 */
    code: string;
    /** 分类（ali/tencent等） */
    category: string;
    /** accessKey */
    accessKey: string;
    /** secretKey */
    secretKey: string;
    /** 模板ID */
    template: string;
    /** 短信签名 */
    sign: string;
    /** 区域ID */
    regionId?: string;
    /** 模板参数（逗号分隔） */
    parameters?: string;
    /** 扩展参数 */
    params?: Record<string, any>;
  }

  /** 短信调试参数 */
  export interface SmsTestParams {
    /** 手机号 */
    phone: string;
    /** 编号名称 */
    codeName: string;
    [key: string]: any;
  }
}

// ======================== 接口函数 ========================

/**
 * 获取短信配置列表
 */
async function getSmsList(params: Recordable<any>) {
  return requestClient.get(`${resourcePrefixUrl}/sms/list`, {
    params,
  });
}

/**
 * 新增短信配置
 */
async function createSms(data: Omit<ResourceSmsApi.SmsConfig, 'id'>) {
  const submitData = { ...data };
  // parameters 如果是数组，转为逗号分隔字符串
  if (Array.isArray(submitData.parameters)) {
    submitData.parameters = submitData.parameters.join(',');
  }
  return requestClient.post(`${resourcePrefixUrl}/sms/add`, submitData);
}

/**
 * 更新短信配置
 */
async function updateSms(data: ResourceSmsApi.SmsConfig) {
  const submitData = { ...data };
  // parameters 如果是数组，转为逗号分隔字符串
  if (Array.isArray(submitData.parameters)) {
    submitData.parameters = submitData.parameters.join(',');
  }
  return requestClient.put(`${resourcePrefixUrl}/sms/update`, submitData);
}

/**
 * 删除短信配置
 * @param ids 配置ID，多个用逗号分隔
 */
async function deleteSms(ids: string) {
  return requestClient.delete(`${resourcePrefixUrl}/sms/delete`, {
    params: { ids },
  });
}

/**
 * 短信调试（发送测试短信）
 */
async function testSms(data: ResourceSmsApi.SmsTestParams) {
  return requestClient.post(`${resourcePrefixUrl}/sms/test`, data);
}

export { createSms, deleteSms, getSmsList, testSms, updateSms };
