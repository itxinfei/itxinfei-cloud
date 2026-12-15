<script lang="ts" setup>
import type { FilterNodeMethodFunction, TreeInstance } from 'element-plus';

import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemOrgApi } from '#/api/system/org';
import type { SystemUserApi } from '#/api/system/user';

import { nextTick, onMounted, reactive, ref, watch } from 'vue';

import { useAccess } from '@vben/access';
import { ColPage, confirm, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElBadge, ElButton, ElInput, ElTag, ElTooltip, ElTree } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getOrgTree } from '#/api/system/org';
import { deleteUser, enableUser, exportUser, getUserList, resetPassword } from '#/api/system/user';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';
import ImportModal from './modules/import.vue';
import OnlineModal from './modules/online.vue';
import RoleGrantModal from './modules/role-grant.vue';

const { message } = useMessage();
const { hasAccessByCodes } = useAccess();

// 左侧部门树数据
const orgTreeData = ref<SystemOrgApi.SystemOrg[]>([]);
const orgTreeLoading = ref(false);
// 当前选中部门ID，用于过滤用户列表
const selectedOrgId = ref<string | undefined>(undefined);

const onStatusChange = async (newHide: boolean, row: SystemUserApi.SystemUser) => {
  return await enableUser(row.id, newHide);
};

// 加载部门树
async function loadOrgTree() {
  orgTreeLoading.value = true;
  try {
    orgTreeData.value = (await getOrgTree()) ?? [];
  } finally {
    orgTreeLoading.value = false;
  }
}

loadOrgTree();

// 新增/编辑弹窗
const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

// 角色配置弹窗
const [RoleModal, roleModalApi] = useVbenModal({
  connectedComponent: RoleGrantModal,
  destroyOnClose: true,
});

// 在线信息弹窗
const [OnlineInfo, onlineModalApi] = useVbenModal({
  connectedComponent: OnlineModal,
  destroyOnClose: true,
});

// 导入弹窗
const [ImportUser, importModalApi] = useVbenModal({
  connectedComponent: ImportModal,
  destroyOnClose: true,
});

const onRefresh = () => {
  gridApi.query();
};

const onEdit = (row: SystemUserApi.SystemUser) => {
  modalApi.setData({ ...row }).open();
};

const onCreate = () => {
  modalApi.setData({}).open();
};

const onDelete = async (row: SystemUserApi.SystemUser) => {
  await deleteUser(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [row.loginId]));
  onRefresh();
};

const onResetPassword = async (row: SystemUserApi.SystemUser) => {
  await confirm({
    content: $t('system.user.resetPasswordConfirm', [row.loginId]),
    icon: 'warning',
  });
  gridApi.setLoading(true);
  try {
    await resetPassword([row.id]);
    message.success($t('system.user.resetPasswordSuccess'));
  } finally {
    gridApi.setLoading(false);
  }
};

// 查看在线信息
const onShowOnline = (row: SystemUserApi.SystemUser) => {
  onlineModalApi.setData(row.id).open();
};

const onActionClick = async ({ code, row }: OnActionClickParams<SystemUserApi.SystemUser>) => {
  switch (code) {
    case 'delete': {
      await onDelete(row);
      break;
    }
    case 'edit': {
      onEdit(row);
      break;
    }
    case 'resetPassword': {
      await onResetPassword(row);
      break;
    }
    default: {
      break;
    }
  }
};

// 部门树节点点击：切换过滤条件并重新查询
const onOrgNodeClick = (node: SystemOrgApi.SystemOrg) => {
  selectedOrgId.value = node.id;
  gridApi.query();
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useColumns(onActionClick, hasAccessByCodes(['SYSTEM_USER_ENABLE']) ? onStatusChange : undefined),
    checkboxConfig: {
      range: true,
    },
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }, formValues) => {
          return await getUserList({
            pageNum: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
            ...(selectedOrgId.value ? { orgId_eq: selectedOrgId.value } : {}),
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    toolbarConfig: {
      // import/export 内置按钮无法拦截（直接调用 vxe 内置弹框），
      // 通过 toolbar-tools slot 放置自定义图标按钮来复用 handleImport/handleExport 逻辑
      import: false,
      export: false,
      custom: true,
      refresh: true,
      search: true,
      zoom: true,
    },
  } as VxeTableGridOptions<SystemUserApi.SystemUser>,
});

// 重置搜索表单时，同步重置部门树选中状态
onMounted(() => {
  nextTick(() => {
    const originalResetForm = gridApi.formApi.resetForm.bind(gridApi.formApi);
    gridApi.formApi.resetForm = async (...args: any[]) => {
      selectedOrgId.value = undefined;
      treeRef.value?.setCurrentKey(null);
      return originalResetForm(...args);
    };
  });
});

// 批量删除
const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteUser(rows.map((row) => row.id).join(','));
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

