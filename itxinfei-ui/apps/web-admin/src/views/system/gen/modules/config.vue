<script lang="ts" setup>
import type { GenColumnRow, GenFileTreeNode, GenFormValues } from '../helper';

import type { VbenFormSchema } from '#/adapter/form';
import type { SystemGenApi } from '#/api/system/gen';

import { computed, ref } from 'vue';

import { useVbenDrawer } from '@vben/common-ui';
import { $te } from '@vben/locales';

import { ElAlert, ElButton, ElInput, ElOption, ElSelect, ElSwitch, ElTable, ElTableColumn, ElTree } from 'element-plus';

import { useVbenForm } from '#/adapter/form';
import { downloadGen, getGenConfig, getGenTableDetail, previewGen } from '#/api/system/gen';
import { getRoleTree } from '#/api/system/role';
import { useMessage } from '#/composables/use-message';
import { $t } from '#/locales';

import { buildFileTree, buildGenPayload, createGenDraft, normalizeWarnings } from '../helper';

interface ConfigDrawerData {
  tableComment?: string;
  tableName: string;
}

const QUERY_TYPE_OPTIONS = ['EQ', 'LIKE', 'GT', 'GE', 'LT', 'LE', 'BETWEEN', 'IN'];
const FORM_COMPONENT_OPTIONS = ['Input', 'InputNumber', 'Select', 'DatePicker', 'Switch', 'Textarea'];
const MENU_SQL_MODE_OPTIONS: Array<{ label: string; value: SystemGenApi.GenMenuSqlMode }> = [
  { label: $t('system.gen.menuSqlModeFull'), value: 'FULL' },
  { label: $t('system.gen.menuSqlModeMenuOnly'), value: 'MENU_ONLY' },
];

const { message } = useMessage();

const tableName = ref('');
const tableComment = ref('');
const genConfig = ref<SystemGenApi.GenConfig>({ modules: [] });
const columns = ref<GenColumnRow[]>([]);
const warnings = ref<SystemGenApi.GenWarning[]>([]);
const previewWarnings = ref<SystemGenApi.GenWarning[]>([]);
const preview = ref<null | SystemGenApi.GenPreview>(null);
const previewPayload = ref<null | SystemGenApi.GenConfigBO>(null);
const mode = ref<'config' | 'preview'>('config');
const activePath = ref('');
const downloading = ref(false);

const moduleOptions = computed(() =>
  (genConfig.value.modules ?? []).map((module) => ({
    label: module.name,
    value: module.name,
  })),
);

const fileTree = computed(() => buildFileTree(preview.value?.files ?? []));

const activeFile = computed(
  () => preview.value?.files?.find((file) => file.path === activePath.value) ?? preview.value?.files?.[0],
);

const displayedWarnings = computed(() => (mode.value === 'preview' ? previewWarnings.value : warnings.value));

const drawerTitle = computed(() =>
  tableName.value ? $t('system.gen.configureTitle', [tableName.value]) : $t('system.gen.configure'),
);

const schema = computed<VbenFormSchema[]>(() => [
  {
    component: 'Divider',
    componentProps: {
      contentPosition: 'left',
    },
    fieldName: 'basicDivider',
    formItemClass: 'col-span-2 md:col-span-2 pb-0',
    hideLabel: true,
    renderComponentContent() {
      return {
        default: () => $t('system.gen.basicInfo'),
      };
    },
  },
  {
    component: 'Select',
    componentProps: {
      class: 'w-full',
      clearable: true,
      options: moduleOptions.value,
      placeholder: $t('common.pleaseSelect', [$t('system.gen.moduleName')]),
    },
    fieldName: 'moduleName',
    label: $t('system.gen.moduleName'),
  },
  {
    component: 'Input',
    fieldName: 'className',
    label: $t('system.gen.className'),
  },
  {
    component: 'Input',
    fieldName: 'entityVar',
    label: $t('system.gen.entityVar'),
  },
  {
    component: 'Input',
    fieldName: 'menuName',
    label: $t('system.gen.menuName'),
  },
  {
    component: 'Input',
    fieldName: 'menuCode',
    label: $t('system.gen.menuCode'),
  },
  {
    component: 'Input',
    fieldName: 'parentMenuCode',
    label: $t('system.gen.parentMenuCode'),
  },
  {
    component: 'Input',
    fieldName: 'clientCode',
    label: $t('system.gen.clientCode'),
  },
  {
    component: 'IconPicker',
    componentProps: {
      prefix: 'carbon',
    },
    fieldName: 'icon',
    label: $t('system.gen.icon'),
  },
  {
    component: 'InputNumber',
    componentProps: {
      class: 'w-full',
      precision: 0,
    },
    fieldName: 'sort',
    label: $t('system.gen.sort'),
  },
  {
    component: 'Input',
    fieldName: 'author',
    label: $t('system.gen.author'),
  },
  {
    component: 'Divider',
    componentProps: {
      contentPosition: 'left',
    },
    fieldName: 'optionsDivider',
    formItemClass: 'col-span-2 md:col-span-2 pb-0',
    hideLabel: true,
    renderComponentContent() {
      return {
        default: () => $t('system.gen.options'),
      };
    },
  },
  {
    component: 'Switch',
    fieldName: 'tenant',
    label: $t('system.gen.tenant'),
  },
  {
    component: 'Switch',
    fieldName: 'logicDelete',
    label: $t('system.gen.logicDelete'),
  },
  {
    component: 'Switch',
    fieldName: 'enableSwitch',
    label: $t('system.gen.enableSwitch'),
  },
  {
    component: 'Select',
    componentProps: {
      class: 'w-full',
      options: MENU_SQL_MODE_OPTIONS,
    },
    fieldName: 'menuSqlMode',
    label: $t('system.gen.menuSqlMode'),
  },
  {
    component: 'Switch',
    componentProps: {
      disabled: !genConfig.value.dataScopeEnabled,
    },
    fieldName: 'dataScope',
    help: genConfig.value.dataScopeEnabled ? undefined : $t('system.gen.dataScopeDisabled'),
    label: $t('system.gen.dataScope'),
  },
  {
    component: 'ApiTreeSelect',
    componentProps: {
      api: getRoleTree,
      checkStrictly: true,
      childrenField: 'children',
      class: 'w-full',
      clearable: true,
      filterable: true,
      multiple: true,
      props: { children: 'children', label: 'name', value: 'id' },
      showCheckbox: true,
      valueKey: 'id',
    },
    fieldName: 'grantRoles',
    formItemClass: 'col-span-2 md:col-span-2',
    label: $t('system.gen.grantRoles'),
  },
  {
    component: 'Input',
    fieldName: 'grantTenantCode',
    label: $t('system.gen.grantTenantCode'),
  },
]);

