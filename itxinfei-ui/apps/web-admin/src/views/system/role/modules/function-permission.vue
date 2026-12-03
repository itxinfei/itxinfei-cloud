<script lang="ts" setup>
import type { TableInstance } from 'element-plus';

import { nextTick, ref, watch } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';
import { $t } from '@vben/locales';

import {
  ElAside,
  ElContainer,
  ElLink,
  ElMain,
  ElOption,
  ElPopover,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
  ElTree,
} from 'element-plus';

import { selectList } from '#/api/system/client';
import {
  addRoleFunction,
  getFunctionTreeByMenu,
  getInterfaceList,
  getMenuTreeByClient,
  getRoleTopMenuIds,
  getTopMenuSelect,
  queryFunctionIdsByRole,
} from '#/api/system/role';
import { useMessage } from '#/composables/use-message';

const emit = defineEmits<{
  success: [];
}>();
const { message } = useMessage();

// 当前角色ID
const roleId = ref('');
const menuTitle = ref('');

// 客户端列表
const clientList = ref<any[]>([]);
const selectedClientId = ref('');

// 顶部菜单
const topMenuList = ref<any[]>([]);
const topMenuIds = ref<string[]>([]);
const topMenuRef = ref<InstanceType<typeof ElTree>>();

// 菜单树
const menuGrantList = ref<any[]>([]);
const menuTreeRef = ref<InstanceType<typeof ElTree>>();

// 接口资源
const interfaceList = ref<any[]>([]);

// 功能列表（按钮+接口）
const functionList = ref<any[]>([]);
const functionIds = ref<string[]>([]);
const functionTableRef = ref<TableInstance>();
const functionLoading = ref(false);

// 接口 popover 相关
const showInterfaceList = ref<any[]>([]);
const isShowInterface = ref(false);
// 使用 Map 存储每个功能行对应的表格 ref，key 为功能行的 id
const interfaceTableRefs = new Map<string, TableInstance>();
// 当前显示接口 popover 的功能行 id
const currentInterfaceRowId = ref<string>('');
// 操作版本号，用于在快速切换时判断异步操作是否仍然有效
let popoverVersion = 0;

// 设置表格 ref 的函数
function setInterfaceTableRef(el: null | TableInstance, rowId: string) {
  if (el) {
    interfaceTableRefs.set(rowId, el);
  } else {
    interfaceTableRefs.delete(rowId);
  }
}

const coverNameTree = (data: any[]) => {
  return data.map((item) => {
    item.name = $t(item.name);
    if (item.hasChildren) {
      item.children = coverNameTree(item.children);
    }
    return item;
  });
};

// ===== watch clientId 变化 =====
watch(selectedClientId, async (clientId) => {
  menuGrantList.value = [];
  topMenuList.value = [];
  interfaceList.value = [];
  functionList.value = [];

  if (!clientId) return;

  const [interfaceRes, menuTreeRes, topMenuRes] = await Promise.all([
    getInterfaceList(clientId),
    getMenuTreeByClient({ clientId }),
    getTopMenuSelect(clientId),
  ]);

  interfaceList.value = interfaceRes ?? [];
  menuGrantList.value = coverNameTree(menuTreeRes ?? []);
  topMenuList.value = topMenuRes ?? [];

  selectTopMenu();
  selectLeftMenu();
  loadFunctionList();
});

// ===== 顶部菜单选中 =====
function selectTopMenu() {
  nextTick(() => {
    topMenuRef.value?.setCheckedKeys(topMenuIds.value);
  });
}

// function _onTopMenuCheck(_data: any, _isChecked: boolean) {
//   const idx = topMenuIds.value.indexOf(_data.id);
//   if (_isChecked && idx === -1) {
//     topMenuIds.value.push(_data.id);
//   }
//   if (!_isChecked && idx !== -1) {
//     topMenuIds.value.splice(idx, 1);
//   }
// }

// ===== 菜单树选中 =====
function selectLeftMenu() {
  const result: string[] = [];
  const callback = (tree: any[]) => {
    tree.forEach((e) => {
      if (e.hasChildren) {
        callback(e.children ?? []);
      } else {
        if (functionIds.value.includes(e.id)) {
          result.push(e.id);
        }
      }
    });
  };
  callback(menuGrantList.value);
  nextTick(() => {
    menuTreeRef.value?.setCheckedKeys(result);
  });
}

