<script lang="ts" setup>
import type { SystemTenantApi } from '#/api/system/tenant';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm } from '#/adapter/form';
import { settingTenant } from '#/api/system/tenant';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const [Form, formApi] = useVbenForm({
  commonConfig: {
    colon: true,
    formItemClass: 'col-span-1',
    labelWidth: 80,
  },
  schema: [
    {
      component: 'InputNumber',
      fieldName: 'accountNumber',
      defaultValue: -1,
      label: $t('system.tenant.accountNumber'),
      componentProps: {
        precision: 0,
        class: 'w-full!',
        min: -1,
        placeholder: $t('common.pleaseEnter', [$t('system.tenant.accountNumber')]),
      },
      rules: 'required',
    },
    {
      component: 'DatePicker',
      fieldName: 'expireTime',
      label: $t('system.tenant.expireTime'),
      componentProps: {
        class: 'w-full!',
        type: 'date',
        valueFormat: 'YYYY-MM-DD 12:00:00',
        format: 'YYYY-MM-DD',
        disabledDate: (date: Date) => date < new Date(new Date().setHours(0, 0, 0, 0)),
        placeholder: $t('common.pleaseSelect', [$t('system.tenant.expireTime')]),
      },
    },
  ],
  showDefaultActions: false,
  wrapperClass: 'grid-cols-1',
});

const selectedIds = ref<string>('');

const [Modal, modalApi] = useVbenModal<{
  ids: string;
  rows: SystemTenantApi.SystemTenant[];
}>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      const data = modalApi.getData();
      selectedIds.value = data?.ids ?? '';
      // 单选时回填已有值
      if (data?.rows && data.rows.length === 1) {
        formApi.setValues({
          accountNumber: data.rows[0]?.accountNumber ?? -1,
          expireTime: data.rows[0]?.expireTime ?? '',
        });
      } else {
        formApi.setValues({ accountNumber: -1, expireTime: '' });
      }
    }
  },
});

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const values = await formApi.getValues();
    try {
      await settingTenant({
        ids: selectedIds.value,
        accountNumber: values.accountNumber ?? -1,
        expireTime: values.expireTime,
      });
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}
</script>
<template>
  <Modal class="w-100" :title="$t('system.tenant.settingTitle')">
    <Form class="mx-4" />
  </Modal>
</template>
