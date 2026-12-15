import type { Recordable } from '@vben/types';

import { downloadFileFromBlob } from '@vben/utils';

import { requestClient } from '#/api/request';
import { useMessage } from '#/composables/use-message';

const { message } = useMessage();
const userPrefixUrl = import.meta.env.VITE_USER_PREFIX_URL;

export namespace SystemUserApi {
  /** 系统用户 */
  export interface SystemUser {
    [key: string]: any;
    /** 主键 */
    id: string;
    /** 登录名 */
    loginId: string;
    /** 用户昵称 */
    nickName: string;
    /** 用户姓名 */
    userName?: string;
    /** 用户类型 */
    userType?: number;
    /** 部门ID */
    orgId?: string;
    /** 部门名称 */
    orgName?: string;
    /** 岗位ID */
    postId?: string;
    /** 是否激活 */
    activationStatus?: boolean;
    /** 在线状态 */
    onLine?: number;
    /** 证件类型 */
    idType?: number;
    /** 证件号码 */
    idNo?: string;
    /** 电子邮箱 */
    email?: string;
    /** 电话 */
    telephone?: string;
    /** 地址 */
    address?: string;
    /** 邮编 */
    postCode?: string;
    /** 出生日期 */
    birthday?: string;
    /** 最近登陆时间 */
    lastLoginTime?: string;
    /** 登陆次数 */
    loginCount?: number;
    /** 创建时间 */
    createTime?: string;
    /** 更新时间 */
    updateTime?: string;
    /** 角色ID列表 */
    roleIds?: string | string[];
    /** 角色名称 */
    roleName?: string;
  }

  /** 在线用户信息 */
  export interface OnlineUser {
    /** 用户ID */
    userId: string;
    /** 客户端标识 */
    client: string;
    /** 登录IP */
    ip: string;
    /** 登录时间 */
    date: string;
    /** Token */
    token: string;
    /** 是否已下线（前端状态） */
    flag?: boolean;
  }
}

/**
 * 获取用户列表（分页）
 */
async function getUserList(params: Recordable<any>) {
  return requestClient.get<Array<SystemUserApi.SystemUser>>(`${userPrefixUrl}/core/user/list`, { params });
}

/**
 * 创建用户
 */
async function createUser(
  data: Omit<
    SystemUserApi.SystemUser,
    'createTime' | 'id' | 'lastLoginTime' | 'loginCount' | 'orgName' | 'roleName' | 'updateTime'
  >,
) {
  return requestClient.post(`${userPrefixUrl}/core/user/add`, data);
}

/**
 * 更新用户
 */
async function updateUser(data: SystemUserApi.SystemUser) {
  return requestClient.put(`${userPrefixUrl}/core/user/update`, data);
}

/**
 * 删除用户
 * @param ids 用户 ID，多个用逗号分隔
 */
async function deleteUser(ids: string) {
  return requestClient.delete(`${userPrefixUrl}/core/user/delete`, {
    params: { ids },
  });
}

/**
 * 重置用户密码
 * @param ids 用户 ID，多个用逗号分隔
 */
async function resetPassword(ids: string[]) {
  return requestClient.put(`${userPrefixUrl}/core/user/resetPassword`, { ids });
}

/**
 * 分配角色
 */
async function addRoles(data: { roleIds: string[]; userIds: string[] }) {
  return requestClient.post(`${userPrefixUrl}/core/user/addRole`, data);
}

/**
 * 获取用户在线信息
 * @param userId 用户 ID
 */
async function getOnlineUsers(userId: string) {
  return requestClient.get<Array<SystemUserApi.OnlineUser>>(`${userPrefixUrl}/core/user/online`, {
    params: { userId },
  });
}

/**
 * 将用户踢下线
 */
async function offlineUser(data: { token: string; userId: string }) {
  return requestClient.post<boolean>(`${userPrefixUrl}/core/user/offline`, data);
}

/**
 * 启用或禁用用户
 * @param id 用户 ID
 * @param status 是否启用
 */
async function enableUser(id: string, status: boolean) {
  return requestClient.post(`${userPrefixUrl}/core/user/enable/${id}`, {
    status,
  });
}

/**
 * 导出用户数据
 * @param params 查询参数
 */
async function exportUser(params?: Recordable<any>) {
  // 演示模式没有真实文件流，避免下载到 0 字节的 xlsx
  if (import.meta.env.VITE_DEMO_MODE === 'true') {
    message.info('演示环境不提供 Excel 导出，请下载源码后本地体验');
    return;
  }
  const blob = await requestClient.download(`${userPrefixUrl}/core/user/exportUser`, {
    method: 'GET',
    params,
  });
  downloadFileFromBlob({ source: blob as Blob, fileName: '用户数据.xlsx' });
}

/**
 * 导入用户数据
 * @param file 上传的文件
 * @param isCover 是否覆盖
 */
async function importUser(file: File, isCover: number) {
  return requestClient.upload(`${userPrefixUrl}/core/user/importUser`, {
    file,
    isCover,
  });
}

/**
 * 下载导入用户模板
 */
async function downloadTemplate() {
  // 演示模式没有真实文件流，避免下载到 0 字节的 xlsx
  if (import.meta.env.VITE_DEMO_MODE === 'true') {
    message.info('演示环境不提供导入模板下载，请下载源码后本地体验');
    return;
  }
  const blob = await requestClient.download(`${userPrefixUrl}/core/user/downloadTemplate`);
  downloadFileFromBlob({ source: blob as Blob, fileName: '用户导入模板.xlsx' });
}

export {
  addRoles,
  createUser,
  deleteUser,
  downloadTemplate,
  enableUser,
  exportUser,
  getOnlineUsers,
  getUserList,
  importUser,
  offlineUser,
  resetPassword,
  updateUser,
};
