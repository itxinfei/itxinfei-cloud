<script lang="ts" setup>
import type { VbenFormSchema } from '@vben/common-ui';

import type { AuthApi, SystemConfig } from '#/api';

import { computed, h, markRaw, ref } from 'vue';

import { AuthenticationLogin, SliderCaptcha, z } from '@vben/common-ui';
import { MdiAccount, MdiCloudSecurity, MdiOnepassword, MdiSecurity } from '@vben/icons';
import { $t } from '@vben/locales';

import { getCaptchaApi } from '#/api';
import { useAuthStore } from '#/store';
import { getSystemConfig } from '#/utils/system-config';
import { getTenantConfig } from '#/utils/tenant';

defineOptions({ name: 'Login' });

type CaptchaMode = 'backend' | 'none' | 'point' | 'pointCard' | 'rotate' | 'slider' | 'translate';

const captchaMode: CaptchaMode = (import.meta.env.VITE_APP_CAPTCHA || 'backend') as CaptchaMode;

// 系统配置
const systemConfig = ref<null | SystemConfig>(null);
// 租户配置
const tenantConfig = ref<any | null>(null);
const configLoaded = ref(false);

// 初始化系统配置
async function initConfig() {
  try {
    systemConfig.value = await getSystemConfig();
    if (systemConfig.value?.enableTenant) {
      tenantConfig.value = await getTenantConfig(window.location.host);
    }
  } catch (error) {
    console.error('Failed to load system config:', error);
  } finally {
    configLoaded.value = true;
  }
}

// 在组件加载时初始化配置
initConfig();

const forgetPassword = computed(() => {
  return systemConfig.value?.enableForgetPassword ?? true;
});
const phoneLogin = import.meta.env.VITE_APP_PHONE_LOGIN === 'true';
const register = computed(() => {
  return systemConfig.value?.enableRegister ?? false;
});

const defaultUser = ref({
  loginId: import.meta.env.VITE_APP_LOGIN_USER,
  passWord: import.meta.env.VITE_APP_LOGIN_PASSWORD,
  tenantCode: import.meta.env.VITE_APP_LOGIN_USER ? '000000' : '',
});

const authStore = useAuthStore();

// 验证码相关状态（仅 backend 模式使用）
const captcha = ref<AuthApi.CaptchaResult>({ image: '', key: '' });

async function fetchCaptcha() {
  captcha.value = await getCaptchaApi();
}

// 仅在 backend 验证码模式下请求验证码
if (captchaMode === 'backend') {
  fetchCaptcha();
}

// 验证码校验规则
const captchaBooleanRule = z.boolean().refine((value) => value, {
  message: $t('authentication.verifyRequiredTip'),
});

const formSchema = computed((): VbenFormSchema[] => {
  const schemas: VbenFormSchema[] = [];

  // 使用动态配置判断是否启用租户
  if (
    systemConfig.value?.enableTenant &&
    (tenantConfig.value?.tenantCode === null || tenantConfig.value?.tenantCode === undefined)
  ) {
    schemas.push({
      component: 'Input',
      componentProps: {
        placeholder: $t('page.auth.tenant'),
        size: 'large',
        prefixIcon: h(MdiCloudSecurity, { class: 'size-10' }),
      },
      defaultValue: defaultUser.value.tenantCode,
      fieldName: 'tenantCode',
      label: $t('page.auth.tenant'),
      rules: z.string().min(1, { message: $t('page.auth.tenant') }),
    });
  }

  schemas.push(
    {
      component: 'Input',
      componentProps: {
        placeholder: $t('authentication.usernameTip'),
        size: 'large',
        prefixIcon: h(MdiAccount, { class: 'size-10' }),
      },
      defaultValue: defaultUser.value.loginId,
      fieldName: 'loginId',
      label: $t('authentication.username'),
      rules: z.string().min(1, { message: $t('authentication.usernameTip') }),
    },
    {
      component: 'Input',
      componentProps: {
        placeholder: $t('authentication.passwordTip'),
        size: 'large',
        type: 'password',
        showPassword: true,
        prefixIcon: MdiOnepassword,
      },
      defaultValue: defaultUser.value.passWord,
      fieldName: 'passWord',
      label: $t('authentication.password'),
      rules: z.string().min(1, { message: $t('authentication.passwordTip') }),
    },
  );

  // 根据验证码模式添加对应字段
  if (captchaMode === 'backend') {
    schemas.push({
      component: 'Input',
      componentProps: {
        placeholder: $t('page.auth.captcha'),
        size: 'large',
        prefixIcon: h(MdiSecurity, { class: 'size-10!' }),
      },
      fieldName: 'captchaCode',
      label: $t('page.auth.captcha'),
      rules: z.string().min(1, { message: $t('page.auth.captcha') }),
      suffix: () => {
        return h('img', {
          class: 'cursor-pointer',
          src: captcha.value.image,
          onClick: fetchCaptcha,
        });
      },
    });
  } else if (captchaMode === 'slider') {
    schemas.push({
      component: markRaw(SliderCaptcha),
      fieldName: 'captcha',
      defaultValue: false,
      rules: captchaBooleanRule,
    });
  }
  // 'none' 模式：不添加验证码字段

  return schemas;
});

async function handleLogin(params: Record<string, any>) {
  if (captchaMode === 'backend') {
    try {
      return await authStore.authLogin({
        ...(systemConfig.value?.enableTenant && {
          tenantCode: tenantConfig.value?.tenantCode,
        }),
        ...params,
        captchaKey: captcha.value.key,
        grantType: 'captcha',
      });
    } catch {
      await fetchCaptcha();
      return { userInfo: null };
    }
  }

  // 前端验证码模式：移除 captcha 布尔字段，使用 password 授权
  return await authStore.authLogin({
    ...(systemConfig.value?.enableTenant && {
      tenantCode: tenantConfig.value?.tenantCode,
    }),
    ...params,
    grantType: 'password',
  });
}
</script>

<template>
  <AuthenticationLogin
    v-if="configLoaded"
    :form-schema="formSchema"
    :show-third-party-login="false"
    :show-qrcode-login="false"
    :show-code-login="phoneLogin"
    :show-register="register"
    :show-forget-password="forgetPassword"
    :loading="authStore.loginLoading"
    @submit="handleLogin" />
</template>