// 批量重置密码
const batchResetPassword = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows.length === 0) {
    message.warning($t('common.batchSetWarning'));
    return;
  }
  await confirm({
    content: $t('system.user.resetPasswordBatchConfirm'),
    icon: 'warning',
  });
  try {
    gridApi.setLoading(true);
    await resetPassword(rows.map((row) => row.id));
    message.success($t('system.user.resetPasswordSuccess'));
  } finally {
    gridApi.grid.clearCheckboxRow();
    gridApi.setLoading(false);
  }
};

// 角色配置
const handleRoleGrant = () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows.length === 0) {
    message.warning($t('common.batchSetWarning'));
    return;
  }
  roleModalApi.setData(rows).open();
};

// 导出用户
const handleExport = async () => {
  if (gridApi.grid.getData().length === 0) {
    message.warning($t('common.noDataExport'));
    return;
  }

  await confirm({
    async beforeClose({ isConfirm }) {
      if (isConfirm) {
        // 这里可以执行一些异步操作。如果最终返回了false，将阻止关闭弹窗
        const formValues = (await gridApi.formApi?.getValues()) ?? {};
        exportUser({
          ...formValues,
          ...(selectedOrgId.value ? { orgId_eq: selectedOrgId.value } : {}),
        });
      }
      return true;
    },
    content: $t('system.user.exportConfirm'),
    icon: 'warning',
  });
};

// 导入用户
const handleImport = () => {
  importModalApi.open();
};

const filterNode: FilterNodeMethodFunction = (value: string, data: any) => {
  if (!value) {
    return true;
  }
  return data.name.includes(value);
};

const filterText = ref('');
const treeRef = ref<TreeInstance>();

watch(filterText, (val: string) => {
  treeRef.value?.filter(val);
});

const props = reactive({
  leftCollapsedWidth: 5,
  leftCollapsible: true,
  leftMaxWidth: 30,
  leftMinWidth: 15,
  leftWidth: 15,
  resizable: true,
  rightWidth: 70,
  splitHandle: true,
  splitLine: true,
});
</script>
<template>
  <ColPage auto-content-height v-bind="props">
    <!-- 左侧部门树 -->
    <template #left>
      <div
        v-loading="orgTreeLoading"
        class="h-full overflow-auto mr-2 rounded-(--radius) border border-border bg-card p-2">
        <ElInput v-model="filterText" class="w-60 mb-2" :placeholder="$t('common.searchPlaceholder')" />
        <ElTree
          ref="treeRef"
          :data="orgTreeData"
          :props="{ label: 'name', children: 'children' }"
          node-key="id"
          highlight-current
          :expand-on-click-node="false"
          :filter-node-method="filterNode"
          @node-click="onOrgNodeClick" />
      </div>
    </template>

    <!-- 右侧用户表格 -->
    <Modal @success="onRefresh" />
    <RoleModal @success="onRefresh" />
    <OnlineInfo />
    <ImportUser @success="onRefresh" />
    <Grid>
      <template #toolbar-actions>
        <ElButton type="primary" v-access:code="'SYSTEM_USER_ADD'" @click="onCreate">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.user.name')]) }}
        </ElButton>
        <ElButton type="danger" v-access:code="'SYSTEM_USER_DELETE'" @click="batchDelete">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
        <ElButton type="success" v-access:code="'SYSTEM_USER_UPDATEROLE'" @click="handleRoleGrant">
          <IconifyIcon icon="carbon:user-role" class="size-5" />
          {{ $t('system.user.roleGrant') }}
        </ElButton>
        <ElButton type="warning" v-access:code="'SYSTEM_USER_RESETPASSWORD'" @click="batchResetPassword">
          <IconifyIcon icon="ep:refresh" class="size-5" />
          {{ $t('system.user.resetPassword') }}
        </ElButton>
      </template>

      <template #toolbar-tools>
        <ElTooltip v-access:code="'SYSTEM_USER_IMPORTUSER'" :content="$t('system.user.importUser')" placement="top">
          <ElButton circle class="ml-2" @click="handleImport">
            <IconifyIcon icon="ep:upload" class="size-4" />
          </ElButton>
        </ElTooltip>
        <ElTooltip v-access:code="'SYSTEM_USER_EXPORTUSER'" :content="$t('system.user.exportUser')" placement="top">
          <ElButton circle class="ml-2" @click="handleExport">
            <IconifyIcon icon="ep:download" class="size-4" />
          </ElButton>
        </ElTooltip>
      </template>

      <template #userType="{ row }">
        <ElTag v-if="row.params?.userType">{{ row.params.userType }}</ElTag>
        <ElTag v-else-if="row.userType !== undefined && row.userType !== null">
          {{ row.userType }}
        </ElTag>
      </template>

      <template #onLine="{ row }">
        <template v-if="(row.onLine || 0) > 0">
          <ElBadge :value="row.onLine" :max="10" type="success" class="mt-2">
            <span class="cursor-pointer text-green-500" @click="onShowOnline(row)">
              {{ $t('system.user.online') }}
            </span>
          </ElBadge>
        </template>
        <span v-else class="text-gray-400">
          {{ $t('system.user.offline') }}
        </span>
      </template>
    </Grid>
  </ColPage>
</template>
