<script lang="ts" setup>
import type { TreeInstance } from 'element-plus';

import type { SystemCityApi } from '#/api/system/city';

import { onMounted, reactive, ref, watch } from 'vue';

import { ColPage, confirm } from '@vben/common-ui';
import { IconifyIcon, Plus } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElInput, ElTree } from 'element-plus';

import { deleteCity, getCityDetail, getCityLazyTree } from '#/api/system/city';
import { useMessage } from '#/composables/use-message';

import { calcCodeConfig } from './data';
import FormComponent from './modules/form.vue';

const { message } = useMessage();

// 树相关
const treeRef = ref<TreeInstance>();
const treeData = ref<SystemCityApi.CityTreeNode[]>([]);
const treeLoading = ref(false);
const formLoading = ref(false);

const currentNode = ref<null | SystemCityApi.CityTreeNode>(null);
const filterText = ref('');

watch(filterText, (val: string) => {
  treeRef.value?.filter(val);
});

// 稳定引用：树节点过滤方法（避免模板内联函数导致每次渲染创建新引用）
const filterNodeMethod = (value: string, data: any) => {
  if (!value) {
    return true;
  }
  return data.name?.includes(value);
};

// 稳定引用：树组件 props 配置
const treeProps = {
  label: 'name',
  children: 'children',
  isLeaf: 'leaf',
};

// 表单相关
const formRef = ref<InstanceType<typeof FormComponent>>();
const currentData = ref<
  SystemCityApi.CityForm & {
    addChild?: boolean;
    codePart?: string;
    completeCode?: string;
  }
>({
  code: '',
  name: '',
  fullname: '',
  countryCode: 'CHN',
});
const codeConfig = ref({ append: '0000000000', length: 2, prepend: '' });

// 加载顶级节点
async function loadTopNodes() {
  treeLoading.value = true;
  try {
    const data = await getCityLazyTree({ pcode: '-1' });
    treeData.value = (data ?? []).map((item) => ({
      ...item,
      leaf: !item.hasChildren,
    }));
  } finally {
    treeLoading.value = false;
  }
}

// 懒加载子节点
async function loadNode(node: any, resolve: (data: any[]) => void) {
  if (node.level === 0) {
    // 顶级节点已经在 loadTopNodes 中加载，调用 resolve 关闭加载状态
    return resolve([]);
  }

  const pcode = node.data?.id || '-1';
  try {
    const data = await getCityLazyTree({ pcode });
    resolve(
      (data ?? []).map((item) => ({
        ...item,
        leaf: !item.hasChildren,
      })),
    );
  } catch {
    resolve([]);
  }
}

// 树节点点击
async function onNodeClick(data: SystemCityApi.CityTreeNode) {
  currentNode.value = data;
  formLoading.value = true;

  try {
    const detail = await getCityDetail(data.key);
    if (detail) {
      // 根据层级计算编码配置
      const config = calcCodeConfig(detail.rankd || 1, detail.code);
      codeConfig.value = config;

      // 设置表单数据
      currentData.value = {
        ...detail,
        completeCode: detail.code, // 保存完整编码
        codePart: detail.code.slice(config.prepend.length, config.prepend.length + config.length), // 只显示需要编辑的部分
      };

      formRef.value?.setValues({
        ...currentData.value,
      });
    }
  } finally {
    formLoading.value = false;
  }
}

// 新增顶级
function onAddTop() {
  currentNode.value = null;
  currentData.value = {
    code: '',
    name: '',
    fullname: '',
    countryCode: 'CHN',
    rankd: 1,
    pcode: '-1',
  } as SystemCityApi.CityForm & { addChild?: boolean; completeCode?: string };
  codeConfig.value = { append: '0000000000', length: 2, prepend: '' };

  // 重置表单
  formRef.value?.resetForm();
  formRef.value?.setValues({
    countryCode: 'CHN',
    rankd: 1,
    pname: '',
  });
}

// 新增下级
function onAddChildren() {
  if (!currentNode.value) {
    message.warning($t('system.city.selectWarning'));
    return;
  }

  const parentRankd = currentData.value.rankd || 1;
  // 使用父节点的全称作为下级节点的 pname
  const parentName = currentData.value.fullname || currentData.value.name || '';
  currentData.value.addChild = true;

  // 计算下级的编码配置
  codeConfig.value = calcCodeConfig(parentRankd + 1, currentData.value.completeCode || '');

  // 重置表单
  formRef.value?.resetForm();
  formRef.value?.setValues({
    countryCode: 'CHN',
    rankd: parentRankd > 5 ? undefined : parentRankd + 1,
    pname: parentName,
  });
}

