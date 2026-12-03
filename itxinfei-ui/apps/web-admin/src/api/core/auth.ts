import { baseRequestClient, requestClient } from '#/api/request';

const authPrefixUrl = import.meta.env.VITE_AUTH_PREFIX_URL;
const systemPrefixUrl = import.meta.env.VITE_SYSTEM_PREFIX_URL;

export namespace AuthApi {
  /** 登录接口参数 */
  export interface LoginParams {
    tenantCode?: null | string;
    passWord?: string;
    loginId?: string;
    refreshToken?: string;
    grantType: string;
    captchaCode?: string;
    captchaKey?: string;
  }

  /** 登录接口返回值 */
  export interface LoginResult {
    accessToken: string;
    tokenType: string;
    refreshToken: string;
    expiresIn: number;
  }

  /** 登录接口参数 */
  export interface CaptchaResult {
    key: string;
    image: string;
  }

  /** 发送邮箱返回参数 */
  export interface SendEmailCodeResult {
    userId: string;
    msgId: string;
    nickName: string;
  }
}

/**
 * 登录
 */
export async function loginApi(data: AuthApi.LoginParams) {
  return baseRequestClient.post<AuthApi.LoginResult>(`${authPrefixUrl}/auth/login`, data);
}

/**
 * 刷新accessToken
 */
export async function refreshTokenApi(data: AuthApi.LoginParams) {
  return baseRequestClient.post<AuthApi.LoginResult>(`${authPrefixUrl}/auth/login`, data);
}
/**
 * 退出登录
 */
export async function logoutApi(userId: string) {
  return requestClient.get(`${authPrefixUrl}/auth/logout?userId=${userId}`, {
    withCredentials: true,
  });
}

/**
 * 获取用户权限码
 */
export async function getAccessCodesApi() {
  return requestClient.get<string[]>(`${systemPrefixUrl}/core/function/but/code`);
}

/**
 * 获取验证码
 */
export async function getCaptchaApi() {
  return baseRequestClient.get<any>(`${authPrefixUrl}/auth/captcha`);
}

/**
 * 发送手机验证码
 * @param phone 手机号
 * @return 是否发送成功
 */
export async function getCaptchaPhone(phone: string) {
  return baseRequestClient.get<boolean>(`${authPrefixUrl}/auth/captcha/${phone}`);
}

/**
 * 发送邮箱验证码
 *
 * @param email 邮箱
 * @return 验证码ID
 */
export async function getCaptchaEmail(email: string) {
  return baseRequestClient.get<string>(`${authPrefixUrl}/auth/sendEmailCode/${email}`);
}

/**
 * 注册
 *
 * @param user 用户信息
 */
export async function registerApi(user: any) {
  return baseRequestClient.post<string>(`${authPrefixUrl}/auth/register`, user);
}

/**
 * 发送忘记密码链接
 *
 * @param data 数据
 */
export async function sendForgetPasswordApi(data: any) {
  return baseRequestClient.post<AuthApi.SendEmailCodeResult>(`${authPrefixUrl}/auth/sendForgetPasswordLink`, data);
}

/**
 * 忘记密码
 *
 * @param data 数据
 */
export async function forgetPasswordApi(data: any) {
  return baseRequestClient.put<boolean>(`${authPrefixUrl}/auth/forgetPassword`, data);
}
