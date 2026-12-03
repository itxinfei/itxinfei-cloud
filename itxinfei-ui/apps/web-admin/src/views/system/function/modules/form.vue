<script lang="ts" setup>
import type { Recordable } from '@vben/types';

import type { VbenFormSchema } from '#/adapter/form';
import type { SystemMenuApi } from '#/api/system/menu';

import { computed, h, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $te } from '@vben/locales';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm, z } from '#/adapter/form';
import { getDict } from '#/api/system/dict';
import { createMenu, isMenuCodeExists, treeMenuTypeByClientId, updateMenu } from '#/api/system/menu';
import { $t } from '#/locales';
import { componentKeys } from '#/router/routes';

const emit = defineEmits<{
  success: [];
}>();
const initialFormData: SystemMenuApi.SystemMenu = {
  clientId: '',
  code: '',
  functionName: '',
  functionType: 1,
  id: '',
};
const formData = ref({ ...initialFormData });
const titleSuffix = ref<string>();
// 表单初始化赋值标志，防止 setValues 时触发 trigger 联动清空
const isInitializing = ref(false);
const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    help: $t('system.menu.functionNameHelp'),
    componentProps: {
      onInput: (value: string) => {
        titleSuffix.value = value && $te(value) ? $t(value) : undefined;
      },
    },
    renderComponentContent: ({ rootValues }) => {
      if (!titleSuffix.value || rootValues?.functionType !== 1) {
        return {};
      }
      return {
        append: () => {
          return titleSuffix.value;
        },
      };
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'functionName',
    label: $t('system.menu.functionName'),
    rules: 'required',
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('system.menu.code'),
    rules: z
      .string()
      .min(2, $t('ui.formRules.minLength', [$t('system.menu.code'), 2]))
      .max(100, $t('ui.formRules.maxLength', [$t('system.menu.code'), 100]))
      .refine(
        async (value: string) => {
          if (value) {
            return !(await isMenuCodeExists(value, formData.value?.id));
          }
          return true;
        },
        {
          error: ({ input }) => $t('ui.formRules.alreadyExists', [$t('system.menu.code'), String(input)]),
        },
      ),
  },
  {
    component: 'Input',
    fieldName: 'alias',
    label: $t('system.menu.alias'),
    rules: 'required',
  },
  {
    component: 'ApiRadioGroup',
    componentProps: {
      isButton: true,
      border: true,
      api: getDict,
      params: { dictTypeCode: 'FUNCTION_TYPE' },
      autoSelect: (options: any[]) => {
        return options.find((option) => option.value === 1);
      },
      afterFetch: (data: Recordable<any>[]) => {
        return data.map((item) => ({
          ...item,
          value: Number(item.value),
        }));
      },
    },
    dependencies: {
      trigger(values, formApi) {
        if (isInitializing.value) {
          return;
        }
        if (values.functionType === 1) {
          formApi.setFieldValue('parentId', undefined);
        }
      },
      triggerFields: ['functionType'],
    },
    fieldName: 'functionType',
    label: $t('system.menu.functionType'),
  },
  {
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      autoSelect: 'first',
      api: getDict,
      params: { dictTypeCode: 'DKFS' },
    },
    dependencies: {
      show: (values) => {
        return values.functionType === 1;
      },
      triggerFields: ['functionType'],
    },
    fieldName: 'target',
    label: $t('system.menu.target'),
    rules: 'required',
  },
  {
    component: 'ApiTreeSelect',
    componentProps: ({ rootValues }) => ({
      checkStrictly: true,
      api: treeMenuTypeByClientId,
      params: {
        clientId: formData.value?.clientId,
        _filterType: rootValues?.functionType,
      },
      class: 'w-full',
      afterFetch: (data: Recordable<any>[]) => {
        function filterTree(nodes: Recordable<any>[]): Recordable<any>[] {
          if (!Array.isArray(nodes)) return [];
          return nodes
            .filter((node) => (rootValues?.functionType === 1 ? node.functionType === 1 : true))
            .map((node) => ({
              ...node,
              functionName: $t(node.functionName),
              children: Array.isArray(node.children) ? filterTree(node.children) : [],
            }));
        }
        return filterTree(data);
      },
      labelField: 'functionName',
      filterable: true,
      filterNodeMethod(value: string, data: Recordable<any>) {
        if (!value) return true;
        const name: string = data.label ?? '';
        return name.includes(value) || $t(name).includes(value);
      },
      defaultExpandAll: false,
      clearable: true,
      valueKey: 'id',
      childrenField: 'children',
      props: { label: 'label', children: 'children', value: 'id' },
    }),
    fieldName: 'parentId',
    label: $t('system.menu.parent'),
    formItemClass: 'col-span-2 md:col-span-2',
    renderComponentContent() {
      return {
        default({ data }: { data: Recordable<any> }) {
          if (!data) return null;
          return h('div', { class: 'flex items-center justify-between w-full gap-2' }, [
            h('span', { class: 'truncate' }, data.label),
            data.functionType === undefined
              ? null
              : h(
                  'span',
                  {
                    class:
                      data.functionType === 1
                        ? 'ml-2 shrink-0 rounded px-1 text-xs text-[var(--el-color-primary)] bg-[var(--el-color-primary-light-9)]'
                        : 'ml-2 shrink-0 rounded px-1 text-xs text-gray-400 bg-gray-100',
                  },
                  `${data.functionType === 1 ? $t('common.functionType1') : $t('common.functionType0')}`,
                ),
          ]);
        },
      };
    },
  },
  {
    component: 'Input',
    fieldName: 'url',
    help: $t('system.menu.urlHelp'),
    label: $t('system.menu.url'),
    dependencies: {
      rules: (values) => {
        return values.functionType === 1 ? null : 'required';
      },
      triggerFields: ['functionType'],
    },
    rules: z.string().refine(
      (value: string) => {
        return value.startsWith('/') || value.startsWith('http') || value === '';
      },
      $t('ui.formRules.startWith', [$t('system.menu.url'), `/  ${$t('common.or')} http`]),
    ),
  },
  {
    component: 'AutoComplete',
    componentProps: {
      clearable: true,
      class: 'w-full',
      fetchSuggestions(queryString: string, cb: (data: { value: string }[]) => void) {
        const results = queryString
          ? componentKeys
              .filter((key) => key.toLowerCase().includes(queryString.toLowerCase()))
              .map((key) => ({ value: key }))
          : componentKeys.map((key) => ({ value: key }));
        cb(results);
      },
      triggerOnFocus: true,
    },
    dependencies: {
      show: (values) => {
        return values.functionType === 1;
      },
      triggerFields: ['functionType'],
    },
    fieldName: 'route',
    label: $t('system.menu.route'),
    rules: z
      .string()
      .refine(
        (value: string) => {
          return value.startsWith('/') || value === '';
        },
        $t('ui.formRules.startWith', [$t('system.menu.route'), '/']),
      )
      .optional(),
  },
  {
    component: 'IconPicker',
    componentProps: {
      prefix: 'carbon',
    },
    dependencies: {
      show: (values) => {
        return values.functionType === 1;
      },
      triggerFields: ['functionType'],
    },
    fieldName: 'icon',
    label: $t('system.menu.icon'),
  },
  {
    component: 'InputNumber',
    fieldName: 'sort',
    defaultValue: 0,
    label: $t('system.menu.sort'),
    rules: 'required',
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 4,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'moudeSummary',
    label: $t('system.menu.moudeSummary'),
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 4,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'operateInstruction',
    label: $t('system.menu.operateInstruction'),
  },
  {
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 4,
    },
    formItemClass: 'col-span-2 md:col-span-2',
    fieldName: 'remark',
    label: $t('system.menu.remark'),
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
const [Modal, modalApi] = useVbenModal<SystemMenuApi.SystemMenu>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? { ...initialFormData };
      isInitializing.value = true;
      (formData.value.parentId === '-1' || formData.value.parentId === -1) && (formData.value.parentId = undefined);
      formApi.setValues(formData.value);
      setTimeout(() => {
        isInitializing.value = false;
      }, 500);
      titleSuffix.value = formData.value.functionName ? $t(formData.value.functionName) : '';
    }
  },
});

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const data = await formApi.getValues<Omit<SystemMenuApi.SystemMenu, 'hasChildren' | 'id'>>();
    try {
      await (formData.value?.id
        ? updateMenu({
            ...data,
            clientId: formData.value.clientId,
            id: formData.value.id,
          })
        : createMenu({
            ...data,
            clientId: formData.value.clientId,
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
    ? $t('ui.actionTitle.edit', [$t('system.menu.name')])
    : $t('ui.actionTitle.create', [$t('system.menu.name')]),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-200" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
