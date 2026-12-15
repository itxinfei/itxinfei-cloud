<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { ${config.className}Api } from '#/api/${config.module.name}/${config.entityVar}';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { breakpointsTailwind, useBreakpoints } from '@vueuse/core';

import { useVbenForm } from '#/adapter/form';
<#if config.dictColumns?size gt 0>
import { getDict } from '#/api/system/dict';
</#if>
import { create${config.className}, update${config.className} } from '#/api/${config.module.name}/${config.entityVar}';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<${config.className}Api.${config.className}>>({});

const schema: VbenFormSchema[] = [
<#list config.formColumns as column>
  {
<#if column.dict>
    component: 'ApiSelect',
    componentProps: {
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: '${column.dictTypeCode}' },<#if column.numberType>
      afterFetch: (data: any[]) => {
        return data.map((item: any) => ({
          label: item.label,
          value: Number(item.value),
        }));
      },</#if>
    },
<#elseif column.booleanType>
    component: 'Switch',
<#elseif column.dateType>
    component: 'DatePicker',
    componentProps: {
      class: 'w-full',
      type: '${column.pickerType}',
    },
<#elseif column.numberType>
    component: 'InputNumber',
    componentProps: {
      class: 'w-full',<#if column.javaType == "Integer" || column.javaType == "Long">
      precision: 0,</#if>
    },
<#elseif column.textType>
    component: 'Input',
    componentProps: {
      type: 'textarea',
      rows: 3,
    },
    formItemClass: 'col-span-2 md:col-span-2',
<#else>
    component: 'Input',
<#if column.length?? && column.length gt 255>
    componentProps: {
      type: 'textarea',
      rows: 3,
    },
    formItemClass: 'col-span-2 md:col-span-2',
</#if>
</#if>
    fieldName: '${column.javaField}',
    label: $t('gen_${config.snakeName}.field.${column.javaField}'),<#if column.required>
    rules: 'required',</#if><#if config.enableSwitch && config.enableField.columnName == column.columnName>
    defaultValue: true,</#if>
  },
</#list>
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

const [Modal, modalApi] = useVbenModal<${config.className}Api.${config.className}>({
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
    const data = await formApi.getValues<${config.className}Api.${config.className}>();
    try {
      await (formData.value?.id
        ? update${config.className}({ ...data, id: formData.value.id })
        : create${config.className}(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('gen_${config.snakeName}.title')])
    : $t('ui.actionTitle.create', [$t('gen_${config.snakeName}.title')]),
);

const breakpoints = useBreakpoints(breakpointsTailwind);
const isHorizontal = computed(() => breakpoints.greaterOrEqual('md').value);
</script>
<template>
  <Modal class="min-w-160" :title="getModalTitle">
    <Form class="mx-4" :layout="isHorizontal ? 'horizontal' : 'vertical'" />
  </Modal>
</template>
