<script lang="ts" setup>
import type { SystemTenantApi } from '#/api/system/tenant';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { ElButton, ElInput, ElTable, ElTableColumn } from 'element-plus';

import { getTenantConfig, updateTenantConfig } from '#/api/system/tenant';
import { useMessage } from '#/composables/use-message';
import { $t } from '#/locales';

const emit = defineEmits<{
  success: [];
}>();

const { message } = useMessage();

interface ConfigItem {
  key: string;
  val: string;
}

const tenantId = ref<string>('');
const tenantName = ref<string>('');
const configList = ref<ConfigItem[]>([]);

const [Modal, modalApi] = useVbenModal<SystemTenantApi.SystemTenant>({
  onConfirm: onSubmit,
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      const data = modalApi.getData();
      if (data) {
        tenantId.value = data.id;
        tenantName.value = data.tenantName;
        loadConfig(data.id);
      }
    }
  },
});

async function loadConfig(id: string) {
  modalApi.lock();
  try {
    const data = await getTenantConfig(id);
    configList.value = [];
    if (data) {
      for (const [key, val] of Object.entries(data)) {
        configList.value.push({ key, val: String(val) });
      }
    }
  } finally {
    modalApi.unlock();
  }
}

function addRow() {
  configList.value.push({ key: '', val: '' });
}

function removeRow(index: number) {
  configList.value.splice(index, 1);
}

async function onSubmit() {
  const hasEmpty = configList.value.some((item) => !item.key || !item.val);
  if (hasEmpty) {
    message.warning($t('common.pleaseEnter', [$t('system.tenant.keyAndValue')]));
    return;
  }

  const data: SystemTenantApi.TenantConfig = {};
  configList.value.forEach((item) => {
    data[item.key] = item.val;
  });

  modalApi.lock();
  try {
    await updateTenantConfig(tenantId.value, data);
    message.success($t('common.saveSuccess'));
    modalApi.close();
    emit('success');
  } finally {
    modalApi.unlock();
  }
}
</script>
<template>
  <Modal class="min-w-160" :title="`[${tenantName}]${$t('system.tenant.configTitle')}`">
    <div class="mx-4">
      <ElTable :data="configList" border>
        <ElTableColumn :label="$t('system.tenant.configKey')" align="center">
          <template #default="{ row }">
            <ElInput v-model="row.key" :placeholder="$t('common.pleaseEnter', [$t('system.tenant.configKey')])" />
          </template>
        </ElTableColumn>
        <ElTableColumn :label="$t('system.tenant.configVal')" align="center">
          <template #default="{ row }">
            <ElInput v-model="row.val" :placeholder="$t('common.pleaseEnter', [$t('system.tenant.configVal')])" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="" align="center" width="80">
          <template #header>
            <ElButton type="primary" size="small" @click="addRow">
              <span>+</span>
            </ElButton>
          </template>
          <template #default="{ $index }">
            <ElButton type="danger" size="small" @click="removeRow($index)">
              <span>-</span>
            </ElButton>
          </template>
        </ElTableColumn>
      </ElTable>
    </div>
  </Modal>
</template>
