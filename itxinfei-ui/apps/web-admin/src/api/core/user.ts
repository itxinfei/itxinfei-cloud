import type { UserInfo } from '@vben/types';

import { request, requestClient } from '#/api/request';

const userPrefixUrl = import.meta.env.VITE_USER_PREFIX_URL;
const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace CoreUserApi {
  /** 修改手机号接口参数 */
  export interface UpdatePhoneParams {
    phone: string;
    phoneCode: string;
  }

  /** 登录接口返回值 */
  export interface UpdateEmailParams {
    email: string;
    msgId: string;
    emailCode: string;
  }
}

/**
 * 获取用户信息
 */
export async function getUserInfoApi() {
  return requestClient.get<UserInfo>(`${userPrefixUrl}/core/user/loginInfo`);
}

/**
 * 获取租户配置信息
 */
export async function getTenantConfigApi(domain: string) {
  return request.get<any>(`${systemPrefixUrl}/core/tenant/configure`, {
    params: { domain },
  });
}

/**
 * 修改用户信息
 */
export async function updateUserInfoApi(userInfo: any) {
  return requestClient.put<any>(`${userPrefixUrl}/core/user/updateLogin`, userInfo);
}

/**
 * 修改密码
 */
export async function updatePasswordApi(passwordInfo: any) {
  return requestClient.put<any>(`${userPrefixUrl}/core/user/updatePassword`, passwordInfo);
}

/**
 * 修改手机号
 */
export async function updatePhoneApi(phoneData: CoreUserApi.UpdatePhoneParams) {
  return requestClient.put<boolean>(`${userPrefixUrl}/core/user/updatePhone`, phoneData);
}

/**
 * 修改邮箱
 */
export async function updateEmailApi(emailData: CoreUserApi.UpdateEmailParams) {
  return requestClient.put<boolean>(`${userPrefixUrl}/core/user/updateEmail`, emailData);
}
