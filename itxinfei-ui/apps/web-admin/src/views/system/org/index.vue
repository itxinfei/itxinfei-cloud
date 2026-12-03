<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemOrgApi } from '#/api/system/org';

import { ref } from 'vue';

import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteOrg, getOrgList, getOrgListByParent } from '#/api/system/org';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const { message } = useMessage();

// 保存当前搜索条件，供 treeConfig.loadMethod 懒加载子节点时附带传递
const currentFormValues = ref<Record<string, any>>({});

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<SystemOrgApi.SystemOrg>) => {
  switch (code) {
    case 'append': {
      onAppend(row);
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

const onEdit = (row: SystemOrgApi.SystemOrg) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onAppend = (row: SystemOrgApi.SystemOrg) => {
  modalApi
    .setData({
      parentId: row.id,
      tenantCode: row.tenantCode,
    })
    .open();
};

const onDelete = async (row: SystemOrgApi.SystemOrg) => {
  await deleteOrg(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.name]));
  onRefresh();
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useColumns(onActionClick),
    keepSource: true,
    pagerConfig: {
      enabled: false,
    },
    proxyConfig: {
      autoLoad: true,
      ajax: {
        query: async ({ page: _page }: any, _formValues: any) => {
          // 每次主查询时同步最新搜索条件，供懒加载子节点复用
          currentFormValues.value = _formValues ?? {};
          return await getOrgList({ ..._formValues });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    treeConfig: {
      parentField: 'parentId',
      rowField: 'id',
      seqMode: 'fixed',
      lazy: true,
      hasChildField: 'hasChildren',
      loadMethod: async ({ row }) => {
        // 懒加载子节点时携带当前搜索条件，保证过滤一致性
        return await getOrgListByParent({
          ...currentFormValues.value,
          parentId_eq: row.id,
        });
      },
      transform: false,
    },
  } as VxeTableGridOptions<SystemOrgApi.SystemOrg>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteOrg(rows.map((row) => row.id).join(','));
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
        <ElButton type="primary" @click="onCreate" v-access:code="'SYSTEM_ORG_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.org.name')]) }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'SYSTEM_ORG_DELETE'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
      <template #type="{ row }">
        <ElTag v-if="row.params?.type">{{ row.params.type }}</ElTag>
        <ElTag v-else-if="row.type !== undefined && row.type !== null">
          {{ row.type }}
        </ElTag>
      </template>
    </Grid>
  </Page>
</template>
