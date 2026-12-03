<script lang="ts" setup>
import type { LogErrorApi } from '#/api/log/error';

import { ref } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';

import { ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus';

import { $t } from '#/locales';

const logData = ref<Partial<LogErrorApi.ErrorLog>>({});

const [Drawer, drawerApi] = useVbenDrawer<LogErrorApi.ErrorLog>({
  showCancelButton: false,
  showConfirmButton: false,
  onOpenChange(isOpen) {
    if (isOpen) {
      logData.value = drawerApi.getData() ?? {};
    }
  },
});

/** 获取异常名称的简短形式 */
function getShortExceptionName(exceptionName?: string) {
  if (!exceptionName) return '';
  const parts = exceptionName.split('.');
  return parts[parts.length - 1];
}
</script>
<template>
  <Drawer :title="$t('log.error.detailTitle')" class="w-[60%]">
    <ElDescriptions :column="2" border :label-width="100">
      <ElDescriptionsItem :label="$t('log.error.serverName')" :span="2">
        {{ logData.serverName }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.createTime')">
        <ElTag>{{ logData.createTime }}</ElTag>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.serverIp')">
        {{ logData.serverIp }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.env')">
        {{ logData.env }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.operIp')">
        {{ logData.operIp }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.operName')">
        {{ logData.operName }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.clientCode')">
        {{ logData.clientCode }}
      </ElDescriptionsItem>

      <ElDescriptionsItem :label="$t('log.error.url')" :span="2">
        {{ logData.url }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.method')">
        {{ logData.method }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.exceptionName')">
        <ElTag>
          {{ getShortExceptionName(logData.exceptionName) }}
        </ElTag>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.methodClass')" :span="2">
        {{ logData.methodClass }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.methodName')">
        {{ logData.methodName }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.lineNumber')">
        {{ logData.lineNumber }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.param')" :span="2">
        <pre class="whitespace-pre-wrap text-xs m-0">{{ logData.param }}</pre>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.message')" :span="2">
        <pre class="whitespace-pre-wrap text-xs m-0">{{ logData.message }}</pre>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.error.error')" :span="2">
        <pre class="whitespace-pre-wrap text-xs m-0 text-red-500">{{ logData.error }}</pre>
      </ElDescriptionsItem>
    </ElDescriptions>
  </Drawer>
</template>
