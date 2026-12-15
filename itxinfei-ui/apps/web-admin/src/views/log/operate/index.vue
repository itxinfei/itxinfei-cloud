<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { LogOperateApi } from '#/api/log/operate';

import { Page, useVbenDrawer } from '@vben/common-ui';

import { ElTag } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getOperateLogList } from '#/api/log/operate';

import { useColumns, useGridFormSchema } from './data';
import Detail from './modules/detail.vue';

// 详情抽屉
const [DetailDrawer, detailDrawerApi] = useVbenDrawer({
  connectedComponent: Detail,
  destroyOnClose: true,
});

const onView = (row: LogOperateApi.OperateLog) => {
  detailDrawerApi.setData({ ...row }).open();
};

const onActionClick = async ({ code, row }: OnActionClickParams<LogOperateApi.OperateLog>) => {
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
          return await getOperateLogList({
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
    toolbarConfig: {
      custom: true,
      refresh: true,
      search: true,
      zoom: true,
    },
  } as VxeTableGridOptions<LogOperateApi.OperateLog>,
});
</script>
<template>
  <Page auto-content-height>
    <DetailDrawer />
    <Grid :table-title="$t('log.operate.name')">
      <template #businessType="{ row }">
        <ElTag v-if="row.businessType">
          {{ row.params?.businessType || row.businessType }}
        </ElTag>
      </template>
      <template #status="{ row }">
        <ElTag>{{ row.params?.status || '--' }}</ElTag>
      </template>
    </Grid>
  </Page>
</template>
