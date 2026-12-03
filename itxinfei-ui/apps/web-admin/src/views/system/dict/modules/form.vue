<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemDictApi } from '#/api/system/dict';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm } from '#/adapter/form';
import { getDict, saveDict } from '#/api/system/dict';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemDictApi.DictItem>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'dictTypeCode',
    label: $t('system.dict.dictTypeCode'),
    componentProps: {
      disabled: true,
    },
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('system.dict.dictName'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('system.dict.dictCode'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'parentName',
    label: $t('system.dict.parentName'),
    hide: true,
    formItemClass: 'col-span-2 md:col-span-2',
    componentProps: {
      disabled: true,
    },
  },
  {
    component: 'ApiRadioGroup',
    fieldName: 'locale',
    defaultValue: 'zh',
    label: $t('system.dict.locale'),
    rules: 'required',
    componentProps: {
      isButton: true,
      api: getDict,
      params: { dictTypeCode: 'YYZL' },
    },
  },
  {
    component: 'InputNumber',
    fieldName: 'sortNum',
    defaultValue: 0,
    label: $t('system.dict.sortNum'),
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
    fieldName: 'note',
    label: $t('system.dict.note'),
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

const [Modal, modalApi] = useVbenModal<SystemDictApi.DictItem>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? {};

      // Show parent name field when adding a child item
      formApi.updateSchema([
        {
          fieldName: 'parentName',
          hide: !formData.value.parentName,
        },
      ]);

      formApi.setValues({ ...formData.value });
    }
  },
});

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const data = await formApi.getValues<SystemDictApi.DictItem>();

    // Set parent ID for child items
    if (formData.value.parentId && !data.parentId) {
      data.parentId = formData.value.parentId;
    }

    // Set id for edit mode
    if (formData.value?.id) {
      data.id = formData.value.id;
    }

    try {
      await saveDict(data);
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.dict.name')])
    : $t('ui.actionTitle.create', [$t('system.dict.name')]),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-240" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