const [Form, formApi] = useVbenForm({
  commonConfig: {
    colon: true,
    formItemClass: 'col-span-2 md:col-span-1',
  },
  schema: schema.value,
  showDefaultActions: false,
  wrapperClass: 'grid-cols-2 gap-x-4',
});

const [Drawer, drawerApi] = useVbenDrawer<ConfigDrawerData>({
  footer: true,
  onOpenChange: async (isOpen) => {
    if (!isOpen) {
      return;
    }
    const data = drawerApi.getData();
    tableName.value = data?.tableName ?? '';
    tableComment.value = data?.tableComment ?? '';
    warnings.value = [];
    previewWarnings.value = [];
    preview.value = null;
    previewPayload.value = null;
    columns.value = [];
    activePath.value = '';
    mode.value = 'config';

    drawerApi.lock();
    try {
      const [config, detail] = await Promise.all([
        getGenConfig().catch(() => null),
        getGenTableDetail(tableName.value).catch(() => null),
      ]);
      genConfig.value = config ?? { modules: [] };
      const draft = createGenDraft(detail ?? { tableName: tableName.value }, genConfig.value);
      columns.value = draft.columns;
      warnings.value = normalizeWarnings(detail?.warnings);
      formApi.updateSchema(schema.value);
      await formApi.setValues(draft.values);
    } finally {
      drawerApi.unlock();
    }
  },
  showCancelButton: false,
  showConfirmButton: false,
});

function warningTitle(warning: SystemGenApi.GenWarning) {
  const key = `system.gen.warnings.${warning.code}`;
  return $te(key) ? $t(key) : warning.code;
}

async function buildPayload(): Promise<null | SystemGenApi.GenConfigBO> {
  if (columns.value.length === 0) {
    message.warning($t('system.gen.noColumns'));
    return null;
  }
  const { valid } = await formApi.validate();
  if (!valid) {
    return null;
  }
  const values = await formApi.getValues<GenFormValues>();
  return buildGenPayload(tableName.value, values, columns.value);
}

async function onPreview() {
  const payload = await buildPayload();
  if (!payload) {
    return;
  }
  drawerApi.lock();
  try {
    const data = await previewGen(payload);
    previewPayload.value = payload;
    preview.value = {
      config: data?.config,
      files: data?.files ?? [],
      warnings: data?.warnings ?? [],
    };
    previewWarnings.value = normalizeWarnings(data?.warnings);
    activePath.value = data?.files?.[0]?.path ?? '';
    mode.value = 'preview';
  } finally {
    drawerApi.unlock();
  }
}

async function onDownload() {
  const payload = mode.value === 'preview' ? previewPayload.value : await buildPayload();
  if (!payload) {
    return;
  }
  downloading.value = true;
  try {
    await downloadGen(payload);
    message.success($t('system.gen.downloadSuccess'));
  } finally {
    downloading.value = false;
  }
}

function onBackToEdit() {
  mode.value = 'config';
}

