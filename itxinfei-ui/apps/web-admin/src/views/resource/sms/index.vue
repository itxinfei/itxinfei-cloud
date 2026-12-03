<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ResourceSmsApi } from '#/api/resource/sms';

import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteSms, getSmsList } from '#/api/resource/sms';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';
import TestForm from './modules/test-form.vue';

const { message } = useMessage();

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const [TestModal, testModalApi] = useVbenModal({
  connectedComponent: TestForm,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<ResourceSmsApi.SmsConfig>) => {
  switch (code) {
    case 'delete': {
      await onDelete(row);
      break;
    }
    case 'edit': {
      onEdit(row);
      break;
    }
    case 'test': {
      onTest(row);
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

const onEdit = (row: ResourceSmsApi.SmsConfig) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onDelete = async (row: ResourceSmsApi.SmsConfig) => {
  await deleteSms(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.name]));
  onRefresh();
};

/** 短信调试 */
const onTest = (row: ResourceSmsApi.SmsConfig) => {
  testModalApi.setData({ ...row }).open();
};

/** 复制编号 */
const copyCode = (code: string) => {
  navigator.clipboard
    .writeText(code)
    .then(() => {
      message.success($t('resource.sms.copySuccess'));
    })
    .catch(() => {
      message.error($t('resource.sms.copyFail'));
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
          return await getSmsList({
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
  } as VxeTableGridOptions<ResourceSmsApi.SmsConfig>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteSms(rows.map((row) => row.id).join(','));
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
    <TestModal />
    <Grid>
      <template #toolbar-actions>
        <ElButton type="primary" @click="onCreate" v-access:code="'SMS_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('resource.sms.name')]) }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'SMS_DEL'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
      <template #toolbar-tools>
        <ElTag size="small" type="warning" class="ml-2">
          {{ $t('resource.sms.keyUpdateNotice') }}
        </ElTag>
      </template>
      <template #category="{ row }">
        <ElTag v-if="row.params?.category">{{ row.params.category }}</ElTag>
      </template>
      <template #code="{ row }">
        <b class="cursor-pointer text-[var(--el-color-primary)]" @click="copyCode(row.code)">
          {{ row.code }}
        </b>
      </template>
    </Grid>
  </Page>
</template>
