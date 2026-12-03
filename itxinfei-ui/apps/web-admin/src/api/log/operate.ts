import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const logPrefixUrl = import.meta.env.VITE_LOG_PREFIX_URL;

export namespace LogOperateApi {
  /** 操作日志 */
  export interface OperateLog {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 标题 */
    title?: string;
    /** 业务类型 */
    businessType?: number;
    /** 业务类型名称 */
    businessTypeStr?: string;
    /** 服务名称 */
    serverName?: string;
    /** 服务器IP */
    serverIp?: string;
    /** 运行环境 */
    env?: string;
    /** 客户端IP */
    operIp?: string;
    /** 操作用户 */
    operName?: string;
    /** 请求客户端 */
    clientCode?: string;
    /** 请求接口 */
    url?: string;
    /** 请求方式 */
    method?: string;
    /** 请求参数 */
    param?: string;
    /** 返回内容 */
    returnContent?: string;
    /** 请求类 */
    methodClass?: string;
    /** 请求方法 */
    methodName?: string;
    /** 操作状态 */
    status?: number;
    /** 记录时间 */
    createTime?: string;
    /** 错误信息 */
    errorMsg?: string;
  }
}

/**
 * 获取操作日志列表（分页）
 */
async function getOperateLogList(params: Recordable<any>) {
  return requestClient.get<Array<LogOperateApi.OperateLog>>(`${logPrefixUrl}/log/operate/list`, { params });
}

export { getOperateLogList };
