<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemOrgApi } from '#/api/system/org';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm, z } from '#/adapter/form';
import { getDict } from '#/api/system/dict';
import { createOrg, getOrgTree, updateOrg } from '#/api/system/org';
import { tenantSelect } from '#/api/system/tenant';
import { $t } from '#/locales';
import { disabledTenant } from '#/utils/tenant';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemOrgApi.SystemOrg>>({});

const disabledParent = ref(false);

const schema: VbenFormSchema[] = [
  {
    component: 'ApiSelect',
    fieldName: 'tenantCode',
    hide: disabledTenant(), // 直接静态计算，初始化时确定
    componentProps: () => ({
      class: 'w-full',
      api: tenantSelect,
      clearable: true,
      placeholder: $t('common.pleaseSelect', [$t('system.tenant.name')]),
      afterFetch: (data: any[]) => {
        return Array.isArray(data)
          ? data.map((item: any) => ({
              label: item.name,
              value: item.code,
            }))
          : [];
      },
      disabled: disabledParent.value,
    }),
    label: $t('system.tenant.name'),
    formItemClass: 'col-span-2 md:col-span-2',
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('system.org.name'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('system.org.code'),
    rules: z
      .string()
      .min(1, $t('common.pleaseEnter', [$t('system.org.code')]))
      .regex(/^[a-zA-Z0-9]+$/, $t('system.org.codeRule')),
  },
  {
    component: 'ApiTreeSelect',
    componentProps: () => ({
      api: getOrgTree,
      class: 'w-full',
      labelField: 'name',
      valueKey: 'id',
      childrenField: 'children',
      filterable: true,
      clearable: true,
      defaultExpandAll: false,
      checkStrictly: true,
      props: { label: 'label', children: 'children', value: 'id' },
      disabled: disabledParent.value,
    }),
    fieldName: 'parentId',
    label: $t('system.org.parent'),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'Input',
    fieldName: 'contactName',
    label: $t('system.org.contactName'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'contactPhone',
    label: $t('system.org.contactPhone'),
    rules: z
      .string()
      .min(1, $t('common.pleaseEnter', [$t('system.org.contactPhone')]))
      .regex(/(?:0|86|\+86)?1[3-9]\d{9}/, $t('system.org.phoneRule')),
  },
  {
    component: 'Input',
    fieldName: 'contactEmail',
    label: $t('system.org.contactEmail'),
    rules: z
      .string()
      .regex(/^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/, $t('system.org.emailRule'))
      .optional()
      .or(z.literal('')),
  },
  {
    component: 'Input',
    fieldName: 'headName',
    label: $t('system.org.headName'),
  },
  {
    component: 'Input',
    fieldName: 'headPhone',
    label: $t('system.org.headPhone'),
    rules: z
      .string()
      .regex(/(?:0|86|\+86)?1[3-9]\d{9}/, $t('system.org.phoneRule'))
      .optional()
      .or(z.literal('')),
  },
  {
    component: 'Input',
    fieldName: 'headEmail',
    label: $t('system.org.headEmail'),
    rules: z
      .string()
      .regex(/^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/, $t('system.org.emailRule'))
      .optional()
      .or(z.literal('')),
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'ORG_TYPE' },
      afterFetch: (data: { name: string; path: string }[]) => {
        return data.map((item: any) => ({
          label: item.label,
          value: Number(item.value),
        }));
      },
    },
    fieldName: 'type',
    label: $t('system.org.type'),
    rules: 'required',
  },
  {
    component: 'InputNumber',
    fieldName: 'sort',
    defaultValue: 0,
    label: $t('system.org.sort'),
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
    fieldName: 'address',
    label: $t('system.org.address'),
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 3,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'remark',
    label: $t('system.org.remark'),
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

const [Modal, modalApi] = useVbenModal<SystemOrgApi.SystemOrg>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? {};
      // parentId 为 -1 时表示根节点，清空
      if (String(formData.value.parentId) === '-1') {
        formData.value.parentId = undefined;
      }
      if (!formData.value?.id) {
        disabledParent.value = !!formData.value.parentId;
      }
      formApi.setValues(formData.value);
    }
  },
});

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const data = await formApi.getValues<SystemOrgApi.SystemOrg>();
    // 未选上级部门时设为 -1（根节点）
    if (!data.parentId) {
      data.parentId = '-1';
    }
    try {
      await (formData.value?.id ? updateOrg({ ...data, id: formData.value.id }) : createOrg(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.org.name')])
    : $t('ui.actionTitle.create', [$t('system.org.name')]),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-180" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
