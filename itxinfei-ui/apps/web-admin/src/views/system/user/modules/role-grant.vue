<script lang="ts" setup>
import type { SystemUserApi } from '#/api/system/user';

import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { ElTree } from 'element-plus';

import { getRoleTree } from '#/api/system';
import { addRoles } from '#/api/system/user';
import { useMessage } from '#/composables/use-message';
import { disabledTenant } from '#/utils/tenant';

const emit = defineEmits<{
  success: [];
}>();

const { message } = useMessage();

const treeRef = ref<InstanceType<typeof ElTree>>();
const roleList = ref<Array<any>>([]);
const defaultCheckedKeys = ref<string[]>([]);
const selectedUsers = ref<SystemUserApi.SystemUser[]>([]);
const treeLoading = ref(false);

const roleProps = {
  label: 'name',
  children: 'children',
};

const [Modal, modalApi] = useVbenModal<SystemUserApi.SystemUser[]>({
  title: $t('system.user.roleGrantTitle'),
  draggable: true,
  fullscreenButton: false,
  class: 'w-88',
  onOpenChange: async (isOpen) => {
    if (isOpen) {
      const data = modalApi.getData();
      selectedUsers.value = data ?? [];

      if (selectedUsers.value.length === 0) {
        return;
      }

      // 检查是否同一租户
      const firstTenantCode = selectedUsers.value[0]?.tenantCode;
      const isSameTenant = selectedUsers.value.every((u) => u.tenantCode === firstTenantCode);

      if (!isSameTenant) {
        message.warning($t('system.user.roleGrantSameTenantWarning'));
        modalApi.close();
        return;
      }

      // 如果只选了一个用户，预选其角色
      if (selectedUsers.value.length === 1) {
        const roleIds = selectedUsers.value[0]?.roleIds;
        if (Array.isArray(roleIds)) {
          defaultCheckedKeys.value = roleIds;
        } else if (typeof roleIds === 'string') {
          defaultCheckedKeys.value = roleIds.split(',').filter(Boolean);
        } else {
          defaultCheckedKeys.value = [];
        }
      } else {
        defaultCheckedKeys.value = [];
      }

      // 加载角色列表
      treeLoading.value = true;
      try {
        const params: Record<string, any> = {};
        if (!disabledTenant() && firstTenantCode) {
          params.tenantCode = firstTenantCode;
        }
        roleList.value = (await getRoleTree(params)) ?? [];
      } finally {
        treeLoading.value = false;
      }
    }
  },
  onConfirm: async () => {
    const checkedKeys = treeRef.value?.getCheckedKeys() ?? [];
    const userIds = selectedUsers.value.map((u) => u.id);

    modalApi.lock();
    try {
      await addRoles({
        userIds,
        roleIds: checkedKeys as string[],
      });
      message.success($t('ui.actionMessage.operationSuccess'));
      modalApi.close();
      emit('success');
    } finally {
      modalApi.unlock();
    }
  },
});
</script>
<template>
  <Modal :loading="treeLoading">
    <ElTree
      ref="treeRef"
      :data="roleList"
      show-checkbox
      check-strictly
      default-expand-all
      check-on-click-node
      :expand-on-click-node="false"
      node-key="id"
      :default-checked-keys="defaultCheckedKeys"
      :props="roleProps" />
  </Modal>
</template>
