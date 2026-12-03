<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemTenantApi } from '#/api/system/tenant';

import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';
import { formatDate } from '@vben/utils';

import { ElButton, ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteTenant, getTenantList } from '#/api/system/tenant';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Config from './modules/config.vue';
import Form from './modules/form.vue';
import Setting from './modules/setting.vue';

const { message } = useMessage();

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const [SettingModal, settingModalApi] = useVbenModal({
  connectedComponent: Setting,
  destroyOnClose: true,
});

const [ConfigModal, configModalApi] = useVbenModal({
  connectedComponent: Config,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<SystemTenantApi.SystemTenant>) => {
  switch (code) {
    case 'config': {
      configModalApi.setData({ ...row }).open();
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

const onEdit = (row: SystemTenantApi.SystemTenant) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onDelete = async (row: SystemTenantApi.SystemTenant) => {
  await deleteTenant(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.tenantName]));
  onRefresh();
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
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
          return await getTenantList({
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
  } as VxeTableGridOptions<SystemTenantApi.SystemTenant>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteTenant(rows.map((row) => row.id).join(','));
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

const openSetting = () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    settingModalApi
      .setData({
        ids: rows.map((row) => row.id).join(','),
        rows,
      })
      .open();
  } else {
    message.warning($t('system.tenant.settingWarning'));
  }
};
</script>
<template>
  <Page auto-content-height>
    <Modal @success="onRefresh" />
    <SettingModal @success="onRefresh" />
    <ConfigModal @success="onRefresh" />
    <Grid>
      <template #toolbar-actions>
        <ElButton type="primary" @click="onCreate" v-access:code="'SYSTEM_TENANT_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.tenant.name')]) }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'SYSTEM_TENANT_DELETE'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
        <ElButton type="warning" @click="openSetting" v-access:code="'SYSTEM_TENANT_SETTING'">
          <IconifyIcon icon="ep:setting" class="size-5" />
          {{ $t('system.tenant.setting') }}
        </ElButton>
      </template>
      <template #accountNumber="{ row }">
        <ElTag v-if="row.accountNumber === -1">
          {{ $t('system.tenant.accountNumberUnlimited') }}
        </ElTag>
        <ElTag v-else>{{ row.accountNumber }}</ElTag>
      </template>
      <template #expireTime="{ row }">
        <ElTag v-if="row.expireTime">{{ formatDate(row.expireTime) }}</ElTag>
        <ElTag v-else>{{ $t('system.tenant.expireTimeUnlimited') }}</ElTag>
      </template>
    </Grid>
  </Page>
</template>
