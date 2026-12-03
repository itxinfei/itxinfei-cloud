<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemUserApi } from '#/api/system/user';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm, z } from '#/adapter/form';
import { getDict } from '#/api/system/dict';
import { getOrgTree } from '#/api/system/org';
import { getPostSelect } from '#/api/system/post';
import { tenantSelect } from '#/api/system/tenant';
import { createUser, updateUser } from '#/api/system/user';
import { $t } from '#/locales';
import { disabledTenant } from '#/utils/tenant';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemUserApi.SystemUser>>({});

const schema: VbenFormSchema[] = [
  // ===== 基础信息 =====
  {
    component: 'Divider',
    fieldName: 'divider1',
    formItemClass: 'col-span-2 md:col-span-2 pb-0',
    hideLabel: true,
    componentProps: {
      contentPosition: 'left',
    },
    renderComponentContent() {
      return {
        default: () => $t('system.user.accountInfo'),
      };
    },
  },
  {
    component: 'ApiSelect',
    fieldName: 'tenantCode',
    hide: disabledTenant(), // 直接静态计算，初始化时确定
    componentProps: {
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
    },
    label: $t('system.tenant.name'),
    formItemClass: 'col-span-2 md:col-span-2',
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'loginId',
    label: $t('system.user.loginId'),
    rules: z
      .string()
      .min(1, $t('common.pleaseEnter', [$t('system.user.loginId')]))
      .regex(/^[a-zA-Z0-9]+$/, $t('system.user.loginIdRule')),
  },
  {
    component: 'Input',
    fieldName: 'nickName',
    label: $t('system.user.nickName'),
    rules: 'required',
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'USER_TYPE' },
      afterFetch: (data: any[]) => {
        return Array.isArray(data)
          ? data.map((item: any) => ({
              label: item.label ?? item.name,
              value: Number(item.value ?? item.code),
            }))
          : [];
      },
    },
    fieldName: 'userType',
    label: $t('system.user.userType'),
    rules: 'required',
  },
  {
    component: 'ApiRadioGroup',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'YN01' },
      afterFetch: (data: any[]) => {
        return Array.isArray(data)
          ? data.map((item: any) => ({
              label: item.label ?? item.name,
              value: Number(item.value ?? item.code) === 1,
            }))
          : [];
      },
      isButton: true,
    },
    defaultValue: true,
    fieldName: 'activationStatus',
    label: $t('system.user.activationStatus'),
    rules: 'required',
  },
  {
    component: 'ApiTreeSelect',
    componentProps: () => ({
      checkStrictly: true,
      api: getOrgTree,
      class: 'w-full',
      labelField: 'name',
      valueKey: 'id',
      childrenField: 'children',
      filterable: true,
      clearable: true,
      defaultExpandAll: false,
      expandOnClickNode: false,
      props: { label: 'label', children: 'children', value: 'id' },
    }),
    fieldName: 'orgId',
    label: $t('system.user.orgName'),
    rules: 'required',
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getPostSelect,
      afterFetch: (data: any[]) => {
        return Array.isArray(data)
          ? data.map((item: any) => ({
              label: item.name,
              value: item.id,
            }))
          : [];
      },
      clearable: true,
      filterable: true,
    },
    fieldName: 'postId',
    label: $t('system.user.postName'),
  },
  // ===== 基本信息 =====
  {
    component: 'Divider',
    fieldName: 'divider2',
    formItemClass: 'col-span-2 md:col-span-2 pb-0',
    hideLabel: true,
    componentProps: {
      contentPosition: 'left',
    },
    renderComponentContent() {
      return {
        default: () => $t('system.user.baseInfo'),
      };
    },
  },
  {
    component: 'Input',
    fieldName: 'userName',
    label: $t('system.user.userName'),
  },
  {
    component: 'DatePicker',
    componentProps: {
      class: 'w-full',
      type: 'date',
      format: 'YYYY-MM-DD',
      valueFormat: 'YYYY-MM-DD',
      placeholder: $t('common.pleaseSelect', [$t('system.user.birthday')]),
    },
    fieldName: 'birthday',
    label: $t('system.user.birthday'),
  },
  {
    component: 'Input',
    componentProps: {
      maxlength: 11,
    },
    fieldName: 'telephone',
    label: $t('system.user.telephone'),
    rules: z
      .string()
      .regex(/(?:0|86|\+86)?1[3-9]\d{9}/, $t('system.user.phoneRule'))
      .optional()
      .or(z.literal('')),
  },
  {
    component: 'ApiRadioGroup',
    componentProps: {
      isButton: true,
      api: getDict,
      params: { dictTypeCode: 'XBIE' },
    },
    fieldName: 'sex',
    label: $t('system.user.sex'),
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'ID_TYPE' },
      afterFetch: (data: any[]) => {
        return Array.isArray(data)
          ? data.map((item: any) => ({
              label: item.label ?? item.name,
              value: Number(item.value ?? item.code),
            }))
          : [];
      },
      clearable: true,
    },
    fieldName: 'idType',
    label: $t('system.user.idType'),
  },
  {
    component: 'Input',
    fieldName: 'idNo',
    label: $t('system.user.idNo'),
  },
  {
    component: 'Input',
    fieldName: 'email',
    label: $t('system.user.email'),
    rules: z
      .string()
      .regex(/^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/, $t('system.user.emailRule'))
      .optional()
      .or(z.literal('')),
  },
  {
    component: 'Input',
    fieldName: 'postCode',
    label: $t('system.user.postCode'),
  },
  {
    component: 'Input',
    fieldName: 'address',
    label: $t('system.user.address'),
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

const [Modal, modalApi] = useVbenModal<SystemUserApi.SystemUser>({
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
    const data = await formApi.getValues<SystemUserApi.SystemUser>();
    try {
      await (formData.value?.id ? updateUser({ ...data, id: formData.value.id }) : createUser(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.user.name')])
    : $t('ui.actionTitle.create', [$t('system.user.name')]),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-180" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
