<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ResourceOssApi } from '#/api/resource/oss';

import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteOss, getOssList, setDefault } from '#/api/resource/oss';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const { message } = useMessage();

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<ResourceOssApi.OssConfig>) => {
  switch (code) {
    case 'default': {
      onDefault(row);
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

const onDefault = (row: ResourceOssApi.OssConfig) => {
  confirm({
    content: $t('resource.oss.setDefault', [row.name]),
  }).then(async () => {
    await setDefault(row.id);
    message.success($t('resource.oss.defaultSuccess'));
    onRefresh();
  });
};

const onRefresh = () => {
  gridApi.query();
};

const onEdit = (row: ResourceOssApi.OssConfig) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onDelete = async (row: ResourceOssApi.OssConfig) => {
  await deleteOss(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.name]));
  onRefresh();
};

/** 复制编号 */
const copyCode = (code: string) => {
  navigator.clipboard
    .writeText(code)
    .then(() => {
      message.success($t('resource.oss.copySuccess'));
    })
    .catch(() => {
      message.error($t('resource.oss.copyFail'));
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
        query: async ({ page }, formValues) => {
          return await getOssList({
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
  } as VxeTableGridOptions<ResourceOssApi.OssConfig>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteOss(rows.map((row) => row.id).join(','));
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
        <ElButton type="primary" @click="onCreate" v-access:code="'OSS_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('resource.oss.name')]) }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'OSS_DELETE'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
      <template #category="{ row }">
        <ElTag>{{ row.params?.category || row.category }}</ElTag>
      </template>
      <template #code="{ row }">
        <b class="cursor-pointer text-[var(--el-color-primary)]" @click="copyCode(row.code)">
          {{ row.code }}
        </b>
      </template>
    </Grid>
  </Page>
</template>
