<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemParamApi } from '#/api/system/param';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { createParam, updateParam } from '#/api/system/param';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemParamApi.SystemParam>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('system.param.paramName'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('system.param.paramName')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('system.param.paramCode'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('system.param.paramCode')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 4,
    },
    fieldName: 'value',
    label: $t('system.param.paramValue'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('system.param.paramValue')])),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 4,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'note',
    label: $t('system.param.note'),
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

const [Modal, modalApi] = useVbenModal<SystemParamApi.SystemParam>({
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
    const data = await formApi.getValues<SystemParamApi.SystemParam>();
    try {
      await (formData.value?.id ? updateParam({ ...data, id: formData.value.id }) : createParam(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.param.name')])
    : $t('ui.actionTitle.create', [$t('system.param.name')]),
);
</script>
<template>
  <Modal class="min-w-120" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