// 点击顶部菜单节点 -> 刷新左侧菜单树
// async function _onTopMenuNodeClick(_data: any) {
//   const res = await getMenuTreeByClient({
//     clientId: selectedClientId.value,
//     topMenuId: _data.id,
//   });
//   menuGrantList.value = res ?? [];
//   selectLeftMenu();
// }

// 菜单树勾选变化
function onMenuCheck(node: any) {
  delAllFunctions(menuGrantList.value);
  functionIds.value.push(
    ...(menuTreeRef.value?.getCheckedKeys() as string[]),
    ...(menuTreeRef.value?.getHalfCheckedKeys() as string[]),
  );

  // 同步当前显示的接口
  functionList.value
    .filter((f) => f.parentId === node.id && f.functionType === 2)
    .forEach((f) => {
      if (functionIds.value.includes(f.parentId)) {
        functionTableRef.value?.toggleRowSelection(f, true);
      } else {
        functionTableRef.value?.toggleRowSelection(f, false);
      }
    });

  interfaceList.value
    .filter((f) => f.parentId === node.id)
    .forEach((f) => {
      if (functionIds.value.includes(f.parentId) && !functionIds.value.includes(f.id)) {
        functionIds.value.push(f.id);
      } else if (!functionIds.value.includes(f.parentId) && functionIds.value.includes(f.id)) {
        functionIds.value.splice(functionIds.value.indexOf(f.id), 1);
      }
    });
}

function delAllFunctions(list: any[]) {
  list.forEach((e) => {
    if (e.hasChildren) {
      delAllFunctions(e.children ?? []);
    }
    const idx = functionIds.value.indexOf(e.id);
    if (idx !== -1) {
      functionIds.value.splice(idx, 1);
    }
  });
}

// 点击菜单节点 -> 加载功能列表
async function onMenuNodeClick(data: any = {}) {
  await loadFunctionList(data);
}

async function loadFunctionList(data: any = {}) {
  functionLoading.value = true;
  functionList.value = [];

  const res = await getFunctionTreeByMenu({
    id: data.id,
    clientId: selectedClientId.value,
  });
  functionLoading.value = false;

  functionList.value = res ?? [];
  // 追加当前菜单下的接口
  functionList.value.push(...interfaceList.value.filter((f) => f.parentId === (data.id ?? -1)));

  await nextTick();
  // 回显选中
  const toSelect: any[] = [];
  functionIds.value.forEach((id) => {
    const addIds = (list: any[]) => {
      list.forEach((e) => {
        if (e.id === id) toSelect.push(e);
        if (e.hasChildren) addIds(e.children ?? []);
      });
    };
    addIds(functionList.value);
  });
  toSelect.forEach((row) => {
    functionTableRef.value?.toggleRowSelection(row, true);
  });
}

// ===== 功能表格选择 =====
function onFunctionSelect(selection: any[], row: any) {
  const isCheck = selection.includes(row);
  if (row.hasChildren) {
    listChildren(row.children ?? [], isCheck);
  }

  // 向上勾选父级
  if (isCheck) {
    checkAncestors(row);
  }

  updateFunctionId(row, isCheck);
}

function onFunctionSelectAll(selection: any[]) {
  const isCheck = selection.length > 0;
  functionList.value.forEach((sel) => {
    if (sel.hasChildren) {
      listChildren(sel.children ?? [], isCheck);
    }
    updateFunctionId(sel, isCheck);
  });
}

function listChildren(list: any[], isCheck: boolean) {
  list.forEach((e) => {
    functionTableRef.value?.toggleRowSelection(e, isCheck);
    if (e.hasChildren) listChildren(e.children ?? [], isCheck);
    updateFunctionId(e, isCheck);
  });
}

function updateFunctionId(row: any, isCheck: boolean) {
  const idx = functionIds.value.indexOf(row.id);
  if (isCheck) {
    if (idx === -1) functionIds.value.push(row.id);
    // 自动选中下属接口
    interfaceList.value
      .filter((f) => f.parentId === row.id)
      .forEach((f) => {
        if (!functionIds.value.includes(f.id)) functionIds.value.push(f.id);
      });
  } else {
    if (idx !== -1) functionIds.value.splice(idx, 1);
    interfaceList.value
      .filter((f) => f.parentId === row.id)
      .forEach((f) => {
        const fi = functionIds.value.indexOf(f.id);
        if (fi !== -1) functionIds.value.splice(fi, 1);
      });
  }
}

