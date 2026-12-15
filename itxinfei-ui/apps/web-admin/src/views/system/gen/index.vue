<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemGenApi } from '#/api/system/gen';

import { Page, useVbenDrawer } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getGenTableList } from '#/api/system/gen';

import { useColumns, useGridFormSchema } from './data';
import Config from './modules/config.vue';

const [ConfigDrawer, configDrawerApi] = useVbenDrawer({
  connectedComponent: Config,
  destroyOnClose: true,
});

const onActionClick = ({ code, row }: OnActionClickParams<SystemGenApi.GenTable>) => {
  if (code === 'config') {
    configDrawerApi
      .setData({
        tableComment: row.tableComment,
        tableName: row.tableName,
      })
      .open();
  }
};

const [Grid] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
    showCollapseButton: false,
  },
  gridOptions: {
    columns: useColumns(onActionClick),
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }, formValues) => {
          const rows =
            (await getGenTableList({
              includeInternal: false,
              tableComment: formValues.tableComment,
              tableName: formValues.tableName,
            })) ?? [];
          const start = (page.currentPage - 1) * page.pageSize;
          return {
            list: rows.slice(start, start + page.pageSize),
            total: rows.length,
          };
        },
      },
    },
    rowConfig: {
      keyField: 'tableName',
    },
  } as VxeTableGridOptions<SystemGenApi.GenTable>,
});
</script>
<template>
  <Page auto-content-height>
    <ConfigDrawer />
    <Grid :table-title="$t('system.gen.title')" />
  </Page>
</template>
