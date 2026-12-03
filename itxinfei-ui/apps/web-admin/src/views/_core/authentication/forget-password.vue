<script lang="ts" setup>
import type { VbenFormSchema } from '@vben/common-ui';
import type { Recordable } from '@vben/types';

import type { SystemConfig } from '#/api/core';

import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';

import { AuthenticationForgetPassword, z } from '@vben/common-ui';
import { LOGIN_PATH } from '@vben/constants';
import { $t } from '@vben/locales';

import { sendForgetPasswordApi } from '#/api/core';
import { useMessage } from '#/composables/use-message';
import { getSystemConfig } from '#/utils/system-config';
import { getTenantConfig } from '#/utils/tenant';

defineOptions({ name: 'ForgetPassword' });
const { notify } = useMessage();
const router = useRouter();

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

const loading = ref(false);

const formSchema = computed((): VbenFormSchema[] => {
  const schemas: VbenFormSchema[] = [];

  // 使用动态配置判断是否启用租户
  if (
    systemConfig.value?.enableTenant &&
    (tenantConfig.value?.tenantCode === null || tenantConfig.value?.tenantCode === undefined)
  ) {
    schemas.push({
      component: 'VbenInput',
      componentProps: {
        placeholder: $t('system.tenant.tenantCode'),
      },
      fieldName: 'tenantCode',
      label: $t('page.auth.tenant'),
      rules: z.string().min(1, { message: $t('page.auth.tenant') }),
    });
  }

  schemas.push({
    component: 'VbenInput',
    componentProps: {
      placeholder: $t('authentication.email'),
    },
    fieldName: 'email',
    label: $t('authentication.email'),
    rules: z
      .string()
      .min(1, { message: $t('authentication.emailTip') })
      .email($t('authentication.emailValidErrorTip')),
  });

  return schemas;
});

async function handleSubmit(values: Recordable<any>) {
  loading.value = true;
  try {
    const result = await sendForgetPasswordApi({
      ...(systemConfig.value?.enableTenant && {
        tenantCode: tenantConfig.value?.tenantCode,
      }),
      ...values,
      domain: window.location.origin,
    });

    localStorage.setItem('RESET-PASSWORD', JSON.stringify(result));
    notify.success({
      title: $t('common.linkSendSuccess'),
      message: $t('common.passwordChangeTip'),
    });

    router.push(LOGIN_PATH);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <AuthenticationForgetPassword
    v-if="configLoaded"
    :form-schema="formSchema"
    :loading="loading"
    @submit="handleSubmit" />
</template>