function checkAncestors(row: any) {
  const parent = findById(functionList.value, row.parentId);
  if (!parent) return;
  functionTableRef.value?.toggleRowSelection(parent, true);
  if (!functionIds.value.includes(parent.id)) {
    functionIds.value.push(parent.id);
    interfaceList.value
      .filter((f) => f.parentId === parent.id)
      .forEach((f) => {
        if (!functionIds.value.includes(f.id)) functionIds.value.push(f.id);
      });
  }
  checkAncestors(parent);
}

function findById(list: any[], id: string): any {
  for (const e of list) {
    if (e.id === id) return e;
    if (e.hasChildren) {
      const found = findById(e.children ?? [], id);
      if (found) return found;
    }
  }
  return undefined;
}

// ===== 接口 popover =====
function onShowInterface(row: any) {
  // 增加版本号，使之前的异步操作失效
  popoverVersion++;
  // 记录当前显示的功能行 id
  currentInterfaceRowId.value = row.id;
  // 先重置状态，防止旧事件触发
  isShowInterface.value = false;
  showInterfaceList.value = interfaceList.value.filter((f) => f.parentId === row.id);
}

function onHideInterface() {
  // 增加版本号，使正在进行的异步操作失效
  popoverVersion++;
  // 清空当前功能行 id
  currentInterfaceRowId.value = '';
  isShowInterface.value = false;
  // 延迟清空数据，确保动画完成后再清空，同时避免快速切换时清空新数据
  setTimeout(() => {
    // 只有当没有新的 popover 显示时才清空
    if (!currentInterfaceRowId.value) {
      showInterfaceList.value = [];
    }
  }, 100);
}

function onAfterEnterInterface(row: any) {
  // 记录当前版本号
  const currentVersion = popoverVersion;

  // 使用多次 nextTick 确保表格完全渲染
  nextTick(() => {
    nextTick(() => {
      // 检查版本号是否匹配，如果不匹配说明已有新的操作，放弃本次恢复
      if (currentVersion !== popoverVersion) {
        return;
      }

      // 再次检查当前显示的是否是同一个行
      if (currentInterfaceRowId.value !== row.id) {
        return;
      }

      const tableRef = interfaceTableRefs.get(row.id);
      if (!tableRef) {
        console.warn('Interface table ref not found for row:', row.id);
        return;
      }

      // 先清除所有选中状态
      tableRef.clearSelection();

      // 再恢复选中状态
      showInterfaceList.value.forEach((item) => {
        const shouldSelect = functionIds.value.includes(item.id);
        if (shouldSelect) {
          tableRef.toggleRowSelection(item, true);
        }
      });

      // 标记为已展示（避免回显触发 selection-change 误写入）
      isShowInterface.value = true;
    });
  });
}

function onInterfaceSelectionChange(selected: any[]) {
  if (!isShowInterface.value) return;
  showInterfaceList.value.forEach((i) => {
    const idx = functionIds.value.indexOf(i.id);
    if (idx !== -1) functionIds.value.splice(idx, 1);
  });
  selected
    .map((s: any) => s.id)
    .forEach((id: string) => {
      if (!functionIds.value.includes(id)) {
        functionIds.value.push(id);
      }
    });
}

// ===== 弹窗 =====
const [Drawer, drawerApi] = useVbenDrawer<{ id: string; name: string }>({
  onOpenChange: async (isOpen) => {
    if (isOpen) {
      const data = drawerApi.getData();
      roleId.value = data?.id ?? '';
      menuTitle.value = data?.name ?? '';
      functionIds.value = [];
      topMenuIds.value = [];
      selectedClientId.value = '';

      const clients = await selectList();
      clientList.value = clients ?? [];

      if (clientList.value.length === 0) {
        message.error($t('common.noClient'));
        drawerApi.close();
        return;
      }

      const [fnIds, tmIds] = await Promise.all([queryFunctionIdsByRole(roleId.value), getRoleTopMenuIds(roleId.value)]);
      functionIds.value = fnIds ?? [];
      topMenuIds.value = tmIds ?? [];

      // 触发 watch
      selectedClientId.value = clientList.value[0]?.id ?? '';
    } else {
      // 关闭时重置
      selectedClientId.value = '';
    }
  },
  onConfirm: onSubmit,
});

