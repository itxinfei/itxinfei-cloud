<script lang="ts" setup>
import type { FilterNodeMethodFunction, TreeInstance } from 'element-plus';

import type { OnActionClickParams, VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SystemDictApi } from '#/api/system/dict';

import { reactive, ref, watch } from 'vue';

import { useAccess } from '@vben/access';
import { ColPage, confirm, useVbenModal } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElButtonGroup, ElInput, ElTag, ElTree } from 'element-plus';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  deleteDict,
  deleteDictType,
  getDictTypeTree,
  listDictByType,
  listDictChildList,
  stopDict,
} from '#/api/system/dict';
import { useMessage } from '#/composables/use-message';

import { useColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';
import TypeForm from './modules/type-form.vue';

const { message } = useMessage();
const { hasAccessByCodes } = useAccess();
// ======================== 左侧字典类型树 ========================

const treeData = ref<SystemDictApi.DictType[]>([]);
const treeLoading = ref(false);
const filterText = ref('');
const treeRef = ref<TreeInstance>();

/** 当前选中的字典类型 */
const selectedDictType = ref<null | SystemDictApi.DictType>(null);

/** 加载字典类型树 */
async function loadDictTypeTree() {
  treeLoading.value = true;
  try {
    treeData.value = (await getDictTypeTree()) ?? [];
  } finally {
    treeLoading.value = false;
  }
}

loadDictTypeTree();

/** 过滤树节点 */
watch(filterText, (val: string) => {
  treeRef.value?.filter(val);
});

const filterNode: FilterNodeMethodFunction = (value: string, data: any) => {
  if (!value) return true;
  return data.dictTypeName?.includes(value) || data.dictTypeCode?.includes(value);
};

/** 点击树节点，选中字典类型并加载右侧列表 */
function onTreeNodeClick(data: SystemDictApi.DictType) {
  selectedDictType.value = data;
  gridApi.query();
}

// ======================== 字典类型 CRUD（树节点hover操作） ========================

const [TypeModal, typeModalApi] = useVbenModal({
  connectedComponent: TypeForm,
  destroyOnClose: true,
});

const onAddDictType = () => {
  typeModalApi.setData({}).open();
};

const onEditDictType = (data: SystemDictApi.DictType) => {
  typeModalApi.setData({ id: data.id }).open();
};

const onDeleteDictType = async (data: SystemDictApi.DictType) => {
  await confirm({
    content: $t('ui.actionMessage.deleteConfirm', [data.dictTypeName]),
    icon: 'warning',
    async beforeClose({ isConfirm }) {
      if (isConfirm) {
        await deleteDictType(data.id);
        message.success($t('ui.actionMessage.deleteSuccess'));
        // 如果删除的是当前选中的类型，清空选中
        if (selectedDictType.value?.id === data.id) {
          selectedDictType.value = null;
        }
        loadDictTypeTree();
      }
    },
  });
};

const onTypeFormSuccess = () => {
  loadDictTypeTree();
};

// ======================== 右侧字典项表格 ========================

const [DictModal, dictModalApi] = useVbenModal({
  connectedComponent: Form,
  destroyOnClose: true,
});

const onActionClick = async ({ code, row }: OnActionClickParams<SystemDictApi.DictItem>) => {
  switch (code) {
    case 'append': {
      dictModalApi
        .setData({
          parentId: row.id,
          parentName: row.name,
          dictTypeCode: selectedDictType.value?.dictTypeCode,
        })
        .open();
      break;
    }
    case 'delete': {
      await deleteDict(row.id);
      message.success($t('ui.actionMessage.deleteSuccess', [row.name]));
      onRefresh();
      break;
    }
    case 'edit': {
      dictModalApi
        .setData({
          ...row,
          dictTypeCode: selectedDictType.value?.dictTypeCode,
        })
        .open();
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

const onCreate = () => {
  if (!selectedDictType.value) {
    message.warning($t('system.dict.selectDictType'));
    return;
  }
  dictModalApi.setData({ dictTypeCode: selectedDictType.value.dictTypeCode }).open();
};

/** 停用 */
const onStopDict = async (newHide: boolean, row: SystemDictApi.DictItem) => {
  return await stopDict(row.id, newHide);
};

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
    showCollapseButton: false,
  },
  gridOptions: {
    columns: useColumns(
      onActionClick,
      () => selectedDictType.value?.isTree ?? false,
      hasAccessByCodes(['SYSTEM_DICT_STOP']) ? onStopDict : undefined,
    ),
    checkboxConfig: {
      range: true,
    },
    keepSource: true,
    proxyConfig: {
      autoLoad: false,
      ajax: {
        query: async ({ page }, formValues) => {
          if (!selectedDictType.value?.dictTypeCode) {
            return { list: [], total: 0 };
          }
          return await listDictByType({
            ...formValues,
            dictTypeCode_eq: selectedDictType.value.dictTypeCode,
            pageNum: page.currentPage,
            pageSize: page.pageSize,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    treeConfig: {
      rowField: 'id',
      parentField: 'parentId',
      lazy: true,
      hasChildField: 'hasChildren',
      loadMethod: async ({ row }) => {
        return await listDictChildList(row.id);
      },
      transform: false,
    },
  } as VxeTableGridOptions<SystemDictApi.DictItem>,
});

/** 批量删除 */
const batchDelete = async () => {
  const rows = gridApi.grid.getCheckboxRecords();
  if (rows && rows.length > 0) {
    confirm({
      beforeClose({ isConfirm }) {
        if (isConfirm) {
          return deleteDict(rows.map((row) => row.id).join(','));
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

// ======================== 布局配置 ========================

const colPageProps = reactive({
  leftCollapsedWidth: 5,
  leftCollapsible: true,
  leftMaxWidth: 30,
  leftMinWidth: 15,
  leftWidth: 20,
  resizable: true,
  rightWidth: 80,
  splitHandle: true,
  splitLine: true,
});
</script>
<template>
  <ColPage auto-content-height v-bind="colPageProps">
    <!-- 左侧字典类型树 -->
    <template #left>
      <div
        v-loading="treeLoading"
        class="h-full overflow-auto mr-2 rounded-(--radius) border border-border bg-card p-2">
        <div class="flex items-center gap-2 mb-2">
          <ElButton v-access:code="'SYSTEM_DICT_TYPE_ADD'" type="primary" @click="onAddDictType">
            {{ $t('ui.actionTitle.create') }}
          </ElButton>
          <ElInput v-model="filterText" class="flex-1" :placeholder="$t('common.searchPlaceholder')" clearable />
        </div>
        <ElTree
          ref="treeRef"
          :data="treeData"
          :props="{ label: 'dictTypeName', children: 'children' }"
          node-key="id"
          highlight-current
          :expand-on-click-node="false"
          :filter-node-method="filterNode"
          default-expand-all
          @node-click="onTreeNodeClick">
          <template #default="{ node, data }">
            <div class="tree-node group flex w-full items-center justify-between overflow-hidden vxe-cell--label mr-2">
              <span class="truncate">{{ node.label }}</span>
              <!-- 默认显示编码，hover时隐藏 -->
              <span class="ml-2 shrink-0 text-xs text-[var(--el-color-info)] group-hover:hidden">
                {{ data.dictTypeCode }}
              </span>
              <!-- hover时显示编辑和删除按钮 -->
              <span class="ml-2 hidden shrink-0 items-center gap-1 group-hover:flex">
                <ElButtonGroup>
                  <ElButton
                    v-access:code="'SYSTEM_DICT_TYPE_UPDATE'"
                    link
                    type="primary"
                    @click.stop="onEditDictType(data)">
                    <IconifyIcon icon="ep:edit" class="size-3.5" />
                  </ElButton>
                  <ElButton
                    :disabled="!data.delEnabled"
                    v-access:code="'SYSTEM_DICT_TYPE_DELETE'"
                    link
                    type="danger"
                    @click.stop="onDeleteDictType(data)"
                    :title="!data.delEnabled ? $t('system.dict.systemDictTypeCannotDelete') : ''">
                    <IconifyIcon icon="ep:delete" class="size-3.5" />
                  </ElButton>
                </ElButtonGroup>
              </span>
            </div>
          </template>
        </ElTree>
      </div>
    </template>

    <!-- 右侧字典项列表 -->
    <TypeModal @success="onTypeFormSuccess" />
    <DictModal @success="onRefresh" />
    <Grid>
      <template #toolbar-actions>
        <ElButton v-if="selectedDictType" v-access:code="'SYSTEM_DICT_SAVE'" type="primary" @click="onCreate">
          <Plus class="size-5" />
          {{ $t('ui.actionTitle.create', [$t('system.dict.name')]) }}
        </ElButton>
        <ElButton v-if="selectedDictType" v-access:code="'SYSTEM_DICT_DELETE'" type="danger" @click="batchDelete">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('common.batchDelete') }}
        </ElButton>
      </template>
      <template #code="{ row }">
        <ElTag>{{ row.code }}</ElTag>
      </template>
      <template #locale="{ row }">
        <ElTag v-if="row.params?.locale">{{ row.params.locale }}</ElTag>
      </template>
    </Grid>
  </ColPage>
</template>
