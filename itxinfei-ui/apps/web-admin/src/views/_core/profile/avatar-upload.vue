<script lang="ts" setup>
import { onBeforeUnmount, ref, watch } from 'vue';

import { IconifyIcon } from '@vben/icons';
import { $t } from '@vben/locales';

import { ElImage, ElUpload } from 'element-plus';

import { useMessage } from '#/composables/use-message';

const props = defineProps<{
  modelValue?: string;
  /** 当用户本地选择/清除文件时回调，通知父组件暂存待上传文件 */
  onPendingFileChange?: (file: File | null) => void;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: string];
}>();

const { message } = useMessage();

/** 允许的图片格式 */
const ACCEPT_TYPES = new Set(['image/gif', 'image/jpeg', 'image/png']);
/** 最大文件大小 2MB */
const MAX_SIZE = 2 * 1024 * 1024;

/** 实际用于 ElImage :src 的 URL（服务端链接或本地 ObjectURL） */
const displayUrl = ref('');
/** 本地选中的待上传文件 */
const pendingFile = ref<File | null>(null);
/** 标记本地选文件触发的 modelValue 更新，防止 watch 误覆盖本地预览 */
let isLocalSelection = false;
/** 标记当前 displayUrl 是否为本地 ObjectURL，仅对 ObjectURL 执行 revoke */
let isObjectUrl = false;

/** 释放旧的 ObjectURL，防止内存泄漏 */
function revokeDisplayUrl() {
  if (displayUrl.value && isObjectUrl) {
    URL.revokeObjectURL(displayUrl.value);
  }
  displayUrl.value = '';
  isObjectUrl = false;
}

/**
 * 监听 modelValue（图片URL）变化，直接用于显示。
 * modelValue 变化说明父组件重新设值（如初始加载或提交后刷新），
 * 此时清除本地待上传状态，以服务端数据为准。
 */
watch(
  () => props.modelValue,
  (newVal) => {
    // 本地选文件触发的临时值更新，跳过
    if (isLocalSelection) {
      isLocalSelection = false;
      return;
    }
    pendingFile.value = null;
    revokeDisplayUrl();
    if (newVal) {
      // modelValue 现在是可直接访问的图片 URL
      displayUrl.value = newVal;
      isObjectUrl = false;
    }
  },
  { immediate: true },
);

/** 组件卸载时释放 ObjectURL */
onBeforeUnmount(() => {
  revokeDisplayUrl();
});

/**
 * 选择文件后的校验 + 本地预览。
 * 始终返回 false 阻止 ElUpload 自动上传，
 * 实际上传延迟到用户点击"更新用户信息"时由父组件执行。
 */
function beforeUpload(rawFile: File) {
  if (!ACCEPT_TYPES.has(rawFile.type)) {
    message.warning($t('system.user.avatarFormatError'));
    return false;
  }
  if (rawFile.size > MAX_SIZE) {
    message.warning($t('system.user.avatarSizeError'));
    return false;
  }
  // 仅本地预览，不调用上传接口
  pendingFile.value = rawFile;
  revokeDisplayUrl();
  displayUrl.value = URL.createObjectURL(rawFile);
  isObjectUrl = true;
  props.onPendingFileChange?.(rawFile);
  // 更新 modelValue 使表单校验通过，同时标记跳过 watch 中的覆盖逻辑
  isLocalSelection = true;
  emit('update:modelValue', '__pending_upload__');
  return false;
}

/** 清除头像 */
function handleClear() {
  pendingFile.value = null;
  revokeDisplayUrl();
  props.onPendingFileChange?.(null);
  emit('update:modelValue', '');
}
</script>

<template>
  <div class="avatar-upload-wrapper">
    <ElUpload
      class="avatar-uploader"
      :show-file-list="false"
      :before-upload="beforeUpload"
      accept=".jpg,.jpeg,.png,.gif">
      <div class="avatar-container">
        <!-- 有头像时展示 -->
        <ElImage v-if="displayUrl" :src="displayUrl" fit="cover" class="avatar-image" />
        <!-- 无头像时展示占位 -->
        <div v-else class="avatar-placeholder">
          <IconifyIcon icon="ep:plus" class="size-8 text-gray-400" />
        </div>

        <!-- hover 遮罩 -->
        <div class="avatar-overlay">
          <IconifyIcon icon="ep:camera" class="size-6 text-white" />
          <span class="mt-1 text-xs text-white">
            {{ $t('system.user.avatarUploadTip') }}
          </span>
        </div>
      </div>
    </ElUpload>

    <!-- 清除按钮 -->
    <button
      v-if="displayUrl"
      type="button"
      class="avatar-clear-btn mt-2"
      :title="$t('common.clear')"
      @click.stop="handleClear">
      <IconifyIcon icon="ep:close" class="size-3.5" />
    </button>
  </div>
</template>

<style scoped>
.avatar-upload-wrapper {
  position: relative;
  display: inline-block;
  width: 100px;
  height: 100px;
}

.avatar-upload-wrapper :deep(.el-upload) {
  width: 100%;
  height: 100%;
}

.avatar-container {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100px;
  height: 100px;
  overflow: hidden;
  cursor: pointer;
  border: 1px dashed #d9d9d9;
  border-radius: 8px;
  transition: border-color 0.3s;
}

.avatar-container:hover {
  border-color: var(--el-color-primary, #409eff);
}

.avatar-image {
  width: 100%;
  height: 100%;
}

.avatar-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background-color: #fafafa;
}

.avatar-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: rgb(0 0 0 / 40%);
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.avatar-clear-btn {
  position: absolute;
  top: -6px;
  right: -6px;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  color: #fff;
  cursor: pointer;
  background-color: rgb(0 0 0 / 50%);
  border: none;
  border-radius: 50%;
  transition: background-color 0.3s;
}

.avatar-clear-btn:hover {
  background-color: var(--el-color-danger, #f56c6c);
}
</style>