// 删除
async function onDelete() {
  if (!currentNode.value) {
    message.warning($t('system.city.selectWarning'));
    return;
  }

  await confirm({
    content: $t('system.city.deleteConfirm', [currentNode.value.name]),
    icon: 'warning',
    beforeClose: async ({ isConfirm }) => {
      if (isConfirm) {
        await deleteCity(currentNode.value!.key);
        formRef.value?.resetForm();

        message.success($t('ui.actionMessage.deleteSuccess'));
        const targetNode = treeRef.value?.getNode(currentNode.value!.key);
        currentNode.value = null;
        currentData.value = {
          countryCode: 'CHN',
          pcode: '-1',
          code: '',
        } as SystemCityApi.CityForm & {
          addChild?: boolean;
          completeCode?: string;
        };
        const parentNode = targetNode?.parent;
        // noinspection TypeScriptUnresolvedVariable
        if (parentNode && parentNode.key) {
          // noinspection TypeScriptUnresolvedVariable
          parentNode.loaded = false;
          // noinspection TypeScriptUnresolvedFunction
          (parentNode as any).loadData?.(() => {});
        } else {
          await loadTopNodes();
        }
      }
    },
  });
}

/**
 * 保存成功后的回调 - 使用API重新获取数据进行更新
 */
async function onSaveSuccess() {
  if (!currentNode.value) {
    await loadTopNodes();
    return;
  }

  const targetNode = treeRef.value?.getNode(currentNode.value.key);
  if (!targetNode) {
    await loadTopNodes();
    return;
  }
  if (currentData.value.addChild) {
    if (targetNode.isLeaf) {
      const parentNode = targetNode.parent;
      // noinspection TypeScriptUnresolvedVariable
      if (parentNode && parentNode.key) {
        // noinspection TypeScriptUnresolvedVariable
        parentNode.loaded = false;
        // noinspection TypeScriptUnresolvedFunction
        (parentNode as any).loadData?.(() => {});
      } else {
        await loadTopNodes();
      }
    } else if (targetNode.loaded) {
      targetNode.loaded = false;
      (targetNode as any).loadData?.(() => {});
    }
  } else {
    const parentNode = targetNode.parent;
    // noinspection TypeScriptUnresolvedVariable
    if (parentNode && parentNode.key) {
      // noinspection TypeScriptUnresolvedVariable
      parentNode.loaded = false;
      // noinspection TypeScriptUnresolvedFunction
      (parentNode as any).loadData?.(() => {});
    } else {
      await loadTopNodes();
    }
  }
}

// 初始化加载（在 onMounted 中执行，避免与组件初始渲染周期冲突）
onMounted(() => {
  loadTopNodes();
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
    <!-- 左侧行政区划树 -->
    <template #left>
      <div
        v-loading="treeLoading"
        class="h-full overflow-auto mr-2 rounded-(--radius) border border-border bg-card p-2">
        <ElInput v-model="filterText" class="w-full mb-2" :placeholder="$t('common.searchPlaceholder')" clearable />
        <ElTree
          ref="treeRef"
          :data="treeData"
          :props="treeProps"
          node-key="key"
          highlight-current
          :expand-on-click-node="false"
          :filter-node-method="filterNodeMethod"
          lazy
          :load="loadNode"
          @node-click="onNodeClick" />
      </div>
    </template>

    <!-- 右侧表单 -->
    <div class="h-full flex flex-col">
      <!-- 工具栏 -->
      <div class="flex gap-2 mb-4">
        <ElButton v-access:code="'SYSTEM_CITY_SAVE'" type="primary" @click="onAddTop">
          <Plus class="size-5" />
          {{ $t('system.city.addTop') }}
        </ElButton>
        <ElButton
          v-access:code="'SYSTEM_CITY_SAVE'"
          v-if="currentNode && !currentData.addChild"
          type="primary"
          @click="onAddChildren">
          <Plus class="size-5" />
          {{ $t('system.city.addChildren') }}
        </ElButton>
        <ElButton v-access:code="'SYSTEM_CITY_DELETE'" v-if="currentNode" type="danger" @click="onDelete">
          <IconifyIcon icon="ep:delete" class="size-5" />
          {{ $t('system.city.delete') }}
        </ElButton>
      </div>

      <!-- 表单区域 -->
      <div class="flex-1 overflow-hidden rounded-(--radius) border border-border bg-card">
        <FormComponent
          v-loading="formLoading"
          ref="formRef"
          :current-data="currentData"
          :code-config="codeConfig"
          @success="onSaveSuccess" />
      </div>
    </div>
  </ColPage>
</template>