function onTreeNodeClick(data: GenFileTreeNode) {
  if (!data.children?.length) {
    activePath.value = data.path;
  }
}
</script>
<template>
  <Drawer :title="drawerTitle" class="w-[70%] min-w-[900px]">
    <div class="flex flex-col gap-4">
      <div class="rounded border border-border bg-card px-3 py-2">
        <div class="flex items-center justify-between gap-2">
          <span class="font-mono text-sm font-medium">{{ tableName }}</span>
          <span v-if="tableComment" class="text-xs text-[var(--el-text-color-secondary)]">{{ tableComment }}</span>
        </div>
      </div>

      <div v-if="displayedWarnings.length > 0" class="flex flex-col gap-2">
        <ElAlert
          v-for="(warning, index) in displayedWarnings"
          :key="`${warning.code}-${index}`"
          :description="warning.message"
          :title="warningTitle(warning)"
          :closable="false"
          show-icon
          type="warning" />
      </div>

      <template v-if="mode === 'config'">
        <Form />
        <div>
          <div class="mb-2 flex items-center justify-between gap-2">
            <span class="text-sm font-medium">{{ $t('system.gen.columns') }}</span>
            <span class="text-xs text-[var(--el-text-color-secondary)]">
              {{ $t('system.gen.columnCount', [String(columns.length)]) }}
            </span>
          </div>
          <ElTable :data="columns" border max-height="360" row-key="columnName" size="small">
            <ElTableColumn :label="$t('system.gen.columnName')" fixed="left" prop="columnName" width="150" />
            <ElTableColumn :label="$t('system.gen.javaField')" width="150">
              <template #default="{ row }">
                <ElInput v-model="row.javaField" size="small" />
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.label')" width="150">
              <template #default="{ row }">
                <ElInput v-model="row.label" size="small" />
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.queryType')" width="130">
              <template #default="{ row }">
                <ElSelect v-model="row.queryType" allow-create class="w-full" clearable filterable size="small">
                  <ElOption v-for="item in QUERY_TYPE_OPTIONS" :key="item" :label="item" :value="item" />
                </ElSelect>
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.queryFlag')" align="center" width="80">
              <template #default="{ row }">
                <ElSwitch v-model="row.queryFlag" size="small" />
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.listFlag')" align="center" width="80">
              <template #default="{ row }">
                <ElSwitch v-model="row.listFlag" size="small" />
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.formFlag')" align="center" width="80">
              <template #default="{ row }">
                <ElSwitch v-model="row.formFlag" size="small" />
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.formComponent')" width="140">
              <template #default="{ row }">
                <ElSelect v-model="row.formComponent" class="w-full" clearable size="small">
                  <ElOption v-for="item in FORM_COMPONENT_OPTIONS" :key="item" :label="item" :value="item" />
                </ElSelect>
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.dictTypeCode')" width="150">
              <template #default="{ row }">
                <ElInput v-model="row.dictTypeCode" size="small" />
              </template>
            </ElTableColumn>
            <ElTableColumn :label="$t('system.gen.required')" align="center" width="80">
              <template #default="{ row }">
                <ElSwitch v-model="row.required" size="small" />
              </template>
            </ElTableColumn>
          </ElTable>
        </div>
      </template>

      <div v-else class="flex h-[60vh] min-h-[420px] gap-4">
        <div class="w-60 shrink-0 overflow-auto rounded border border-border bg-card p-2">
          <ElTree
            :current-node-key="activePath"
            :data="fileTree"
            :props="{ children: 'children', label: 'label' }"
            default-expand-all
            highlight-current
            node-key="path"
            @node-click="onTreeNodeClick" />
        </div>
        <div class="flex min-w-0 flex-1 flex-col">
          <div class="mb-2 flex items-center justify-between gap-2">
            <span class="truncate font-mono text-xs">{{ activeFile?.path || '-' }}</span>
            <span class="shrink-0 text-xs text-[var(--el-text-color-secondary)]">{{ activeFile?.language }}</span>
          </div>
          <pre
            class="min-h-0 flex-1 overflow-auto rounded border border-border bg-card p-3 font-mono text-xs leading-5"
            >{{ activeFile?.content || $t('system.gen.previewEmpty') }}</pre>
        </div>
      </div>
    </div>

    <template #footer>
      <template v-if="mode === 'config'">
        <ElButton @click="drawerApi.close()">{{ $t('common.cancel') }}</ElButton>
        <ElButton v-access:code="'SYSTEM_GEN_DOWNLOAD'" :loading="downloading" @click="onDownload">
          {{ $t('system.gen.download') }}
        </ElButton>
        <ElButton v-access:code="'SYSTEM_GEN_PREVIEW'" type="primary" @click="onPreview">
          {{ $t('system.gen.preview') }}
        </ElButton>
      </template>
      <template v-else>
        <ElButton @click="onBackToEdit">{{ $t('system.gen.backToEdit') }}</ElButton>
        <ElButton v-access:code="'SYSTEM_GEN_DOWNLOAD'" :loading="downloading" type="primary" @click="onDownload">
          {{ $t('system.gen.download') }}
        </ElButton>
      </template>
    </template>
  </Drawer>
</template>
