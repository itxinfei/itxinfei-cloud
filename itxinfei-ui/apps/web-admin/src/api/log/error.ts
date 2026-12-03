import type { Recordable } from '@vben/types';

import { requestClient } from '#/api/request';

const logPrefixUrl = import.meta.env.VITE_LOG_PREFIX_URL;

export namespace LogErrorApi {
  /** 错误日志 */
  export interface ErrorLog {
    [key: string]: any;
    /** 主键 */
    id: string;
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
    /** 报错类名 */
    methodClass?: string;
    /** 报错方法名 */
    methodName?: string;
    /** 报错行号 */
    lineNumber?: number;
    /** 异常名称 */
    exceptionName?: string;
    /** 记录时间 */
    createTime?: string;
    /** message */
    message?: string;
    /** 错误信息 */
    error?: string;
  }
}

/**
 * 获取错误日志列表（分页）
 */
async function getErrorLogList(params: Recordable<any>) {
  return requestClient.get<Array<LogErrorApi.ErrorLog>>(`${logPrefixUrl}/log/error/list`, { params });
}

export { getErrorLogList };
