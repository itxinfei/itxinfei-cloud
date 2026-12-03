<script lang="ts" setup>
import { ref } from 'vue';

import { confirm, useVbenDrawer, useVbenModal } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { ElButton } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getDict } from '#/api/system/dict';
import { deleteRoleUser, getRoleUserList } from '#/api/system/role';
import { useMessage } from '#/composables/use-message';

import AddMemberDialog from './add-member.vue';

const { message } = useMessage();
const roleId = ref('');
const roleName = ref('');
const searchParams = ref<Record<string, any>>({});

// ===== 角色成员列表 =====
const [MemberGrid, memberGridApi] = useVbenVxeGrid({
  separator: false,
  formOptions: {
    showCollapseButton: false,
    schema: [
      {
        component: 'Input',
        fieldName: 'loginId',
        label: $t('system.role.loginId'),
        componentProps: { clearable: true },
      },
      {
        component: 'Input',
        fieldName: 'nickName',
        label: $t('system.role.nickName'),
        componentProps: { clearable: true },
      },
      {
        component: 'ApiSelect',
        fieldName: 'userType',
        label: $t('system.role.userType'),
        componentProps: {
          clearable: true,
          class: 'w-full',
          api: getDict,
          params: { dictTypeCode: 'USER_TYPE' },
          afterFetch: (data: any[]) => {
            return Array.isArray(data)
              ? data.map((item: any) => ({
                  label: item.label ?? item.name,
                  value: Number(item.value ?? item.code),
                }))
              : [];
          },
        },
      },
    ],
  },
  gridOptions: {
    columns: [
      {
        align: 'center',
        field: 'checkbox',
        type: 'checkbox',
        width: 50,
      },
      {
        align: 'center',
        field: 'loginId',
        title: $t('system.role.loginId'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'nickName',
        title: $t('system.role.nickName'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'orgName',
        title: $t('system.role.orgName'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'userName',
        title: $t('system.role.userName'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'params.userType',
        cellRender: {
          name: 'CellTag',
        },
        title: $t('system.role.userType'),
        minWidth: 120,
      },
      {
        align: 'center',
        field: 'telephone',
        title: $t('system.role.telephone'),
        minWidth: 120,
      },
    ],
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page: page }: any, formValues: any) => {
          searchParams.value = formValues ?? {};
          return await getRoleUserList({
            ...formValues,
            roleIdEq: roleId.value,
            pageNum: page.currentPage,
            pageSize: page.pageSize,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    toolbarConfig: {
      custom: false,
      export: false,
      refresh: true,
      search: true,
      zoom: false,
    },
  },
});

// ===== 添加成员弹窗 =====
const [AddMemberModal, addMemberModalApi] = useVbenModal({
  connectedComponent: AddMemberDialog,
  destroyOnClose: true,
});

const [Drawer, drawerApi] = useVbenDrawer<{
  id: string;
  name: string;
}>({
  onOpenChange(isOpen) {
    if (isOpen) {
      const data = drawerApi.getData();
      roleId.value = data?.id ?? '';
      roleName.value = data?.name ?? '';
      memberGridApi.query();
    }
  },
});

function onAddMember() {
  addMemberModalApi
    .setData({
      roleId: roleId.value,
    })
    .open();
}

async function onRemoveMember() {
  const rows = memberGridApi.grid.getCheckboxRecords();
  if (!rows || rows.length === 0) {
    message.warning($t('system.role.selectRemUserWarning'));
    return;
  }
  confirm({
    beforeClose({ isConfirm }) {
      if (isConfirm) {
        const userIds = rows.map((r: any) => r.id);
        return deleteRoleUser({ roleId: roleId.value, userIds });
      }
    },
    content: $t('common.removeConfirm', [$t('common.batchDeleteConfirm')]),
    icon: 'warning',
  }).then(() => {
    message.success($t('common.removeSuccess'));
    memberGridApi.query();
  });
}

function onMemberAdded() {
  memberGridApi.query();
}
</script>
<template>
  <Drawer :title="`[${roleName}] ${$t('system.role.memberTitle')}`" class="w-[50%]">
    <AddMemberModal @success="onMemberAdded" />
    <MemberGrid>
      <template #toolbar-actions>
        <ElButton type="primary" v-access:code="'SYSTEM_ROLE_ADDUSER'" @click="onAddMember">
          {{ $t('system.role.memberAdd') }}
        </ElButton>
        <ElButton type="danger" v-access:code="'SYSTEM_ROLE_DELUSER'" @click="onRemoveMember">
          {{ $t('system.role.memberRemove') }}
        </ElButton>
      </template>
    </MemberGrid>
  </Drawer>
</template>
