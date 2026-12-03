<script lang="ts" setup>
import type { VbenFormSchema } from '#/adapter/form';
import type { ResourceOssApi } from '#/api/resource/oss';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { useVbenForm, z } from '#/adapter/form';
import { createOss, updateOss } from '#/api/resource/oss';
import { getDict } from '#/api/system/dict';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const formData = ref<Partial<ResourceOssApi.OssConfig>>({});

const schema: VbenFormSchema[] = [
  {
    component: 'Input',
    fieldName: 'name',
    label: $t('resource.oss.ossName'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.oss.ossName')])),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      disabled(row) {
        return row.code === 'SERVER' || row.code === 'DATABASE' || row.code === 'FASTDFS';
      },
      triggerFields: ['code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'code',
    label: $t('resource.oss.code'),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(_values) {
        return false;
      },
      triggerFields: ['name'],
    },
  },
  {
    component: 'ApiRadioGroup',
    componentProps: {
      isButton: true,
      class: 'w-full',
      api: getDict,
      params: { dictTypeCode: 'OSS_CATEGORY' },
    },
    fieldName: 'category',
    label: $t('resource.oss.category'),
    rules: 'selectRequired',
    formItemClass: 'col-span-2 md:col-span-2',
    defaultValue: 'ali',
    dependencies: {
      if(row) {
        return row.code !== 'SERVER' && row.code !== 'DATABASE' && row.code !== 'FASTDFS';
      },
      triggerFields: ['code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'accessKey',
    label: $t('resource.oss.accessKey'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.oss.accessKey')])),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(row) {
        return row.code !== 'SERVER' && row.code !== 'DATABASE' && row.code !== 'FASTDFS';
      },
      triggerFields: ['code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'secretKey',
    label: $t('resource.oss.secretKey'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.oss.secretKey')])),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(row) {
        return row.code !== 'SERVER' && row.code !== 'DATABASE' && row.code !== 'FASTDFS';
      },
      triggerFields: ['code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'internalAddress',
    label: $t('resource.oss.internalAddress'),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(values) {
        if (values.code === 'SERVER' || values.code === 'DATABASE' || values.code === 'FASTDFS') {
          return false;
        }

        const category = values.category;
        // ali 或默认（如minio）显示资源地址，qiniu和aws隐藏
        return !category || category === 'ali' || (category !== 'qiniu' && category !== 'aws');
      },
      required(values) {
        return values.category === 'ali';
      },
      triggerFields: ['category', 'code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'externalAddress',
    label: $t('resource.oss.externalAddress'),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(row) {
        return row.code !== 'DATABASE';
      },
      required(values) {
        const category = values.category;
        return category === 'qiniu' || category === 'aws';
      },
      triggerFields: ['category', 'code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'bucketName',
    label: $t('resource.oss.bucketName'),
    rules: z.string().min(1, $t('common.pleaseEnter', [$t('resource.oss.bucketName')])),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(row) {
        return row.code !== 'DATABASE' && row.code !== 'FASTDFS';
      },
      triggerFields: ['code'],
    },
  },
  {
    component: 'Input',
    fieldName: 'region',
    label: $t('resource.oss.region'),
    formItemClass: 'col-span-2 md:col-span-2',
    dependencies: {
      if(values) {
        const category = values.category;
        // 仅 aws 显示区域
        return category === 'aws';
      },
      required(values) {
        return values.category === 'aws';
      },
      triggerFields: ['category'],
    },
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

const [Modal, modalApi] = useVbenModal<ResourceOssApi.OssConfig>({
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
    const data = await formApi.getValues<ResourceOssApi.OssConfig>();
    try {
      await (formData.value?.id ? updateOss({ ...data, id: formData.value.id }) : createOss(data));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  }
}

const getModalTitle = computed(() =>
  formData.value?.id
    ? $t('ui.actionTitle.edit', [$t('resource.oss.name')])
    : $t('ui.actionTitle.create', [$t('resource.oss.name')]),
);
</script>
<template>
  <Modal class="min-w-150" :title="getModalTitle">
    <Form class="mx-4" />
  </Modal>
</template>
