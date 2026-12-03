<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { ResourceSmsApi } from '#/api/resource/sms';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { createSms, updateSms } from '#/api/resource/sms';
import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<ResourceSmsApi.SmsConfig>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('resource.sms.smsName'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.sms.smsName')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('resource.sms.code'),
    rules: z
      .string()
      .min(1, $t('common.pleaseEnter', [$t('resource.sms.code')]))
      .regex(/^[a-zA-Z0-9]+$/, $t('resource.sms.codeRule')),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'ApiRadioGroup',
    componentProps: {
      isButton: true,
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'SMS_CATEGORY' },
    },
    fieldName: 'category',
    label: $t('resource.sms.category'),
    rules: 'selectRequired',
    defaultValue: 'ali',
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'accessKey',
    label: $t('resource.sms.accessKey'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.sms.accessKey')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'secretKey',
    label: $t('resource.sms.secretKey'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.sms.secretKey')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'template',
    label: $t('resource.sms.template'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.sms.template')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'sign',
    label: $t('resource.sms.sign'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.sms.sign')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'regionId',
    label: $t('resource.sms.regionId'),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 3,
      placeholder: $t('common.pleaseEnter', [$t('resource.sms.parameters')]),
    },
    fieldName: 'parameters',
    label: $t('resource.sms.parameters'),
    help: $t('resource.sms.parametersTip'),
    formItemClass: 'col-span-2 md:col-span-2',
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

const [Modal, modalApi] = useVbenModal<ResourceSmsApi.SmsConfig>({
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
    const data = await formApi.getValues<ResourceSmsApi.SmsConfig>();
    try {
      await (formData.value?.id ? updateSms({ ...data, id: formData.value.id }) : createSms(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('resource.sms.name')])
    : $t('ui.actionTitle.create', [$t('resource.sms.name')]),
);
</script>
<template>
  <Modal class="min-w-120" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
