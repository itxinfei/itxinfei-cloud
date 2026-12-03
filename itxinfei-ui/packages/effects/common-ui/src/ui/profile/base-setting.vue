<script setup lang="ts">
import type { Recordable } from '@vben/types';

import type { VbenFormSchema } from '@vben-core/form-ui';

import { computed, reactive, ref } from 'vue';

import { $t } from '@vben/locales';

import { useVbenForm } from '@vben-core/form-ui';
import { VbenButton } from '@vben-core/shadcn-ui';

interface Props {
  formSchema?: VbenFormSchema[];
  wrapperClass?: string;
}

const props = withDefaults(defineProps<Props>(), {
  formSchema: () => [],
  wrapperClass: undefined,
});

const emit = defineEmits<{
  submit: [Recordable<any>];
}>();

const [Form, formApi] = useVbenForm(
  reactive({
    commonConfig: {
      // 所有表单项
      componentProps: {
        class: 'w-full',
      },
    },
    layout: 'horizontal',
    schema: computed(() => props.formSchema),
    showDefaultActions: false,
    ...(props.wrapperClass ? { wrapperClass: props.wrapperClass } : {}),
  }),
);

const loading = ref(false);

async function handleSubmit() {
  const { valid } = await formApi.validate();
  if (!valid) {
    return;
  }
  const values = await formApi.getValues();
  try {
    loading.value = true;
    emit('submit', values);
  } finally {
    loading.value = false;
  }
}

defineExpose({
  getFormApi: () => formApi,
});
</script>
<template>
  <div @keydown.enter.prevent="handleSubmit">
    <Form />
    <VbenButton
      :loading="loading"
      type="submit"
      class="mt-4"
      @click="handleSubmit"
    >
      {{ $t('profile.updateBasicProfile') }}
    </VbenButton>
  </div>
</template>
