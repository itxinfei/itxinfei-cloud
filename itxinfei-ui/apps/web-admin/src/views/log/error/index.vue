<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { LogErrorApi } from '#/api/log/error';

import { Page, useVbenDrawer } from '@vben/common-ui';

import { ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getErrorLogList } from '#/api/log/error';

import { useColumns, useGridFormSchema } from './data';
import Detail from './modules/detail.vue';

// 详情抽屉
const [DetailDrawer, detailDrawerApi] = useVbenDrawer({
  connectedComponent: Detail,
  destroyOnClose: true,
});

const onView = (row: LogErrorApi.ErrorLog) => {
  detailDrawerApi.setData({ ...row }).open();
};

const onActionClick = async ({ code, row }: OnActionClickParams<LogErrorApi.ErrorLog>) => {
  switch (code) {
    case 'view': {
      onView(row);
      break;
    }
    default: {
      break;
    }
  }
};

const [Grid, _gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
    fieldMappingTime: [['createTime', ['createTime_dategt', 'createTime_datelt'], 'YYYY-MM-DD HH:mm:ss']],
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
          return await getErrorLogList({
            pageNum: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
          });
        },
      },
    },
    expandConfig: {
      accordion: true,
    },
    rowConfig: {
      keyField: 'id',
    },
  } as VxeTableGridOptions<LogErrorApi.ErrorLog>,
});
</script>
<template>
  <Page auto-content-height>
    <DetailDrawer />
    <Grid :table-title="$t('log.error.name')">
      <template #expand_content="{ row }">
        <div class="px-6 py-3">
          <pre class="whitespace-pre-wrap break-words rounded bg-muted p-4 text-xs text-red-500 m-0">
            {{ row.error }}
          </pre>
        </div>
      </template>
      <template #exceptionName="{ row }">
        <ElTag>
          {{ row.exceptionName ? row.exceptionName.split('.').pop() : '' }}
        </ElTag>
      </template>
    </Grid>
  </Page>
</template>
