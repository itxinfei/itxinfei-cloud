<script lang="ts" setup>
import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemDataScopeApi } from '#/api/system/dataScope';
import type { SelectVO } from '#/api/type';

import { onMounted, ref, watch } from 'vue';

import { Page, useVbenDrawer } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElOption, ElSelect } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { selectList } from '#/api/system/client';
import { getMenuListByParent, getTopMenuSelect } from '#/api/system/dataScope';
import { useMessage } from '#/composables/use-message';

import { useMenuColumns, useMenuFormSchema } from './data';
import ScopeList from './modules/scope-list.vue';

const { message } = useMessage();

// ==================== 客户端 & 顶部菜单过滤 ====================
const clientId = ref<string | undefined>();
const clients = ref<SelectVO[]>([]);
const menuId = ref<string | undefined>();
const menuList = ref<Array<{ id: string; name: string }>>([]);

onMounted(async () => {
  clients.value = await selectList();
  if (clients.value.length === 0) {
    message.error($t('system.menu.selectClient'));
    return;
  }
  clientId.value = clients.value[0]?.id;
  // clientId 赋值完成后再触发查询
  await menuGridApi.query();
});

watch(clientId, async (val) => {
  menuId.value = undefined;
  menuList.value = [];
  if (val) {
    menuList.value = await getTopMenuSelect(val);
    await menuGridApi.query();
  }
});

watch(menuId, async () => {
  await menuGridApi.query();
});

// ==================== 主表格：菜单树 ====================
const onMenuActionClick = async ({ code, row }: OnActionClickParams<SystemDataScopeApi.MenuItem>) => {
  if (code === 'config') {
    openScopeDrawer(row);
  }
};

const [MenuGrid, menuGridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useMenuFormSchema(),
    showCollapseButton: false,
  },
  gridOptions: {
    columns: useMenuColumns(onMenuActionClick),
    checkboxConfig: {},
    keepSource: true,
    pagerConfig: {
      enabled: false,
    },
    proxyConfig: {
      autoLoad: false,
      ajax: {
        query: async ({ page: _page }: any, formValues: any) => {
          if (!clientId.value) {
            message.warning($t('system.menu.selectClient'));
            return;
          }
          return await getMenuListByParent(clientId.value, {
            ...(menuId.value ? { menuId_eq: menuId.value } : {}),
            ...formValues,
          });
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
          return await getMenuListByParent(clientId.value, {
            parentId_eq: row.id,
          });
        }
      },
      transform: false,
    },
  } as VxeTableGridOptions<SystemDataScopeApi.MenuItem>,
});

// ==================== 权限配置抽屉 ====================
const [ScopeListDrawer, scopeListDrawerApi] = useVbenDrawer({
  connectedComponent: ScopeList,
  destroyOnClose: true,
});

function openScopeDrawer(row: SystemDataScopeApi.MenuItem) {
  scopeListDrawerApi.setData({ id: row.id, name: row.functionName }).open();
}
</script>
<template>
  <Page auto-content-height>
    <ScopeListDrawer />
    <!-- 主表格：菜单树 -->
    <MenuGrid :table-title="$t('system.dataScope.name')">
      <template #toolbar-tools>
        <ElSelect
          v-model="clientId"
          :placeholder="$t('common.pleaseSelect', [$t('system.client.name')])"
          class="w-44!"
          :clearable="false">
          <ElOption v-for="item in clients" :key="item.id" :label="item.name" :value="item.id" />
        </ElSelect>
        <!--        <ElSelect-->
        <!--          v-model="menuId"-->
        <!--          :placeholder="$t('common.pleaseSelect', [$t('system.dataScope.topMenu')])"-->
        <!--          class="w-44! ml-2"-->
        <!--          clearable-->
        <!--        >-->
        <!--          <ElOption-->
        <!--            v-for="item in menuList"-->
        <!--            :key="item.id"-->
        <!--            :label="item.name"-->
        <!--            :value="item.id"-->
        <!--          />-->
        <!--        </ElSelect>-->
      </template>
      <template #icon="{ row }">
        <IconifyIcon v-if="row.icon" :icon="row.icon" class="size-5" />
      </template>
      <template #functionName="{ row }">
        <div class="flex w-full items-center gap-1">
          <div class="size-5 shrink-0">
            <IconifyIcon v-if="row.functionType === 2" icon="carbon:button-centered" class="size-full" />
            <IconifyIcon v-else-if="row.functionType === 0" :icon="row.icon || 'carbon:api-1'" class="size-full" />
            <IconifyIcon v-else-if="row.icon" :icon="row.icon || 'carbon:circle-dash'" class="size-full" />
          </div>
          <span class="flex-auto">{{ $t(row.functionName) }}</span>
        </div>
      </template>
    </MenuGrid>
  </Page>
</template>
