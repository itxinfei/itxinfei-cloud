<script lang="ts" setup>
import type { FilterNodeMethodFunction, TreeInstance } from 'element-plus';

import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemMenuApi } from '#/api/system/menu';
import type { SelectVO } from '#/api/type';

import { onMounted, ref, watch } from 'vue';

import { useAccess } from '@vben/access';
import { confirm, Page, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus, Settings } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElInput, ElOption, ElSelect, ElTree } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { selectList } from '#/api/system/client';
import { deleteMenu, generate, getMenuList, hide, menuTree, saveHierarchy } from '#/api/system/menu';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const { hasAccessByCodes } = useAccess();

onMounted(async () => {
  await clientSelect();
});

const { message } = useMessage();

const clientId = ref<string | undefined>();
const clients = ref<SelectVO[]>([]);
const clientSelect = async () => {
  clients.value = await selectList();
  clientId.value = clients.value[0]?.id;
  // clientId 赋值完成后再触发查询，避免 autoLoad 时 clientId 还是 undefined
  await gridApi.query();
};

const [Modal, modalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const onHideChange = async (newHide: boolean, row: SystemMenuApi.SystemMenu) => {
  return await hide(row.id, newHide);
};

const onActionClick = async ({ code, row }: OnActionClickParams<SystemMenuApi.SystemMenu>) => {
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
const onEdit = (row: SystemMenuApi.SystemMenu) => {
  modalApi.setData({ ...row, clientId: clientId.value }).open();
};
const onCreate = () => {
  modalApi.setData({ clientId: clientId.value }).open();
};
const onAppend = (row: SystemMenuApi.SystemMenu) => {
  modalApi
    .setData({
      parentId: row.id,
      clientId: clientId.value,
      functionType: row.functionType === 0 ? 2 : undefined,
    })
    .open();
};

const onDelete = async (row: SystemMenuApi.SystemMenu) => {
  await deleteMenu(row.id);
  message.success($t('ui.actionMessage.deleteSuccess', [$t(row.functionName)]));
  onRefresh();
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useColumns(onActionClick, hasAccessByCodes(['SYSTEM_FUNCTION_HIDE']) ? onHideChange : undefined),
    checkboxConfig: {},
    keepSource: true,
    pagerConfig: {
      enabled: false,
    },
    proxyConfig: {
      // 关闭自动加载：需要先获取客户端列表并赋值 clientId 后手动触发，
      // 否则 autoLoad 时 clientId 为 undefined，导致 warning 弹出且查询不执行
      autoLoad: false,
      ajax: {
        query: async ({ page: _page }: any, _formValues: any) => {
          if (!clientId.value) {
            message.warning($t('system.menu.selectClient'));
            return;
          }
          return await getMenuList(clientId.value, _formValues);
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
        if (clientId.value) {
          return await getMenuList(clientId.value, {
            parentId_eq: row.id,
          });
        }
      },
      transform: false,
    },
  } as VxeTableGridOptions<SystemMenuApi.SystemMenu>,
});

const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteMenu(rows.map((row) => row.id).join(','));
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

const sync = async () => {
  confirm({
    beforeClose({ isConfirm }) {
      if (isConfirm) {
        return generate();
      }
    },
    content: $t('system.menu.syncConfirm'),
    icon: 'warning',
  }).then(() => {
    message.success($t('system.menu.syncSuccess'));
    onRefresh();
  });
};

const treeRef = ref<TreeInstance>();
const defaultProps = {
  children: 'children',
  label: 'name',
};
const treeLoading = ref(false);
const treeData = ref<any[]>([]);
const filterText = ref<string>();

watch(filterText, (searchValue) => {
  treeRef.value?.filter(searchValue);
});

const filterNode: FilterNodeMethodFunction = (value: string, data: any) => {
  if (!value) {
    return true;
  }
  return data.name.includes(value);
};

const nameConver = (data: any[], disabledIds: string[], disabled = false): any[] => {
  return data.map((node) => {
    // 创建新对象，避免修改原始数据
    const newNode = {
      ...node,
      name: $t(node.name),
      disabled: disabled || disabledIds.includes(node.id),
    };

    // 递归处理子节点
    if (node.children && node.children.length > 0) {
      newNode.children = nameConver(node.children, disabledIds, disabledIds.includes(node.id));
    }

    return newNode;
  });
};

const treeCheck = (data: any, isCheck: boolean) => {
  if (isCheck) {
    treeRef.value?.setCheckedKeys([data.id]);
  }
};

const [ModalSetting, modalSettingApi] = useVbenModal({
  destroyOnClose: true,
  title: $t('system.menu.setting'),
  fullscreenButton: false,
  draggable: true,
  class: 'w-80',
  onOpenChange: async (isOpen) => {
    if (isOpen) {
      treeLoading.value = true;
      try {
        const disabledIds = modalSettingApi.getData();

        const data = await menuTree(clientId.value!);
        treeData.value = [
          {
            id: '-1',
            children: nameConver(data, disabledIds as string[]),
            name: $t('common.rootNode'),
          },
        ] as any[];
      } finally {
        treeLoading.value = false;
      }
    }
  },
  onConfirm: async () => {
    const ids = treeRef.value?.getCheckedKeys();
    if (ids && ids.length > 0) {
      modalSettingApi.lock();
      try {
        await saveHierarchy({
          parentId: ids[0],
          ids: modalSettingApi.getData(),
        });
        modalSettingApi.close();
        onRefresh();
      } finally {
        modalSettingApi.unlock();
      }
    } else {
      message.warning($t('system.menu.settingConfirmWarning'));
    }
  },
});

const batchSetting = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    modalSettingApi.setData(rows.map((row) => row.id)).open();
  } else {
    message.warning($t('system.menu.settingWarning'));
  }
};
</script>
<template>
  <Page auto-content-height>
    <ModalSetting :loading="treeLoading">
      <ElInput v-model="filterText" class="w-60 mb-2" :placeholder="$t('common.searchPlaceholder')" />
      <ElTree
        ref="treeRef"
        :data="treeData"
        show-checkbox
        :expand-on-click-node="false"
        check-on-click-node
        check-strictly
        accordion
        node-key="id"
        highlight-current
        :props="defaultProps"
        :default-expanded-keys="['-1']"
        :filter-node-method="filterNode"
        @check-change="treeCheck" />
    </ModalSetting>
    <Modal @success="onRefresh" />
    <Grid>
      <template #toolbar-tools>
        <ElSelect v-model="clientId" placeholder="请选择客户端" class="w-40!">
          <ElOption v-for="item in clients" :key="item.id" :label="item.name" :value="item.id" />
        </ElSelect>
      </template>
      <template #toolbar-actions>
        <ElButton type="primary" @click="onCreate" v-access:code="'SYSTEM_FUNCTION_ADD'">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create') }}
        </ElButton>
        <ElButton type="danger" @click="batchDelete" v-access:code="'SYSTEM_FUNCTION_DELETE'">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
        <ElButton type="success" @click="sync">
          <IconifyIcon icon="ep:refresh" class="size-5" v-access:code="'SYSTEM_FUNCTION_GENERATE'" />
          {{ $t('system.menu.sync') }}
        </ElButton>
        <ElButton type="warning" @click="batchSetting" v-access:code="'SYSTEM_FUNCTION_HIERARCHY'">
          <Settings class="size-5" />
          {{ $t('system.menu.setting') }}
        </ElButton>
      </template>
      <template #functionName="{ row }">
        <div class="flex w-full items-center gap-1">
          <div class="size-5 shrink-0">
            <IconifyIcon v-if="row.functionType === 2" :icon="row.icon || 'carbon:api-1'" class="size-full" />
            <IconifyIcon v-else-if="row.functionType === 0" icon="carbon:button-centered" class="size-full" />
            <IconifyIcon v-else-if="row.icon" :icon="row.icon || 'carbon:circle-dash'" class="size-full" />
          </div>
          <span class="flex-auto">{{ $t(row.functionName) }}</span>
          <div class="items-center justify-end"></div>
        </div>
      </template>
    </Grid>
  </Page>
</template>
<style lang="scss" scoped>
.menu-badge {
  top: 50%;
  right: 0;
  transform: translateY(-50%);

  & > :deep(div) {
    padding-top: 0;
    padding-bottom: 0;
  }
}
</style>
