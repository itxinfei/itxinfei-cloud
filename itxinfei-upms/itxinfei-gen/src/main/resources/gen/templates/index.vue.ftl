<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ${config.className}Api } from '#/api/${config.module.name}/${config.entityVar}';

import { useAccess } from '@vben/access';
import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton<#if config.dictColumns?size gt 0>, ElTag</#if> } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { delete${config.className}, <#if config.enableSwitch>enable${config.className}, </#if>get${config.className}List } from '#/api/${config.module.name}/${config.entityVar}';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const { message } = useMessage();
const { hasAccessByCodes } = useAccess();

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});
<#if config.enableSwitch>

const onStatusChange = async (newStatus: boolean, row: ${config.className}Api.${config.className}) => {
  return await enable${config.className}(row.id, newStatus);
};
</#if>

const onActionClick = async ({ code, row }: OnActionClickParams<${config.className}Api.${config.className}>) => {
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

const onEdit = (row: ${config.className}Api.${config.className}) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onDelete = async (row: ${config.className}Api.${config.className}) => {
  await delete${config.className}(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.${config.pkField}]));
  onRefresh();
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useColumns(
      onActionClick,<#if config.enableSwitch>
      hasAccessByCodes(['${config.menuCode}_ENABLE']) ? onStatusChange : undefined,</#if>
    ),
    checkboxConfig: {
      range: true,
    },
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }, formValues) => {
          return await get${config.className}List({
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
  } as VxeTableGridOptions<${config.className}Api.${config.className}>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return delete${config.className}(rows.map((row) => row.id).join(','));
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
        <ElButton type="primary" @click="onCreate" v-access:code="'${config.menuCode}_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('gen_${config.snakeName}.title')]) }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'${config.menuCode}_DELETE'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
<#list config.listColumns as column>
<#if column.dict>
      <template #${column.javaField}="{ row }">
        <ElTag>{{ row.params?.${column.javaField} ?? row.${column.javaField} ?? '-' }}</ElTag>
      </template>
</#if>
</#list>
    </Grid>
  </Page>
</template>
