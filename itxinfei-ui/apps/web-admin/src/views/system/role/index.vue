<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemRoleApi } from '#/api/system/role';

import { confirm, Page, useVbenDrawer, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteRole, getRoleListTree } from '#/api/system/role';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import DataScope from './modules/data-scope.vue';
import Form from './modules/form.vue';
import FunctionPermission from './modules/function-permission.vue';
import Member from './modules/member.vue';

const { message } = useMessage();

const [FormModal, formModalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const [MemberDrawer, memberDrawerApi] = useVbenDrawer({
  connectedComponent: Member,
  destroyOnClose: true,
});

const [FunctionPermissionDrawer, FunctionPermissionDrawerApi] = useVbenDrawer({
  connectedComponent: FunctionPermission,
  destroyOnClose: true,
});

const [DataScopeDrawer, dataScopeDrawerApi] = useVbenDrawer({
  connectedComponent: DataScope,
  destroyOnClose: true,
});

const onRefresh = () => {
  gridApi.query();
};

const onActionClick = async ({ code, row }: OnActionClickParams<SystemRoleApi.SystemRole>) => {
  switch (code) {
    case 'append': {
      onAppend(row);
      break;
    }
    case 'dataScope': {
      onDataScope(row);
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
    case 'functionPermission': {
      onFunctionPermission(row);
      break;
    }
    case 'member': {
      onMember(row);
      break;
    }
    default: {
      break;
    }
  }
};

function onEdit(row: SystemRoleApi.SystemRole) {
  formModalApi.setData({ ...row }).open();
}

function onCreate() {
  formModalApi.setData({}).open();
}

function onAppend(row: SystemRoleApi.SystemRole) {
  formModalApi.setData({ parentId: row.id, tenantCode: row.tenantCode }).open();
}

async function onDelete(row: SystemRoleApi.SystemRole) {
  // 删除入口在下拉菜单中，CellOperation 不会弹出二次确认，这里显式确认
  await confirm({
    content: $t('ui.actionMessage.deleteConfirm', [row.name]),
    icon: 'warning',
  });
  await deleteRole(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.name]));
  onRefresh();
}

function onMember(row: SystemRoleApi.SystemRole) {
  memberDrawerApi.setData({ id: row.id, name: row.name }).open();
}

function onFunctionPermission(row: SystemRoleApi.SystemRole) {
  FunctionPermissionDrawerApi.setData({ id: row.id, name: row.name }).open();
}

function onDataScope(row: SystemRoleApi.SystemRole) {
  dataScopeDrawerApi.setData({ id: row.id, name: row.name }).open();
}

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
          return await getRoleListTree({ ..._formValues });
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
      hasChildField: 'hasChildren',
      childrenField: 'children',
      // 数据是否扁平结构
      transform: false,
    },
  } as VxeTableGridOptions<SystemRoleApi.SystemRole>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteRole(rows.map((row) => row.id).join(','));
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
    <FormModal @success="onRefresh" />
    <MemberDrawer />
    <FunctionPermissionDrawer />
    <DataScopeDrawer />
    <Grid>
      <template #toolbar-actions>
        <ElButton type="primary" v-access:code="'SYSTEM_ROLE_ADD'" @click="onCreate">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.role.name')]) }}
        </ElButton>
        <ElButton type="danger" v-access:code="'SYSTEM_ROLE_DELETE'" @click="batchDelete">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
    </Grid>
  </Page>
</template>
