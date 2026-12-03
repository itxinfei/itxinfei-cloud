<script lang="ts" setup>
import type { SystemCityApi } from '#/api/system/city';

import { computed, nextTick, ref, watch } from 'vue';

import { useAccess } from '@vben/access';
import { $t } from '@vben/locales';

import { useVbenForm } from '#/adapter/form';
import { saveCity } from '#/api/system/city';
import { useMessage } from '#/composables/use-message';

import { formatCode, useFormSchema } from '../data';

interface Props {
  currentData: SystemCityApi.CityForm & {
    addChild?: boolean;
    completeCode?: string;
  };
  codeConfig: { append: string; length: number; prepend: string };
}

interface Emits {
  (e: 'success', data?: { isNew: boolean; nodeId: string; pcode: string }): void;
  (e: 'update:currentData', value: Props['currentData']): void;
  (e: 'update:codeConfig', value: Props['codeConfig']): void;
}

const props = defineProps<Props>();
const emit = defineEmits<Emits>();
const { message } = useMessage();
const { hasAccessByCodes } = useAccess();

// 本地表单数据
const localCodeConfig = ref<Props['codeConfig']>({ ...props.codeConfig });

watch(
  () => props.codeConfig,
  (val) => {
    localCodeConfig.value = { ...val };
  },
  { deep: true },
);

const [Form, formApi] = useVbenForm({
  commonConfig: {
    colon: true,
  },
  schema: useFormSchema(localCodeConfig.value),
  layout: 'horizontal',
  actionLayout: 'newLine',
  actionPosition: 'center',
  showDefaultActions: hasAccessByCodes(['SYSTEM_CITY_SAVE']),
  submitOnEnter: true,
  wrapperClass: 'grid-cols-2 gap-x-4',
  handleReset: (values) => {
    const rankd = values.rankd;
    const pname = values.pname;
    const pcode = values.pcode;

    formApi.resetForm();

    formApi.setValues({
      countryCode: 'CHN',
      rankd,
      pname,
      pcode,
    });
  },
  handleSubmit: async (values: Record<string, any>) => {
    const { valid } = await formApi.validate();
    if (!valid) return;

    // 组装完整编码
    const fullCode =
      localCodeConfig.value.prepend +
      formatCode(values.codePart, localCodeConfig.value.length) +
      localCodeConfig.value.append;

    const submitData: SystemCityApi.CityForm = {
      ...values,
      id: props.currentData.addChild ? undefined : props.currentData.id,
      code: fullCode,
      pcode: (props.currentData.addChild ? props.currentData.code : props.currentData.pcode) || '-1',
    };

    formApi.setState({
      submitButtonOptions: { loading: true },
    });

    try {
      await saveCity(submitData);
      message.success($t('common.saveSuccess'));
      // 通知父组件刷新数据，只传递必要的信息
      emit('success');
    } finally {
      formApi.setState({
        submitButtonOptions: { loading: false },
      });
    }
  },
});

// 监听 localCodeConfig 变化，命令式更新表单 schema（避免 computed 导致的递归更新）
watch(localCodeConfig, (val) => {
  nextTick(() => {
    formApi.setState({ schema: useFormSchema(val) });
  });
});

const description = computed(() => {
  if (!props.currentData.id) {
    return '新增顶级行政区划信息';
  }
  if (props.currentData.addChild) {
    return `新增[${props.currentData.fullname}]下级行政区域信息`;
  }
  return '可直接修改当前行政区划信息';
});

// 暴露方法给父组件
defineExpose({
  resetForm: () => formApi.resetForm(),
  setValues: (values: Record<string, any>) => formApi.setValues(values),
});
</script>

<template>
  <div class="flex h-full flex-col overflow-hidden">
    <!-- 标题/描述区域 -->
    <div
      v-if="description || props.currentData.fullname"
      class="relative flex items-end border-b border-border bg-card px-6 py-4">
      <div class="flex-auto">
        <div v-if="props.currentData.fullname" class="mb-2 flex text-lg font-semibold">
          {{ props.currentData.fullname }}
        </div>
        <p v-if="description" class="text-muted-foreground">
          {{ description }}
        </p>
      </div>
    </div>
    <!-- 表单区域 -->
    <div class="flex-1 overflow-auto p-4">
      <Form class="mx-4" />
    </div>
  </div>
</template>
