<script setup lang="ts">
import type { VbenFormSchema } from '#/adapter/form';

import { computed, onMounted, ref } from 'vue';

import { ProfileBaseSetting } from '@vben/common-ui';
import { useUserStore } from '@vben/stores';

import { z } from '#/adapter/form';
import { getUserInfoApi, updateUserInfoApi } from '#/api/core';
import { getFileUrl, uploadFile } from '#/api/resource/file';
import { getDict } from '#/api/system/dict';
import { useMessage } from '#/composables/use-message';
import { $t } from '#/locales';

import AvatarUpload from './avatar-upload.vue';

const userStore = useUserStore();
const { message } = useMessage();
const profileBaseSettingRef = ref();
/** 本地选中的待上传头像文件 */
const pendingAvatarFile = ref<File | null>(null);

const formSchema = computed((): VbenFormSchema[] => {
  return [
    {
      component: AvatarUpload,
      fieldName: 'avatar',
      componentProps: {
        onPendingFileChange: (file: File | null) => {
          pendingAvatarFile.value = file;
        },
      },
      label: $t('system.user.avatar'),
      formItemClass: 'col-span-2 md:col-span-2',
      rules: 'required',
    },
    {
      component: 'Input',
      fieldName: 'nickName',
      componentProps: {
        class: 'w-full',
        placeholder: $t('common.pleaseEnter', [$t('system.user.nick')]),
      },
      label: $t('system.user.nick'),
      rules: 'required',
    },
    {
      component: 'Input',
      fieldName: 'username',
      componentProps: {
        class: 'w-full',
        placeholder: $t('common.pleaseEnter', [$t('system.user.realName')]),
      },
      label: $t('system.user.realName'),
    },
    {
      component: 'ApiRadioGroup',
      componentProps: {
        isButton: true,
        api: getDict,
        params: { dictTypeCode: 'XBIE' },
      },
      fieldName: 'sex',
      label: $t('system.user.sex'),
    },
    {
      component: 'DatePicker',
      componentProps: {
        class: 'w-full',
        type: 'date',
        format: 'YYYY-MM-DD',
        valueFormat: 'YYYY-MM-DD',
        placeholder: $t('common.pleaseSelect', [$t('system.user.birthday')]),
      },
      fieldName: 'birthday',
      label: $t('system.user.birthday'),
    },
    {
      component: 'ApiSelect',
      componentProps: {
        class: 'w-full',
        api: getDict,
        params: { dictTypeCode: 'ID_TYPE' },
        afterFetch: (data: any[]) => {
          return Array.isArray(data)
            ? data.map((item: any) => ({
                label: item.label ?? item.name,
                value: Number(item.value ?? item.code),
              }))
            : [];
        },
        clearable: true,
      },
      fieldName: 'idType',
      label: $t('system.user.idType'),
    },
    {
      component: 'Input',
      fieldName: 'idNo',
      label: $t('system.user.idNo'),
    },
    {
      component: 'Input',
      fieldName: 'email',
      label: $t('system.user.email'),
      rules: z
        .string()
        .regex(/^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/, $t('system.user.emailRule'))
        .optional()
        .or(z.literal('')),
    },
    {
      component: 'Input',
      fieldName: 'postCode',
      label: $t('system.user.postCode'),
    },
    {
      component: 'Input',
      fieldName: 'address',
      componentProps: {
        class: 'w-full',
        type: 'textarea',
        rows: 4,
      },
      label: $t('system.user.address'),
      formItemClass: 'col-span-2 md:col-span-2',
    },
  ];
});

const handleSubmit = async (values: any) => {
  // 如果有本地选中的待上传头像文件，先上传获取文件ID
  if (pendingAvatarFile.value) {
    const res = await uploadFile({
      file: pendingAvatarFile.value,
      storageType: 'SERVER',
    });
    let fileId = '';
    if (res && typeof res === 'object' && (res as any).id) {
      fileId = (res as any).id;
    } else if (res && typeof res === 'string') {
      fileId = res;
    }
    if (fileId) {
      values.avatar = fileId;
    }
    pendingAvatarFile.value = null;
  }
  await updateUserInfoApi(values);
  const userInfo = await getUserInfoApi();

  userInfo.avatar = await getFileUrl(userInfo.avatar);
  userStore.setUserInfo(userInfo);
  // 将表单头像字段同步为新的图片 URL，防止残留 __pending_upload__ 占位值
  profileBaseSettingRef.value.getFormApi().setFieldValue('avatar', userInfo.avatar);
  message.success($t('ui.actionMessage.operationSuccess'));
};

onMounted(async () => {
  profileBaseSettingRef.value.getFormApi().setValues(userStore.userInfo);
});
</script>
<template>
  <ProfileBaseSetting
    ref="profileBaseSettingRef"
    @submit="handleSubmit"
    :form-schema="formSchema"
    wrapper-class="grid-cols-1 md:grid-cols-2" />
</template>
