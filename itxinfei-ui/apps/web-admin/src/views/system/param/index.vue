<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemParamApi } from '#/api/system/param';

import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteParam, getParamList } from '#/api/system/param';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const { message } = useMessage();

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<SystemParamApi.SystemParam>) => {
  switch (code) {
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

const onEdit = (row: SystemParamApi.SystemParam) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onDelete = async (row: SystemParamApi.SystemParam) => {
  await deleteParam(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.name]));
  onRefresh();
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
        query: async ({ page }, formValues) => {
          return await getParamList({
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
  } as VxeTableGridOptions<SystemParamApi.SystemParam>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteParam(rows.map((row) => row.id).join(','));
        }
      },
      content: $t('ui.actionMessage.deleteConfirm', [$t('common.batchDeleteConfirm')]),
      icon: 'warning',
    }).then(() => {
      message.success($t('ui.actionMessage.deleteSuccess'));
      onRefresh();
    });
  } else {
    message.warning($t('common.batchDeleteWarning'));
  }
};
</script>
<template>
  <Page auto-content-height>
    <Modal @success="onRefresh" />
    <Grid>
      <template #toolbar-actions>
        <ElButton type="primary" @click="onCreate" v-access:code="'SYSTEM_PARAMS_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.param.name')]) }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'SYSTEM_PARAMS_DELETE'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
    </Grid>
  </Page>
</template>
