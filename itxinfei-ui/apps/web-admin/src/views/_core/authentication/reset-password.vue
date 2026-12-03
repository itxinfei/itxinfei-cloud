<script lang="ts" setup>
import type { VbenFormSchema } from '@vben/common-ui';

import type { AuthApi } from '#/api/core';

import { computed, onMounted, reactive, ref } from 'vue';
import { useRouter } from 'vue-router';

import { useVbenForm, VbenButton, z } from '@vben/common-ui';
import { LOGIN_PATH } from '@vben/constants';
import { $t } from '@vben/locales';

import { forgetPasswordApi } from '#/api/core';
import { useMessage } from '#/composables/use-message';

defineOptions({
  name: 'ResetPassword',
});

const { notify } = useMessage();

const resetData = ref<AuthApi.SendEmailCodeResult | null>(null);
const loading = ref(false);

const [Form, formApi] = useVbenForm(
  reactive({
    commonConfig: {
      hideLabel: true,
      hideRequiredMark: true,
    },
    schema: computed(
      () =>
        [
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
                  .string({
                    error: ({ input }) => (input === undefined ? $t('authentication.passwordTip') : undefined),
                  })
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
        ] as VbenFormSchema[],
    ),
    showDefaultActions: false,
  }),
);

const router = useRouter();

async function handleSubmit() {
  if (!resetData.value) {
    notify.error($t('common.passwordResetTip'));
    return;
  }

  const { valid } = await formApi.validate();
  const values = await formApi.getValues();
  if (valid) {
    loading.value = true;
    try {
      await forgetPasswordApi({
        ...values,
        msgId: resetData.value.msgId,
        userId: resetData.value.userId,
      });
      notify.success({
        title: $t('common.passwordResetSuccess'),
        message: $t('common.passwordResetDesc'),
      });
      localStorage.removeItem('RESET-PASSWORD');

      router.push(LOGIN_PATH);
    } finally {
      loading.value = false;
    }
  }
}

onMounted(() => {
  const cached = localStorage.getItem('RESET-PASSWORD');
  if (cached) {
    resetData.value = JSON.parse(cached);
  } else {
    notify.error($t('common.passwordResetTip'));
    router.push(LOGIN_PATH);
  }
});
</script>

<template>
  <div>
    <div class="mb-7 sm:mx-auto sm:w-full sm:max-w-md">
      <h2 class="mb-3 text-3xl/9 font-bold tracking-tight text-foreground lg:text-4xl">
        {{ $t('common.createNewPassword') }} 🔐
      </h2>

      <p class="lg:text-md text-sm text-muted-foreground">
        {{ $t('common.passwordResetDescTip', [resetData?.nickName || '']) }}
      </p>
    </div>
    <Form />

    <VbenButton
      :class="{
        'cursor-wait': loading,
      }"
      :loading="loading"
      aria-label="register"
      class="mt-2 w-full"
      @click="handleSubmit">
      {{ $t('system.user.resetPassword') }}
    </VbenButton>
  </div>
</template>
