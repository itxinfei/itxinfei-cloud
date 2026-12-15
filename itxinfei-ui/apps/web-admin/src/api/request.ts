/**
 * 该文件可自行根据业务逻辑进行调整
 */
import type { RequestClientOptions } from '@vben/request';

import type { AuthApi, SystemConfig } from '#/api/core';

import { useAppConfig } from '@vben/hooks';
import { preferences } from '@vben/preferences';
import {
  authenticateResponseInterceptor,
  defaultResponseInterceptor,
  errorMessageResponseInterceptor,
  RequestClient,
} from '@vben/request';
import { useAccessStore } from '@vben/stores';
import { generatorBase64 } from '@vben/utils';

import { useMessage } from '#/composables/use-message';
import { installDemoAdapter } from '#/demo/adapter';
import { router } from '#/router';
import { useAuthStore } from '#/store';
import { getSystemConfig } from '#/utils/system-config';

import { refreshTokenApi } from './core';
const { message } = useMessage();
const { apiURL } = useAppConfig(import.meta.env, import.meta.env.PROD);

// 缓存系统配置
let systemConfigCache: null | SystemConfig = null;

/**
 * 获取系统配置（带缓存）
 */
async function getSystemConfigCache(): Promise<SystemConfig> {
  if (!systemConfigCache) {
    systemConfigCache = await getSystemConfig();
  }
  return systemConfigCache;
}

function formatClient() {
  return `Basic ${generatorBase64(`${preferences.app.client.code}:${preferences.app.client.secret}`)}`;
}

function createRequestClient(baseURL: string, options?: RequestClientOptions) {
  const client = new RequestClient({
    ...options,
    baseURL,
    headers: {
      'itxinfei-auth': formatClient(),
    },
  });

  /**
   * 重新认证逻辑
   */
  async function doReAuthenticate() {
    console.warn('Access token or refresh token is invalid or expired. ');
    const accessStore = useAccessStore();
    const authStore = useAuthStore();
    accessStore.setToken(null);
    if (preferences.app.loginExpiredMode === 'modal' && accessStore.isAccessChecked) {
      accessStore.setLoginExpired(true);
    } else {
      await authStore.logout();
    }
  }

  /**
   * 刷新token逻辑
   */
  async function doRefreshToken() {
    const accessStore = useAccessStore();
    const config = await getSystemConfigCache();
    const data = await refreshTokenApi({
      ...(config.enableTenant && { tenantCode: accessStore.tenant }),
      refreshToken: accessStore.token?.refreshToken || '',
      grantType: 'refresh_token',
    });
    accessStore.setToken(data);
    return data;
  }

  function formatToken(token: AuthApi.LoginResult | null) {
    return token ? `${token?.tokenType} ${token?.accessToken}` : null;
  }

  // 请求头处理
  client.addRequestInterceptor({
    fulfilled: async (config) => {
      const accessStore = useAccessStore();
      const systemConfig = await getSystemConfigCache();

      config.headers.Authorization = formatToken(accessStore.token);
      config.headers[systemConfig.languageCodeHeader] = preferences.app.locale;

      if (systemConfig.enableTenant) {
        config.headers[systemConfig.tenantCodeHeader] = accessStore.tenant;
      }

      config.headers[systemConfig.menuCodeHeader] =
        router.currentRoute.value.meta.code ?? router.currentRoute.value.name ?? '';

      return config;
    },
  });

  // 处理返回的响应数据格式
  client.addResponseInterceptor(
    defaultResponseInterceptor({
      codeField: 'code',
      dataField: 'data',
      successCode: 200,
    }),
  );

  // token过期的处理
  client.addResponseInterceptor(
    authenticateResponseInterceptor({
      client,
      doReAuthenticate,
      doRefreshToken,
      enableRefreshToken: preferences.app.enableRefreshToken,
      formatToken,
    }),
  );

  // 通用的错误处理,如果没有进入上面的错误处理逻辑，就会进入这里
  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      // 这里可以根据业务进行定制,你可以拿到 error 内的信息进行定制化处理，根据不同的 code 做不同的提示，而不是直接使用 message.error 提示 msg
      // 当前mock接口返回的错误字段是 error 或者 message
      const responseData = error?.response?.data ?? {};
      const errorMessage = responseData?.message ?? '';
      // 如果没有错误信息，则会根据状态码进行提示

      const err: string = error?.toString?.() ?? '';

      /**
       * 导航到错误页面但不改变浏览器地址栏 URL
       * 使用 router.replace 渲染目标组件，再用 history.replaceState 恢复原始地址
       * 这样 Vue Router 内部状态指向错误页组件（正确渲染），但地址栏保持不变
       */
      async function navigateToErrorPage(path: string) {
        const currentFullPath = router.currentRoute.value.fullPath;
        await router.replace(path);
        window.history.replaceState(history.state, '', currentFullPath);
      }

      if (err?.includes('Network Error')) {
        navigateToErrorPage('/offline');
      } else if (error?.response?.status === 502) {
        navigateToErrorPage('/internalError');
      } else if (error?.response?.status === 403 || error?.response?.data?.code === 403) {
        router.push('/forbidden');
      } else {
        message.error(errorMessage || msg);
      }
    }),
  );

  return client;
}

function createBaseRequestClient(baseURL: string, options?: RequestClientOptions) {
  const client = new RequestClient({
    ...options,
    baseURL,
    headers: {
      'itxinfei-auth': formatClient(),
    },
  });

  // 请求头处理
  client.addRequestInterceptor({
    fulfilled: async (config) => {
      const accessStore = useAccessStore();
      const systemConfig = await getSystemConfigCache();

      config.headers[systemConfig.languageCodeHeader] = preferences.app.locale;

      if (systemConfig.enableTenant) {
        config.headers[systemConfig.tenantCodeHeader] = accessStore.tenant;
      }

      return config;
    },
  });

  // 处理返回的响应数据格式
  client.addResponseInterceptor(
    defaultResponseInterceptor({
      codeField: 'code',
      dataField: 'data',
      successCode: 200,
    }),
  );

  // 通用的错误处理,如果没有进入上面的错误处理逻辑，就会进入这里
  client.addResponseInterceptor(
    errorMessageResponseInterceptor((msg: string, error) => {
      // 这里可以根据业务进行定制,你可以拿到 error 内的信息进行定制化处理，根据不同的 code 做不同的提示，而不是直接使用 message.error 提示 msg
      // 当前mock接口返回的错误字段是 error 或者 message
      const responseData = error?.response?.data ?? {};
      const errorMessage = responseData?.error ?? responseData?.message ?? '';
      // 如果没有错误信息，则会根据状态码进行提示
      message.error(errorMessage || msg);
    }),
  );

  return client;
}

export const requestClient = createRequestClient(apiURL, {
  responseReturn: 'data',
  paramsSerializer: 'comma',
});

export const baseRequestClient = createBaseRequestClient(apiURL, {
  responseReturn: 'data',
  paramsSerializer: 'comma',
});

export const request = new RequestClient({
  responseReturn: 'data',
  paramsSerializer: 'comma',
  baseURL: apiURL,
  headers: {
    'itxinfei-auth': formatClient(),
  },
});

// 演示模式：所有接口改由本地假数据应答，不发起任何网络请求
if (import.meta.env.VITE_DEMO_MODE === 'true') {
  installDemoAdapter([requestClient, baseRequestClient, request]);
}
