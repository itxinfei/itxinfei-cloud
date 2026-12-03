<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemPostApi } from '#/api/system/post';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm } from '#/adapter/form';
import { getDict } from '#/api/system/dict';
import { createPost, updatePost } from '#/api/system/post';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemPostApi.SystemPost>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('system.post.name'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('system.post.code'),
    rules: 'required',
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'POST_TYPE' },
      afterFetch: (data: any[]) => {
        return data.map((item: any) => ({
          label: item.label,
          value: Number(item.value),
        }));
      },
    },
    fieldName: 'type',
    label: $t('system.post.type'),
    rules: 'required',
  },
  {
    component: 'InputNumber',
    fieldName: 'sort',
    defaultValue: 0,
    label: $t('system.post.sort'),
    componentProps: {
      precision: 0,
      class: 'w-full',
    },
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 3,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'describe',
    label: $t('system.post.describe'),
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 3,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'condition',
    label: $t('system.post.condition'),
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

const [Modal, modalApi] = useVbenModal<SystemPostApi.SystemPost>({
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
    const data = await formApi.getValues<SystemPostApi.SystemPost>();
    try {
      await (formData.value?.id ? updatePost({ ...data, id: formData.value.id }) : createPost(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.post.name')])
    : $t('ui.actionTitle.create', [$t('system.post.name')]),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-160" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
