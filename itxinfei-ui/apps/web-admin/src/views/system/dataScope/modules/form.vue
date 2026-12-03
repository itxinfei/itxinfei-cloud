<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemDataScopeApi } from '#/api/system/dataScope';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { createDataScope, updateDataScope } from '#/api/system/dataScope';
import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemDataScopeApi.DataScope>>({});

// 当前菜单名称（用于自动生成权限名称）
const menuName = ref('');

function getSchema(): VbenFormSchema[] {
  return [
    {
      component: 'Input',
      fieldName: 'scopeName',
      label: $t('system.dataScope.scopeName'),
      rules: 'required',
      formItemClass: 'col-span-2 md:col-span-2',
    },
    {
      component: 'Input',
      fieldName: 'scopeCode',
      label: $t('system.dataScope.scopeCode'),
      rules: z.string().min(1, $t('common.pleaseEnter', [$t('system.dataScope.scopeCode')])),
    },
    {
      component: 'Switch',
      defaultValue: false,
      help: '打开以后，不需要给角色赋权即可生效',
      labelWidth: 130,
      fieldName: 'allRole',
      label: $t('system.dataScope.allRole'),
    },
    {
      component: 'ApiRadioGroup',
      componentProps: {
        class: 'w-full',
        isButton: true,
        api: getDict,
        params: { dictTypeCode: 'DATA_SCOPE_TYPE' },
        onChange: onScopeTypeChange,
      },
      formItemClass: 'col-span-2 md:col-span-2',
      fieldName: 'scopeType',
      label: $t('system.dataScope.scopeType'),
      rules: 'required',
    },
    {
      component: 'Input',
      fieldName: 'scopeColumn',
      label: $t('system.dataScope.scopeColumn'),
      componentProps: {
        onChange: onScopeColumnChange,
      },
      dependencies: {
        triggerFields: ['scopeType'],
        show(values) {
          const t = Number(values.scopeType);
          return ![1, 5].includes(t) && t !== undefined && t !== null && !Number.isNaN(t);
        },
      },
      rules: 'required',
    },
    {
      component: 'Input',
      fieldName: 'scopeClass',
      label: $t('system.dataScope.scopeClass'),
      componentProps: {
        placeholder: $t('system.dataScope.scopeClassPlaceholder'),
      },
      formItemClass: 'col-span-2 md:col-span-2',
      rules: 'required',
    },
    {
      component: 'Input',
      componentProps: {
        type: 'textarea',
        rows: 4,
        placeholder: $t('system.dataScope.scopeValueTip'),
      },
      fieldName: 'scopeValue',
      label: $t('system.dataScope.scopeValue'),
      formItemClass: 'col-span-2 md:col-span-2',
      dependencies: {
        triggerFields: ['scopeType'],
        show(values) {
          return Number(values.scopeType) === 5;
        },
      },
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
      label: $t('system.dataScope.remark'),
    },
  ];
}

const [Form, formApi] = useVbenForm({
  commonConfig: {
    colon: true,
    formItemClass: 'col-span-2 md:col-span-1',
  },
  schema: getSchema(),
  showDefaultActions: false,
  wrapperClass: 'grid-cols-2 gap-x-4',
});

// 是否是弹窗打开中（防止初始化时的 onChange 联动）
const isOpening = ref(false);

const [Modal, modalApi] = useVbenModal<SystemDataScopeApi.DataScope & { _menuId?: string; _menuName?: string }>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      isOpening.value = true;
      const data = modalApi.getData();
      formData.value = data ?? {};
      menuName.value = data?._menuName ?? '';
      formApi.setValues({
        allRole: 0,
        ...formData.value,
      });
      setTimeout(() => {
        isOpening.value = false;
      }, 100);
    }
  },
});

// 权限类型变化时，自动联动权限字段和权限值域
function onScopeTypeChange(val: number) {
  if (isOpening.value) return;
  const scopeType = Number(val);
  let column = '-';
  let scopeValue = '';
  let nameSuffix = '';

  switch (scopeType) {
    case 1: {
      column = '-';
      scopeValue = '';
      nameSuffix = '全部可见';

      break;
    }
    case 2: {
      column = 'create_user';
      scopeValue = 'create_user = {userId}';
      nameSuffix = '本人可见';

      break;
    }
    case 3: {
      column = 'create_org';
      scopeValue = 'create_org = {orgId}';
      nameSuffix = '所在机构可见';

      break;
    }
    case 4: {
      column = 'create_org';
      scopeValue = 'create_org in {orgId}';
      nameSuffix = '所在机构可见及子级可见';

      break;
    }
    case 5: {
      column = 'create_user';
      scopeValue = '';
      nameSuffix = '自定义';

      break;
    }
    // No default
  }

  formApi.setFieldValue('scopeColumn', column);
  if (scopeType !== 5) {
    formApi.setFieldValue('scopeValue', scopeValue);
  }
  if (menuName.value && nameSuffix) {
    formApi.setFieldValue('scopeName', `${$t(menuName.value)} [${nameSuffix}]`);
  }
}

// 权限字段变化时，自动更新权限值域（非自定义类型）
async function onScopeColumnChange(val: string) {
  if (isOpening.value) return;
  const values = await formApi.getValues();
  const scopeType = Number(values.scopeType);
  switch (scopeType) {
    case 2: {
      formApi.setFieldValue('scopeValue', `${val} = {userId}`);

      break;
    }
    case 3: {
      formApi.setFieldValue('scopeValue', `${val} = {orgId}`);

      break;
    }
    case 4: {
      formApi.setFieldValue('scopeValue', `${val} in {orgId}`);

      break;
    }
    // No default
  }
}

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const data = await formApi.getValues<SystemDataScopeApi.DataScope>();
    try {
      await (formData.value?.id
        ? updateDataScope({
            ...data,
            id: formData.value.id,
            menuId: (formData.value as any)?._menuId,
          })
        : createDataScope({
            ...data,
            menuId: (formData.value as any)?._menuId,
          }));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.dataScope.name')])
    : $t('ui.actionTitle.create', [$t('system.dataScope.name')]),
);
</script>
<template>
  <Modal class="min-w-220" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
