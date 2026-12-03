<script lang="ts" setup>
import type { OnActionClickParams } from '#/adapter/vxe-table';
import type { SystemDataScopeApi } from '#/api/system/dataScope';

import { ref } from 'vue';

import { confirm, useVbenDrawer, useVbenModal } from '@vben/common-ui';
import { Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { copyDataScope, deleteDataScope, getDataScopeList } from '#/api/system/dataScope';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from '../data';
import Form from './form.vue';

const { message } = useMessage();

// 当前菜单信息
const currentMenuId = ref('');
const currentMenuName = ref('');

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<SystemDataScopeApi.DataScope>) => {
  switch (code) {
    case 'copy': {
      await onCopy(row);
      break;
    }
    case 'delete': {
      await onDelete(row);
      break;
    }
    case 'edit': {
      onEdit(row);
      break;
    }
    default: {
      break;
    }
  }
};

const onRefresh = () => {
  gridApi.query();
};

const onCreate = () => {
  modalApi
    .setData({
      _menuId: currentMenuId.value,
      _menuName: currentMenuName.value,
    })
    .open();
};

const onEdit = (row: SystemDataScopeApi.DataScope) => {
  modalApi
    .setData({
      ...row,
      _menuId: currentMenuId.value,
      _menuName: currentMenuName.value,
    })
    .open();
};

const onDelete = async (row: SystemDataScopeApi.DataScope) => {
  await deleteDataScope(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.scopeName]));
  onRefresh();
};

const onCopy = async (row: SystemDataScopeApi.DataScope) => {
  confirm({
    beforeClose({ isConfirm }) {
      if (isConfirm) {
        return copyDataScope(row.id);
      }
    },
    content: $t('system.dataScope.copyConfirm'),
    icon: 'warning',
  }).then(() => {
    message.success($t('system.dataScope.copySuccess'));
    onRefresh();
  });
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
    showCollapseButton: false,
  },
  gridOptions: {
    columns: useColumns(onActionClick),
    checkboxConfig: {
      range: true,
    },
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }: any, formValues: any) => {
          if (!currentMenuId.value) return { list: [], total: 0 };
          return await getDataScopeList(currentMenuId.value, {
            pageNum: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
  },
});

// 抽屉
const [Drawer, drawerApi] = useVbenDrawer<{ id: string; name: string }>({
  onOpenChange: (isOpen) => {
    if (isOpen) {
      const data = drawerApi.getData();
      currentMenuId.value = data?.id ?? '';
      currentMenuName.value = data?.name ?? '';
      gridApi.reload();
    }
  },
});
</script>
<template>
  <Drawer
    :title="`[${$t(currentMenuName)}] ${$t('system.dataScope.drawerTitle')}`"
    :footer="false"
    class="min-w-[900px] w-[65%]">
    <Modal @success="onRefresh" />
    <Grid>
      <template #toolbar-actions>
        <ElButton type="primary" @click="onCreate" v-access:code="'SYSTEM_DATASCOPE_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.dataScope.name')]) }}
        </ElButton>
      </template>
      <template #scopeType="{ row }">
        <ElTag>{{ row.params?.scopeType ?? row.scopeType }}</ElTag>
      </template>
    </Grid>
  </Drawer>
</template>
