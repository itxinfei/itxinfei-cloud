<script lang="ts" setup>
import type { VbenFormSchema } from '@vben/common-ui';
import type { Recordable } from '@vben/types';

import type { SystemConfig } from '#/api/core';

import { computed, h, ref } from 'vue';
import { useRouter } from 'vue-router';

import { AuthenticationRegister, z } from '@vben/common-ui';
import { LOGIN_PATH } from '@vben/constants';
import { $t } from '@vben/locales';

import { registerApi } from '#/api/core';
import { useMessage } from '#/composables/use-message';
import { getSystemConfig } from '#/utils/system-config';
import { getTenantConfig } from '#/utils/tenant';

defineOptions({ name: 'Register' });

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

  schemas.push(
    {
      component: 'VbenInput',
      componentProps: {
        placeholder: $t('system.user.nickName'),
      },
      fieldName: 'nickName',
      label: $t('system.user.nickName'),
      rules: z.string().min(1, {
        message: $t('common.pleaseEnter', [$t('system.user.nickName')]),
      }),
    },
    {
      component: 'VbenInput',
      componentProps: {
        placeholder: $t('system.user.loginId'),
      },
      fieldName: 'loginId',
      label: $t('authentication.username'),
      rules: z.string().min(1, { message: $t('authentication.usernameTip') }),
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        passwordStrength: true,
        placeholder: $t('authentication.password'),
      },
      fieldName: 'password',
      label: $t('authentication.password'),
      renderComponentContent() {
        return {
          strengthText: () => $t('authentication.passwordStrength'),
        };
      },
      rules: z.string().min(1, { message: $t('authentication.passwordTip') }),
    },
    {
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: $t('authentication.confirmPassword'),
      },
      dependencies: {
        rules(values) {
          const { password } = values;
          return z
            .string({ error: ({ input }) => (input === undefined ? $t('authentication.passwordTip') : undefined) })
            .min(1, { message: $t('authentication.passwordTip') })
            .refine((value) => value === password, {
              message: $t('authentication.confirmPasswordTip'),
            });
        },
        triggerFields: ['password'],
      },
      fieldName: 'confirmPassword',
      label: $t('authentication.confirmPassword'),
    },
    {
      component: 'VbenCheckbox',
      fieldName: 'agreePolicy',
      renderComponentContent: () => ({
        default: () =>
          h('span', [
            $t('authentication.agree'),
            h(
              'a',
              {
                class: 'vben-link ml-1 ',
                href: '',
              },
              `${$t('authentication.privacyPolicy')} & ${$t('authentication.terms')}`,
            ),
          ]),
      }),
      rules: z.boolean().refine((value) => !!value, {
        message: $t('authentication.agreeTip'),
      }),
    },
  );

  return schemas;
});

async function handleSubmit(values: Recordable<any>) {
  loading.value = true;
  try {
    await registerApi({
      ...(systemConfig.value?.enableTenant && {
        tenantCode: tenantConfig.value?.tenantCode,
      }),
      ...values,
    });
    notify.success($t('common.registerSuccess'));

    await router.push(LOGIN_PATH);
  } finally {
    loading.value = false;
  }
}
</script>

<template>
  <AuthenticationRegister v-if="configLoaded" :form-schema="formSchema" :loading="loading" @submit="handleSubmit" />
</template>
