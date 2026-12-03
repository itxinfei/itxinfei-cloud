<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemDictApi } from '#/api/system/dict';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm, z } from '#/adapter/form';
import { addDictType, getDictType, getDictTypeTree, updateDictType } from '#/api/system/dict';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemDictApi.DictType>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'dictTypeName',
    label: $t('system.dict.dictTypeName'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'dictTypeCode',
    label: $t('system.dict.dictTypeCode'),
    labelWidth: 120,
    rules: 'required',
    description: '',
  },
  {
    component: 'ApiTreeSelect',
    componentProps: () => ({
      api: getDictTypeTree,
      class: 'w-full',
      valueKey: 'id',
      childrenField: 'children',
      filterable: true,
      clearable: true,
      defaultExpandAll: false,
      checkStrictly: true,
      props: {
        label: 'dictTypeName',
        children: 'children',
        value: 'id',
      },
    }),
    fieldName: 'parentId',
    label: $t('system.dict.parentDictType'),
    rules: z.any().refine((value) => {
      if (!formData.value?.id || !value) return true;
      return value !== formData.value.id;
    }, $t('system.dict.parentCannotBeSelf')),
  },
  {
    component: 'InputNumber',
    fieldName: 'sortNum',
    defaultValue: 0,
    label: $t('system.dict.sortNum'),
    componentProps: {
      precision: 0,
      class: 'w-full!',
    },
  },
  {
    component: 'Switch',
    fieldName: 'delEnabled',
    defaultValue: true,
    label: $t('system.dict.delEnabled'),
    rules: 'required',
  },
  {
    component: 'Switch',
    fieldName: 'isTree',
    defaultValue: false,
    label: $t('system.dict.isTree'),
    rules: 'required',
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

const [Modal, modalApi] = useVbenModal<SystemDictApi.DictType>({
  onConfirm: onSubmit,
  draggable: true,
  async onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? {};

      if (formData.value?.id) {
        try {
          modalApi.setState({ loading: true });
          formData.value = await getDictType(formData.value.id);
        } finally {
          modalApi.setState({ loading: false });
        }
      }

      // parentId 为 -1 时表示根节点，清空
      if (String(formData.value.parentId) === '-1') {
        formData.value.parentId = undefined;
      }
      // 编辑时设置编码提示
      if (formData.value?.id) {
        formApi.updateSchema([
          {
            fieldName: 'dictTypeCode',
            description: $t('system.dict.dictTypeCodeTip'),
          },
        ]);
      } else {
        formApi.updateSchema([
          {
            fieldName: 'dictTypeCode',
            description: '',
          },
        ]);
      }
      formApi.setValues(formData.value);
    }
  },
});

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    const data = await formApi.getValues<SystemDictApi.DictType>();

    // 未选上级时设为 -1（根节点）
    if (!data.parentId) {
      data.parentId = '-1';
    }

    modalApi.lock();
    try {
      await (formData.value?.id ? updateDictType({ ...data, id: formData.value.id }) : addDictType(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id ? $t('system.dict.editDictType') : $t('system.dict.addDictType'),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-260" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
