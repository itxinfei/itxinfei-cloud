<script lang="ts" setup>
import type { VbenFormSchema } from '@vben/common-ui';
import type { Recordable } from '@vben/types';

import type { SystemConfig } from '#/api/core';

import { computed, h, ref, useTemplateRef } from 'vue';

import { AuthenticationCodeLogin, z } from '@vben/common-ui';
import { createIconifyIcon, MdiCloudSecurity } from '@vben/icons';
import { $t } from '@vben/locales';

import { getCaptchaPhone } from '#/api/core';
import { useMessage } from '#/composables/use-message';
import { useAuthStore } from '#/store';
import { getSystemConfig } from '#/utils/system-config';
import { getTenantConfig } from '#/utils/tenant';

defineOptions({ name: 'CodeLogin' });

const authStore = useAuthStore();
const loading = ref(false);
const sendCodeLoading = ref(false);
const CODE_LENGTH = 6;
const loginRef = useTemplateRef<InstanceType<typeof AuthenticationCodeLogin>>('loginRef');
const { notify } = useMessage();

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
        prefixIcon: h(MdiCloudSecurity, { class: 'size-25' }),
      },
      fieldName: 'tenantCode',
      label: $t('page.auth.tenant'),
      rules: z.string().min(1, { message: $t('page.auth.tenant') }),
    });
  }

  schemas.push(
    {
      component: 'Input',
      componentProps: {
        placeholder: $t('common.pleaseEnter', [$t('authentication.mobile')]),
        size: 'large',
        prefixIcon: h(createIconifyIcon('mdi:cellphone'), { class: 'size-25' }),
      },
      fieldName: 'phone',
      label: $t('authentication.mobile'),
      rules: z
        .string()
        .min(1, { message: $t('authentication.mobileTip') })
        .refine((v) => /^\d{11}$/.test(v), {
          message: $t('authentication.mobileErrortip'),
        }),
    },
    {
      component: 'VbenPinInput',
      componentProps: () => ({
        codeLength: CODE_LENGTH,
        createText: (countdown: number) => {
          const text = countdown > 0 ? $t('authentication.sendText', [countdown]) : $t('authentication.sendCode');
          return text;
        },
        loading: sendCodeLoading.value,
        placeholder: $t('authentication.code'),
        handleSendCode: async () => {
          const formApi = loginRef.value?.getFormApi();
          if (!formApi) {
            throw new Error('表单未初始化');
          }

          // 验证手机号字段
          await formApi.validateField('phone');
          const isPhoneValid = await formApi.isFieldValid('phone');
          if (!isPhoneValid) {
            throw new Error('手机号校验失败');
          }

          // 设置发送按钮加载状态
          sendCodeLoading.value = true;
          try {
            // 获取手机号
            const { phone } = await formApi.getValues();

            // 调用发送验证码API
            await getCaptchaPhone(phone);
            notify.success($t('page.auth.codeSentTo', [phone]));
          } finally {
            sendCodeLoading.value = false;
          }
        },
      }),
      fieldName: 'phoneCode',
      label: $t('authentication.code'),
      rules: z.string().length(CODE_LENGTH, {
        message: $t('authentication.codeTip', [CODE_LENGTH]),
      }),
    },
  );

  return schemas;
});
/**
 * 异步处理登录操作
 * Asynchronously handle the login process
 * @param values 登录表单数据
 */
async function handleLogin(values: Recordable<any>) {
  loading.value = true;
  try {
    await authStore.authLogin({
      ...(systemConfig.value?.enableTenant && {
        tenantCode: tenantConfig.value?.tenantCode,
      }),
      ...values,
      grantType: 'phone',
    });
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <AuthenticationCodeLogin
    v-if="configLoaded"
    ref="loginRef"
    :form-schema="formSchema"
    :loading="loading"
    @submit="handleLogin" />
</template>
