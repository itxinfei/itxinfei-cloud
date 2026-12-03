<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { SystemTenantApi } from '#/api/system/tenant';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { clientMenuTree } from '#/api/system/menu';
import { createTenant, updateTenant } from '#/api/system/tenant';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<SystemTenantApi.SystemTenant>>({});
const isEdit = computed(() => !!formData.value?.id);

const schema = computed<VbenFormSchema[]>(
  () =>
    [
      {
        component: 'Input',
        fieldName: 'tenantName',
        label: $t('system.tenant.tenantName'),
        formItemClass: 'col-span-2 md:col-span-2',
        rules: 'required',
      },
      {
        component: 'Input',
        fieldName: 'contactName',
        label: $t('system.tenant.contactName'),
        rules: 'required',
      },
      {
        component: 'Input',
        fieldName: 'contactPhone',
        label: $t('system.tenant.contactPhone'),
        rules: z
          .string()
          .optional()
          .refine(
            (val) => !val || /((([0-9]{3,4}-)?[0-9]{7,8}$)|(1[0-9]{10}$))/.test(val),
            $t('system.tenant.phoneRule'),
          ),
      },
      {
        component: 'Input',
        fieldName: 'domain',
        formItemClass: 'col-span-2 md:col-span-2',
        label: $t('system.tenant.domain'),
      },
      {
        component: 'ApiCascader',
        hide: isEdit,
        componentProps: {
          api: clientMenuTree,
          class: 'w-full',
          multiple: true,
          showAllLevels: false,
          collapseTags: true,
          collapseTagsTooltip: true,
          maxCollapseTags: 3,
          clearable: true,
          filterable: true,
          // 使用 name 字段作为国际化 key，转换为国际化文本展示
          labelFn: (item: { name?: string }) => (item.name ? $t(item.name) : ''),
          props: {
            label: 'label',
            value: 'code',
            children: 'children',
            multiple: true,
            emitPath: false,
          },
          placeholder: $t('common.pleaseSelect', [$t('system.tenant.functionCode')]),
        },
        formItemClass: 'col-span-2 md:col-span-2',
        fieldName: 'functionCode',
        label: $t('system.tenant.functionCode'),
      },
      {
        component: 'Input',
        componentProps: {
          type: 'textarea',
          rows: 3,
        },
        formItemClass: 'col-span-2 md:col-span-2',
        fieldName: 'address',
        label: $t('system.tenant.address'),
      },
    ] as VbenFormSchema[],
);

const [Form, formApi] = useVbenForm({
  commonConfig: {
    colon: true,
    formItemClass: 'col-span-2 md:col-span-1',
  },
  schema: schema.value,
  showDefaultActions: false,
  wrapperClass: 'grid-cols-2 gap-x-4',
});

const [Modal, modalApi] = useVbenModal<SystemTenantApi.SystemTenant>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      formData.value = modalApi.getData() ?? {};
      formApi.updateSchema(schema.value);
      formApi.setValues(formData.value);
    }
  },
});

/**
 * 收集选中叶子节点及其所有上级父节点的编码
 * ElCascader 多选模式下表单值只包含勾选的叶子节点，
 * 这里遍历级联选择器的选项树：只要某节点的子孙中存在被选中的节点，
 * 无论该父节点是半选还是全选状态，都一并纳入提交数据，支持多层级嵌套
 */
function collectSelectedWithParents(selected: string[]): string[] {
  const apiCascader = formApi.getFieldComponentRef<any>('functionCode');
  const options: Array<Record<string, any>> = apiCascader?.getOptions?.() ?? [];
  const selectedSet = new Set(selected);
  const result = new Set<string>(selected);

  const walk = (node: Record<string, any>): boolean => {
    // 当前节点自身是否被选中
    let hit = node.code !== null && node.code !== undefined && selectedSet.has(node.code);
    // 递归收集子节点，任一子孙被选中则当前节点为相关父节点
    for (const child of node.children ?? []) {
      if (walk(child)) {
        hit = true;
      }
    }
    if (hit && node.code !== null && node.code !== undefined) {
      result.add(node.code);
    }
    return hit;
  };

  options.forEach((node) => walk(node));
  return [...result];
}

async function onSubmit() {
  const { valid } = await formApi.validate();
  if (valid) {
    modalApi.lock();
    const data = await formApi.getValues<SystemTenantApi.SystemTenant>();
    try {
      // 提交时同时包含选中的叶子节点及其所有上级父节点（含半选与全选）
      if (!formData.value?.id && data.functionCode?.length) {
        data.functionCode = collectSelectedWithParents(data.functionCode);
      }
      await (formData.value?.id ? updateTenant({ ...data, id: formData.value.id }) : createTenant(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('system.tenant.name')])
    : $t('ui.actionTitle.create', [$t('system.tenant.name')]),
);
</script>
<template>
  <Modal class="min-w-160" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
