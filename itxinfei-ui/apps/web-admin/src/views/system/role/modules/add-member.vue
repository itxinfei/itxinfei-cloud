<script lang="ts" setup>
import { ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { addRoleUser, getRoleUserList } from '#/api/system/role';
import { useMessage } from '#/composables/use-message';

const emit = defineEmits<{
  success: [];
}>();
const { message } = useMessage();
const roleId = ref('');

const [Grid, gridApi] = useVbenVxeGrid({
  separator: false,
  formOptions: {
    showCollapseButton: false,
    schema: [
      {
        component: 'Input',
        fieldName: 'loginId',
        label: $t('system.role.loginId'),
        componentProps: { clearable: true },
      },
      {
        component: 'Input',
        fieldName: 'nickName',
        label: $t('system.role.nickName'),
        componentProps: { clearable: true },
      },
      {
        component: 'Input',
        fieldName: 'userName',
        label: $t('system.role.userName'),
        componentProps: { clearable: true },
      },
    ],
  },
  gridOptions: {
    columns: [
      {
        align: 'center',
        field: 'checkbox',
        type: 'checkbox',
        width: 50,
      },
      {
        align: 'center',
        field: 'loginId',
        title: $t('system.role.loginId'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'nickName',
        title: $t('system.role.nickName'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'orgName',
        title: $t('system.role.orgName'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'userName',
        title: $t('system.role.userName'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'telephone',
        title: $t('system.role.telephone'),
        minWidth: 120,
      },
    ],
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page: _page }: any, _formValues: any) => {
          return await getRoleUserList({
            ..._formValues,
            roleIdNe: roleId.value,
            pageNum: _page.currentPage,
            pageSize: _page.pageSize,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    toolbarConfig: {
      custom: false,
      export: false,
      refresh: false,
      search: false,
      zoom: false,
    },
  },
});

const [Modal, modalApi] = useVbenModal<{ roleId: string }>({
  title: $t('system.role.memberAddTitle'),
  draggable: true,
  onOpenChange(isOpen) {
    if (isOpen) {
      const data = modalApi.getData();
      roleId.value = data?.roleId ?? '';
      gridApi.query();
    }
  },
  onConfirm,
});

async function onConfirm() {
  const rows = gridApi.grid.getCheckboxRecords();
  if (!rows || rows.length === 0) {
    message.warning($t('system.role.selectAddUserWarning'));
    return;
  }
  const userIds = rows.map((r: any) => r.id);
  modalApi.lock();
  try {
    await addRoleUser({ roleId: roleId.value, userIds });
    message.success($t('system.role.addSuccess'));
    modalApi.close();
    emit('success');
  } finally {
    modalApi.unlock();
  }
}
</script>
<template>
  <Modal class="min-w-[700px] w-[50%] h-[60%]">
    <Grid />
  </Modal>
</template>
