<script lang="ts" setup>
import type { TableInstance } from 'element-plus';

import type { SystemRoleApi } from '#/api/system/role';

import { nextTick, ref, watch } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';
import { $t } from '@vben/locales';

import { ElAside, ElContainer, ElMain, ElOption, ElSelect, ElTable, ElTableColumn, ElTag, ElTree } from 'element-plus';

import {
  getClientMenuList,
  getDataScopeByMenu,
  getDataScopeIdsByRole,
  getMenuTreeByClient,
  saveRoleDataScope,
} from '#/api/system/role';
import { useMessage } from '#/composables/use-message';

const emit = defineEmits<{
  success: [];
}>();

const { message } = useMessage();

const roleId = ref('');
const menuTitle = ref('');

// 客户端+顶部菜单级联选择
const clientMenuList = ref<any[]>([]);
// 以二级结构展示：第一级客户端，第二级顶部菜单
const selectedClientId = ref('');
const selectedTopMenuId = ref('');

// 菜单树
const menuData = ref<any[]>([]);

// 数据权限列表
const scopeList = ref<SystemRoleApi.DataScope[]>([]);
const dataScopeLoading = ref(false);
const dataScopeTableRef = ref<TableInstance>();
const dataIds = ref<string[]>([]);
// 标记是否允许更新 dataIds（回显时禁止）
const isDataChange = ref(true);

const coverNameTree = (data: any[]) => {
  return data.map((item) => {
    item.name = $t(item.name);
    if (item.hasChildren) {
      item.children = coverNameTree(item.children);
    }
    return item;
  });
};

// 客户端选择变更 -> 刷新菜单树
watch([selectedClientId, selectedTopMenuId], async ([cid, mid]) => {
  if (!cid) return;
  const res = await getMenuTreeByClient({
    clientId: cid,
    topMenuId: mid || undefined,
  });
  menuData.value = coverNameTree(res ?? []);
  scopeList.value = [];
});

// ===== 菜单节点点击 -> 加载数据权限 =====
async function onMenuNodeClick(data: any) {
  dataScopeLoading.value = true;
  const res = await getDataScopeByMenu(data.id);
  dataScopeLoading.value = false;
  scopeList.value = res ?? [];

  isDataChange.value = false;
  await nextTick();
  const toSelect = scopeList.value.filter((e) => dataIds.value.includes(e.id));
  toSelect.forEach((row) => {
    dataScopeTableRef.value?.toggleRowSelection(row, true);
  });
  isDataChange.value = true;
}

// ===== 表格勾选 =====
function onSelectionChange(selection: SystemRoleApi.DataScope[]) {
  if (!isDataChange.value) return;
  // 先移除当前列表的所有项
  scopeList.value.forEach((e) => {
    const idx = dataIds.value.indexOf(e.id);
    if (idx !== -1) dataIds.value.splice(idx, 1);
  });
  // 添加已选中的
  selection.forEach((e) => {
    if (!dataIds.value.includes(e.id)) dataIds.value.push(e.id);
  });
}

// ===== 弹窗 =====
const [Drawer, drawerApi] = useVbenDrawer<{ id: string; name: string }>({
  onOpenChange: async (isOpen) => {
    if (isOpen) {
      const data = drawerApi.getData();
      roleId.value = data?.id ?? '';
      menuTitle.value = $t(data?.name ?? '');
      selectedClientId.value = '';
      selectedTopMenuId.value = '';
      scopeList.value = [];
      dataIds.value = [];

      const clients = await getClientMenuList();
      clientMenuList.value = clients ?? [];

      if (clientMenuList.value.length === 0) {
        message.error($t('common.noClient'));
        drawerApi.close();
        return;
      }

      // 查询角色已有数据权限
      const ids = await getDataScopeIdsByRole(roleId.value);
      dataIds.value = ids ?? [];

      // 默认选第一个客户端
      const firstClient = clientMenuList.value[0];
      selectedClientId.value = firstClient?.id ?? '';

      // 加载菜单树
      const res = await getMenuTreeByClient({
        clientId: selectedClientId.value,
      });
      menuData.value = res ?? [];
    }
  },
  onConfirm: onSubmit,
});

