<script lang="ts" setup>
import type { SystemUserApi } from '#/api/system/user';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';
import { formatDate } from '@vben/utils';

import { ElButton, ElTable, ElTableColumn } from 'element-plus';

import { getOnlineUsers, offlineUser } from '#/api/system/user';
import { useMessage } from '#/composables/use-message';

const { message } = useMessage();

const onlineList = ref<SystemUserApi.OnlineUser[]>([]);
const tableLoading = ref(false);

const [Modal, modalApi] = useVbenModal<string>({
  title: $t('system.user.onlineInfoTitle'),
  draggable: true,
  fullscreenButton: false,
  showCancelButton: false,
  confirmText: $t('common.close'),
  class: 'w-200',
  onOpenChange: async (isOpen) => {
    if (isOpen) {
      const userId = modalApi.getData();
      if (!userId) return;
      tableLoading.value = true;
      try {
        const data = await getOnlineUsers(userId);
        onlineList.value = (data ?? []).map((item) => ({
          ...item,
          flag: false,
        }));
      } finally {
        tableLoading.value = false;
      }
    }
  },
  onConfirm: () => {
    modalApi.close();
  },
});

const offlineLoading = ref(false);

const handleOffline = async (row: SystemUserApi.OnlineUser) => {
  if (row.flag) return;

  offlineLoading.value = true;
  try {
    const result = await offlineUser({ userId: row.userId, token: row.token });
    if (result) {
      row.flag = true;
    }
  } catch {
    message.error($t('ui.actionMessage.operationFailed'));
  } finally {
    offlineLoading.value = false;
  }
};
</script>
<template>
  <Modal :loading="tableLoading">
    <ElTable :data="onlineList" style="width: 100%">
      <ElTableColumn :label="$t('system.user.onlineClient')" align="center" prop="client" />
      <ElTableColumn :label="$t('system.user.onlineIp')" align="center" prop="ip" />
      <ElTableColumn
        :label="$t('system.user.onlineDate')"
        align="center"
        :formatter="(row: SystemUserApi.OnlineUser) => formatDate(row.date, 'YYYY-MM-DD HH:mm')"
        prop="date" />
      <ElTableColumn :label="$t('system.user.operation')" align="center">
        <template #default="{ row }">
          <ElButton
            v-loading="offlineLoading"
            :type="row.flag ? 'info' : 'danger'"
            size="small"
            :disabled="row.flag"
            @click="handleOffline(row as SystemUserApi.OnlineUser)">
            {{ row.flag ? $t('system.user.offlined') : $t('system.user.offlineAction') }}
          </ElButton>
        </template>
      </ElTableColumn>
    </ElTable>
  </Modal>
</template>
