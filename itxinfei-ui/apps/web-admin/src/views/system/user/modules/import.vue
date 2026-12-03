<script lang="ts" setup>
import type { UploadFile } from 'element-plus';

import { computed, ref } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { IconifyIcon } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElButton, ElCol, ElForm, ElFormItem, ElIcon, ElRow, ElSwitch, ElUpload } from 'element-plus';

import { downloadTemplate, importUser } from '#/api/system/user';
import { useMessage } from '#/composables/use-message';

const emit = defineEmits<{
  success: [];
}>();

const { message } = useMessage();

const isCover = ref(0);
const fileList = ref<UploadFile[]>([]);
const uploading = ref(false);

const hasFile = computed(() => fileList.value.length > 0);

const templateLoading = ref(false);
const handleDownloadTemplate = async () => {
  try {
    templateLoading.value = true;
    await downloadTemplate();
  } finally {
    templateLoading.value = false;
  }
};

const [Modal, modalApi] = useVbenModal({
  title: $t('system.user.importUser'),
  draggable: true,
  fullscreenButton: false,
  class: 'w-120',
  onOpenChange: (isOpen) => {
    if (!isOpen) {
      fileList.value = [];
      isCover.value = 0;
    }
  },
  onConfirm: async () => {
    if (fileList.value.length === 0) {
      message.warning($t('system.user.uploadFileEmpty'));
      return;
    }
    const rawFile = fileList.value[0]?.raw;
    if (!rawFile) {
      message.warning($t('system.user.uploadFileEmpty'));
      return;
    }
    try {
      uploading.value = true;
      await importUser(rawFile as File, isCover.value);
      message.success($t('ui.actionMessage.operationSuccess'));
      fileList.value = [];
      isCover.value = 0;
      modalApi.close();
      emit('success');
    } finally {
      uploading.value = false;
    }
  },
});
</script>
<template>
  <Modal :loading="uploading">
    <div class="px-4 py-2">
      <ElForm label-width="100px">
        <ElFormItem :label="$t('system.user.uploadFile')">
          <ElUpload
            v-model:file-list="fileList"
            :auto-upload="false"
            :limit="1"
            class="w-full"
            :class="{ 'upload-hidden': hasFile }"
            accept=".xls,.xlsx"
            drag>
            <ElIcon class="el-icon--upload">
              <IconifyIcon icon="ep:upload-filled" class="size-8" />
            </ElIcon>
            <div class="el-upload__text">
              {{ $t('common.uploadTip') }}
              <em>{{ $t('common.clickUpload') }}</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                {{ $t('system.user.uploadTip') }}
              </div>
            </template>
          </ElUpload>
        </ElFormItem>
        <ElRow>
          <ElCol :span="12">
            <ElFormItem :label="$t('common.importTemplate')">
              <ElButton type="primary" size="small" @click="handleDownloadTemplate" :loading="templateLoading">
                <IconifyIcon icon="ep:download" class="mr-1 size-4" />
                {{ $t('common.downloadTemplate') }}
              </ElButton>
            </ElFormItem>
          </ElCol>
          <ElCol :span="12">
            <ElFormItem :label="$t('system.user.isCover')">
              <ElSwitch v-model="isCover" :active-value="1" :inactive-value="0" />
            </ElFormItem>
          </ElCol>
        </ElRow>
      </ElForm>
    </div>
  </Modal>
</template>

<style scoped>
.upload-hidden :deep(.el-upload-dragger) {
  display: none !important;
}
</style>
