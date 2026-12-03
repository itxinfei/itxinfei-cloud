<script lang="ts" setup>
import type { LogOperateApi } from '#/api/log/operate';

import { ref } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';

import { ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus';

import { $t } from '#/locales';

const logData = ref<Partial<LogOperateApi.OperateLog>>({});

const [Drawer, drawerApi] = useVbenDrawer<LogOperateApi.OperateLog>({
  showCancelButton: false,
  showConfirmButton: false,
  onOpenChange(isOpen) {
    if (isOpen) {
      logData.value = drawerApi.getData() ?? {};
    }
  },
});
</script>
<template>
  <Drawer :title="$t('log.operate.detailTitle')" class="w-[60%]">
    <ElDescriptions :column="2" border :label-width="100">
      <ElDescriptionsItem :label="$t('log.operate.title')">
        {{ logData.title }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.businessType')">
        <ElTag v-if="logData.businessType">
          {{ logData.businessTypeStr || logData.businessType }}
        </ElTag>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.serverName')">
        {{ logData.serverName }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.serverIp')">
        {{ logData.serverIp }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.env')">
        {{ logData.env }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.operIp')">
        {{ logData.operIp }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.operName')">
        {{ logData.operName }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.clientCode')">
        {{ logData.clientCode }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.url')" :span="2">
        {{ logData.url }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.method')">
        {{ logData.method }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.status')">
        <ElTag>{{ logData.params?.status }}</ElTag>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.methodClass')" :span="2">
        {{ logData.methodClass }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.methodName')">
        {{ logData.methodName }}
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.createTime')">
        <ElTag>{{ logData.createTime }}</ElTag>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.param')" :span="2">
        <pre class="whitespace-pre-wrap text-xs m-0">{{ logData.param }}</pre>
      </ElDescriptionsItem>
      <ElDescriptionsItem :label="$t('log.operate.returnContent')" :span="2">
        <pre class="whitespace-pre-wrap text-xs m-0">{{ logData.returnContent }}</pre>
      </ElDescriptionsItem>
      <ElDescriptionsItem v-if="logData.status === 1 && logData.errorMsg" :label="$t('log.operate.errorMsg')" :span="2">
        <pre class="whitespace-pre-wrap text-xs m-0 text-red-500">{{ logData.errorMsg }}</pre>
      </ElDescriptionsItem>
    </ElDescriptions>
  </Drawer>
</template>
