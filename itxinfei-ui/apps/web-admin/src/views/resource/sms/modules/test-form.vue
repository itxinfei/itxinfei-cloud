<script lang="ts" setup>
import type { ResourceSmsApi } from '#/api/resource/sms';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { ElDivider, ElForm, ElFormItem, ElInput } from 'element-plus';

import { testSms } from '#/api/resource/sms';
import { useMessage } from '#/composables/use-message';

const { message } = useMessage();

const smsData = ref<Partial<ResourceSmsApi.SmsConfig>>({});
const sendParams = ref<Record<string, any>>({});
const formRef = ref<InstanceType<typeof ElForm>>();
const loading = ref(false);

/** 获取模板参数列表 */
const templateParams = computed(() => {
  const params = smsData.value.parameters;
  if (!params) return [];
  return String(params).split(',').filter(Boolean);
});

/** 动态表单校验规则 */
const formRules = computed(() => {
  const rules: Record<string, any[]> = {
    phone: [
      {
        required: true,
        message: $t('common.pleaseEnter', [$t('resource.sms.phone')]),
        trigger: 'blur',
      },
      {
        pattern: /(?:0|86|\+86)?1[3-9]\d{9}/,
        message: $t('resource.sms.phoneInvalid'),
        trigger: 'blur',
      },
    ],
  };
  return rules;
});

const [Modal, modalApi] = useVbenModal<ResourceSmsApi.SmsConfig>({
  onConfirm: onSend,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      smsData.value = modalApi.getData() ?? {};
      sendParams.value = {};
    }
  },
});

async function onSend() {
  if (!formRef.value) return;

  await formRef.value.validate((valid: boolean) => {
    if (valid) {
      loading.value = true;
      const data: Record<string, any> = {
        ...sendParams.value,
        codeName: smsData.value.code,
      };
      testSms(data as ResourceSmsApi.SmsTestParams)
        .then(() => {
          message.success($t('resource.sms.sendSuccess'));
          modalApi.close();
        })
        .catch(() => {
          message.error($t('resource.sms.sendFail'));
        })
        .finally(() => {
          loading.value = false;
        });
    }
  });
}

const getModalTitle = computed(() =>
  smsData.value?.code ? `${$t('resource.sms.testTitle')} [${smsData.value.code}]` : $t('resource.sms.testTitle'),
);
</script>
<template>
  <Modal :title="getModalTitle" class="min-w-96" :confirm-text="$t('resource.sms.send')" :loading="loading">
    <ElForm ref="formRef" :model="sendParams" :rules="formRules" label-width="80px" class="mx-4">
      <ElFormItem :label="$t('resource.sms.phone')" prop="phone">
        <ElInput
          v-model="sendParams.phone"
          :placeholder="$t('common.pleaseEnter', [$t('resource.sms.phone')])"
          maxlength="11"
          show-word-limit
          clearable />
      </ElFormItem>

      <template v-if="templateParams.length > 0">
        <ElDivider content-position="left">
          <span class="text-xs text-[var(--el-color-info)]">
            {{ $t('resource.sms.templateParams') }}
          </span>
        </ElDivider>

        <ElFormItem v-for="param in templateParams" :key="param" :label="param" :prop="param">
          <ElInput v-model="sendParams[param]" :placeholder="$t('common.pleaseEnter', [param])" clearable />
        </ElFormItem>
      </template>
    </ElForm>
  </Modal>
</template>