async function onSubmit() {
  drawerApi.lock();
  try {
    await addRoleFunction({
      functionIds: functionIds.value,
      roleId: roleId.value,
      topMenuIds: topMenuIds.value,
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
    :title="`[${menuTitle}] ${$t('system.role.functionPermissionTitle')}`"
    class="min-w-[900px] w-[60%]"
    content-class="flex flex-col">
    <div class="mb-3 shrink-0 flex items-center gap-2">
      <span class="text-sm">{{ $t('system.role.selectClient') }}：</span>
      <ElSelect v-model="selectedClientId" :placeholder="$t('system.role.selectClient')" class="w-48!">
        <ElOption v-for="item in clientList" :key="item.id" :label="item.name" :value="item.id" />
      </ElSelect>
    </div>

    <ElContainer class="min-h-0 flex-1">
      <!-- 顶部菜单 -->
      <!--      <ElAside class="border-r pr-2" width="180px">-->
      <!--        <p class="mb-2 font-semibold">{{ $t('system.role.topMenu') }}</p>-->
      <!--        <ElTree-->
      <!--          ref="topMenuRef"-->
      <!--          :data="topMenuList"-->
      <!--          :expand-on-click-node="false"-->
      <!--          :check-on-click-leaf="false"-->
      <!--          show-checkbox-->
      <!--          node-key="id"-->
      <!--          :props="{ label: 'name', children: 'children' }"-->
      <!--          @check-change="_onTopMenuCheck"-->
      <!--          @node-click="_onTopMenuNodeClick"-->
      <!--          class="overflow-auto"-->
      <!--          style="height: calc(100% - 32px)"-->
      <!--        />-->
      <!--      </ElAside>-->

      <!-- 菜单树 -->
      <ElAside class="border-r px-2" width="200px">
        <p class="mb-2 font-semibold">{{ $t('system.role.menu') }}</p>
        <ElTree
          ref="menuTreeRef"
          :data="menuGrantList"
          show-checkbox
          default-expand-all
          :expand-on-click-node="false"
          :check-on-click-leaf="false"
          node-key="id"
          :props="{ label: 'name', children: 'children' }"
          @check-change="onMenuCheck"
          @node-click="onMenuNodeClick"
          class="overflow-auto"
          style="height: calc(100% - 32px)" />
      </ElAside>

      <!-- 功能列表 -->
      <ElMain class="p-0 pl-2">
        <p class="mb-2 font-semibold">
          {{ $t('system.role.buttonInterface') }}
        </p>
        <ElTable
          ref="functionTableRef"
          :data="functionList"
          v-loading="functionLoading"
          row-key="id"
          border
          :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
          default-expand-all
          height="calc(100% - 32px)"
          @select="onFunctionSelect"
          @select-all="onFunctionSelectAll">
          <ElTableColumn type="selection" width="55" />
          <ElTableColumn prop="functionName" :label="$t('system.menu.functionName')" show-overflow-tooltip>
            <template #default="{ row }">
              <ElPopover
                placement="right-end"
                :title="$t('system.role.interfaceResource')"
                width="500"
                :disabled="interfaceList.filter((f) => f.parentId === row.id).length <= 0"
                :close-delay="0"
                trigger="hover"
                @show="onShowInterface(row)"
                @hide="onHideInterface"
                @after-enter="onAfterEnterInterface(row)">
                <template #default>
                  <ElTable
                    :ref="(el: any) => setInterfaceTableRef(el, row.id)"
                    :data="showInterfaceList"
                    @selection-change="onInterfaceSelectionChange">
                    <ElTableColumn type="selection" width="55" />
                    <ElTableColumn prop="functionName" :label="$t('system.menu.functionName')" show-overflow-tooltip />
                    <ElTableColumn prop="url" :label="$t('system.menu.url')" show-overflow-tooltip />
                  </ElTable>
                </template>
                <template #reference>
                  <ElLink
                    :type="interfaceList.filter((f) => f.parentId === row.id).length <= 0 ? 'info' : 'primary'"
                    :underline="false">
                    {{ row.functionName }}
                  </ElLink>
                </template>
              </ElPopover>
            </template>
          </ElTableColumn>
          <ElTableColumn prop="alias" :label="$t('system.menu.alias')" show-overflow-tooltip />
          <ElTableColumn prop="code" :label="$t('system.menu.code')" show-overflow-tooltip />
          <ElTableColumn prop="url" :label="$t('system.menu.url')" show-overflow-tooltip />
          <ElTableColumn prop="functionType" :label="$t('system.menu.functionType')" align="center" width="100">
            <template #default="{ row }">
              <ElTag :type="row.functionType === 0 ? 'danger' : 'success'">
                {{ row.functionType === 0 ? $t('common.functionType0') : $t('common.functionType2') }}
              </ElTag>
            </template>
          </ElTableColumn>
        </ElTable>
      </ElMain>
    </ElContainer>
  </Drawer>
</template>
