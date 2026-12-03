<script setup lang="ts">
import type { VbenFormSchema } from '#/adapter/form';

import { computed } from 'vue';

import { ProfilePasswordSetting, z } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { updatePasswordApi } from '#/api/core';
import { useMessage } from '#/composables/use-message';

const { message } = useMessage();

const formSchema = computed((): VbenFormSchema[] => {
  return [
    {
      fieldName: 'oldPw',
      label: $t('common.oldPassword'),
      component: 'VbenInputPassword',
      componentProps: {
        placeholder: $t('common.enterOldPassword'),
      },
    },
    {
      fieldName: 'newPw',
      label: $t('common.newPassword'),
      component: 'VbenInputPassword',
      componentProps: {
        passwordStrength: true,
        placeholder: $t('common.enterNewPassword'),
      },
    },
    {
      fieldName: 'confirmPassword',
      label: $t('common.confirmPassword'),
      component: 'VbenInputPassword',
      componentProps: {
        passwordStrength: true,
        placeholder: $t('common.reenterNewPassword'),
      },
      dependencies: {
        rules(values) {
          const { newPw } = values;
          return z
            .string({ error: ({ input }) => (input === undefined ? $t('common.reenterNewPassword') : undefined) })
            .min(1, { message: $t('common.reenterNewPassword') })
            .refine((value) => value === newPw, {
              message: $t('common.passwordMismatch'),
            });
        },
        triggerFields: ['newPw'],
      },
    },
  ];
});

const handleSubmit = async (values: any) => {
  await updatePasswordApi(values);
  message.success($t('common.passwordChangeSuccess'));
};
</script>
<template>
  <ProfilePasswordSetting class="w-1/3" :form-schema="formSchema" :handle-submit="handleSubmit" />
</template>
