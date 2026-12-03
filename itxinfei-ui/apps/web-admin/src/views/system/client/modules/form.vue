<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemClientApi } from '#/api/system/client';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { createClient, updateClient } from '#/api/system/client';
import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemClientApi.SystemClient>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('system.client.name'),
    rules: 'required',
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'clientCode',
    label: $t('system.client.clientCode'),
    rules: z
      .string()
      .min(1, $t('common.pleaseEnter', [$t('system.client.clientCode')]))
      .regex(/^[a-zA-Z0-9]+$/, $t('system.client.clientCodeRule')),
  },
  {
    component: 'Input',
    fieldName: 'clientSecret',
    label: $t('system.client.clientSecret'),
    rules: z
      .string()
      .min(1, $t('common.pleaseEnter', [$t('system.client.clientSecret')]))
      .regex(/^[a-zA-Z0-9]+$/, $t('system.client.clientCodeRule')),
  },
  {
    component: 'InputNumber',
    fieldName: 'accessTokenValidity',
    label: $t('system.client.accessTokenValidity'),
    componentProps: {
      min: 1,
      precision: 0,
      class: 'w-full',
    },
    rules: z
      .number({
        error: ({ input }) =>
          input === undefined ? $t('common.pleaseEnter', [$t('system.client.accessTokenValidity')]) : undefined,
      })
      .int($t('system.client.positiveIntegerRule'))
      .positive($t('system.client.positiveIntegerRule')),
  },
  {
    component: 'InputNumber',
    fieldName: 'refreshTokenValidity',
    label: $t('system.client.refreshTokenValidity'),
    labelWidth: 110,
    componentProps: {
      min: 1,
      precision: 0,
      class: 'w-full',
    },
    rules: z
      .number({
        error: ({ input }) =>
          input === undefined ? $t('common.pleaseEnter', [$t('system.client.refreshTokenValidity')]) : undefined,
      })
      .int($t('system.client.positiveIntegerRule'))
      .positive($t('system.client.positiveIntegerRule')),
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'LOGIN_LIMIT' },
    },
    fieldName: 'loginLimit',
    label: $t('system.client.loginLimit'),
    rules: 'required',
  },
  {
    component: 'InputNumber',
    fieldName: 'sortNum',
    defaultValue: 0,
    label: $t('system.client.sort'),
    componentProps: {
      precision: 0,
      class: 'w-full',
    },
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 4,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'note',
    label: $t('system.client.note'),
  },
];

const [Form, formApi] = useVbenForm({
  commonConfig: {
    colon: true,
    formItemClass: 'col-span-2 md:col-span-1',
  },
  schema,
  showDefaultActions: false,
  wrapperClass: 'grid-cols-2 gap-x-4',
});

const [Modal, modalApi] = useVbenModal<SystemClientApi.SystemClient>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? {};
      formApi.setValues(formData.value);
    }
  },
});

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const data = await formApi.getValues<SystemClientApi.SystemClient>();
    try {
      await (formData.value?.id ? updateClient({ ...data, id: formData.value.id }) : createClient(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.client.name')])
    : $t('ui.actionTitle.create', [$t('system.client.name')]),
);
</script>
<template>
  <Modal class="min-w-160" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
