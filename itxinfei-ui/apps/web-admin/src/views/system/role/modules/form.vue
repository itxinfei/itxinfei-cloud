<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemRoleApi } from '#/api/system/role';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { useVbenForm } from '#/adapter/form';
import { getDict } from '#/api/system/dict';
import { createRole, getRoleTree, updateRole } from '#/api/system/role';
import { tenantSelect } from '#/api/system/tenant';
import { disabledTenant } from '#/utils/tenant';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemRoleApi.SystemRole>>({});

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
    label: $t('system.role.roleName'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'alias',
    label: $t('system.role.alias'),
    rules: 'required',
  },
  {
    component: 'ApiTreeSelect',
    componentProps: () => ({
      api: getRoleTree,
      class: 'w-full',
      valueKey: 'id',
      childrenField: 'children',
      props: { label: 'name', children: 'children', value: 'id' },
      filterable: true,
      clearable: true,
      checkStrictly: true,
      disabled: disabledParent.value,
    }),
    fieldName: 'parentId',
    label: $t('system.role.parentId'),
    formItemClass: 'col-span-2 md:col-span-2',
  },
  {
    component: 'ApiRadioGroup',
    componentProps: {
      class: 'w-full',
      isButton: true,
      api: getDict,
      params: { dictTypeCode: 'YN01' },
      afterFetch: (data: any[]) => {
        return Array.isArray(data)
          ? data.map((item: any) => ({
              label: item.label ?? item.name,
              value: Number(item.value ?? item.code),
            }))
          : [];
      },
    },
    defaultValue: 0,
    fieldName: 'isSysRole',
    label: $t('system.role.isSysRole'),
    help: $t('system.role.isSysRoleTip'),
  },
  {
    component: 'InputNumber',
    fieldName: 'sort',
    defaultValue: 0,
    label: $t('system.role.sort'),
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
    fieldName: 'remark',
    label: $t('system.role.remark'),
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

const [Modal, modalApi] = useVbenModal<SystemRoleApi.SystemRole>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? {};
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
    const data = await formApi.getValues<SystemRoleApi.SystemRole>();
    if (!data.parentId) {
      data.parentId = '-1';
    }
    try {
      await (formData.value?.id ? updateRole({ ...data, id: formData.value.id }) : createRole(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.role.name')])
    : $t('ui.actionTitle.create', [$t('system.role.name')]),
);
</script>
<template>
  <Modal class="min-w-160" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