async function onSubmit() {
  drawerApi.lock();
  try {
    await saveRoleDataScope({
      dataIds: dataIds.value,
      roleId: roleId.value,
    });
    message.success($t('ui.actionMessage.operationSuccess'));
    drawerApi.close();
    emit('success');
  } finally {
    drawerApi.unlock();
  }
}
</script>
<template>
  <Drawer
    :title="`[${menuTitle}] ${$t('system.role.dataPermissionTitle')}`"
    class="min-w-[900px] w-[60%]"
    content-class="flex flex-col">
    <div class="mb-3 shrink-0 flex items-center gap-2">
      <span class="text-sm">{{ $t('system.role.selectClient') }}：</span>
      <ElSelect
        v-model="selectedClientId"
        :placeholder="$t('common.pleaseSelect', [$t('system.role.selectClient')])"
        class="w-42!">
        <ElOption v-for="item in clientMenuList" :key="item.id" :label="item.name" :value="item.id" />
      </ElSelect>
      <!--      <span class="text-sm">{{ $t('system.role.selectMenu') }}：</span>-->
      <!--      <ElSelect-->
      <!--        v-if="-->
      <!--          clientMenuList.find((c) => c.id === selectedClientId)?.children-->
      <!--            ?.length > 0-->
      <!--        "-->
      <!--        v-model="selectedTopMenuId"-->
      <!--        :placeholder="$t('common.pleaseSelect', [$t('system.role.selectMenu')])"-->
      <!--        class="w-42!"-->
      <!--        clearable-->
      <!--      >-->
      <!--        <ElOption-->
      <!--          v-for="item in clientMenuList.find((c) => c.id === selectedClientId)-->
      <!--            ?.children ?? []"-->
      <!--          :key="item.id"-->
      <!--          :label="item.name"-->
      <!--          :value="item.id"-->
      <!--        />-->
      <!--      </ElSelect>-->
    </div>

    <ElContainer class="min-h-[500px] flex-1">
      <!-- 菜单树 -->
      <ElAside class="border-r pr-2" width="200px">
        <p class="mb-2 font-semibold">{{ $t('system.role.menu') }}</p>
        <ElTree
          :data="menuData"
          default-expand-all
          node-key="id"
          :props="{ label: 'name', children: 'children' }"
          @node-click="onMenuNodeClick"
          class="overflow-auto"
          style="height: calc(100% - 32px)" />
      </ElAside>

      <!-- 数据权限列表 -->
      <ElMain class="p-0 pl-2">
        <p class="mb-2 font-semibold">{{ $t('system.role.dataPermission') }}</p>
        <ElTable
          ref="dataScopeTableRef"
          :data="scopeList"
          v-loading="dataScopeLoading"
          row-key="id"
          border
          height="calc(100% - 32px)"
          @selection-change="onSelectionChange">
          <ElTableColumn type="selection" width="55" />
          <ElTableColumn prop="scopeCode" :label="$t('system.role.dataScopeCode')" show-overflow-tooltip />
          <ElTableColumn prop="scopeName" :label="$t('system.role.dataScopeName')" show-overflow-tooltip />
          <ElTableColumn prop="scopeType" :label="$t('system.role.dataScopeType')" width="160" align="center">
            <template #default="{ row }">
              <ElTag>{{ row.params?.scopeType || '--' }}</ElTag>
            </template>
          </ElTableColumn>
          <ElTableColumn prop="params.allRole" :label="$t('system.role.dataScopeAllRole')" width="110" align="center">
            <template #default="{ row }">
              <ElTag v-if="row.allRole">{{ $t('common.yes') }}</ElTag>
              <ElTag v-else type="danger">{{ $t('common.no') }}</ElTag>
            </template>
          </ElTableColumn>
        </ElTable>
      </ElMain>
    </ElContainer>
  </Drawer>
</template>
