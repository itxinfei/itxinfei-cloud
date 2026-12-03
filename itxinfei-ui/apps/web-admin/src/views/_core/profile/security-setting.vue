<script setup lang="ts">
import { computed, reactive, ref } from 'vue';

import { $t } from '@vben/locales';
import { useUserStore } from '@vben/stores';

import { ElButton, ElDialog, ElForm, ElFormItem, ElInput } from 'element-plus';

import { getCaptchaEmail, getCaptchaPhone } from '#/api/core/auth';
import { getUserInfoApi, updateEmailApi, updatePhoneApi } from '#/api/core/user';
import { getFileUrl } from '#/api/resource/file';
import { useMessage } from '#/composables/use-message';

const userStore = useUserStore();
const { message } = useMessage();

// ---- phone dialog ----
const phoneDialogVisible = ref(false);
const phoneForm = reactive({ phone: '', phoneCode: '' });
const phoneSending = ref(false);
const phoneCountdown = ref(0);
let phoneTimer: null | ReturnType<typeof setInterval> = null;
const phoneSubmitting = ref(false);

function openPhoneDialog() {
  phoneForm.phone = '';
  phoneForm.phoneCode = '';
  phoneCountdown.value = 0;
  phoneDialogVisible.value = true;
}

async function handleSendPhoneCode() {
  if (!phoneForm.phone) {
    message.warning($t('common.enterPhone'));
    return;
  }
  if (!/^1[3-9]\d{9}$/.test(phoneForm.phone)) {
    message.warning($t('common.phoneFormatError'));
    return;
  }
  phoneSending.value = true;
  try {
    await getCaptchaPhone(phoneForm.phone);
    message.success($t('common.captchaSent'));
    phoneCountdown.value = 60;
    phoneTimer = setInterval(() => {
      phoneCountdown.value--;
      if (phoneCountdown.value <= 0 && phoneTimer) {
        clearInterval(phoneTimer);
        phoneTimer = null;
      }
    }, 1000);
  } finally {
    phoneSending.value = false;
  }
}

async function handlePhoneSubmit() {
  if (!phoneForm.phone) {
    message.warning($t('common.enterPhone'));
    return;
  }
  if (!/^1[3-9]\d{9}$/.test(phoneForm.phone)) {
    message.warning($t('common.phoneFormatError'));
    return;
  }
  if (!phoneForm.phoneCode) {
    message.warning($t('common.enterCaptcha'));
    return;
  }
  phoneSubmitting.value = true;
  try {
    await updatePhoneApi({
      phone: phoneForm.phone,
      phoneCode: phoneForm.phoneCode,
    });
    message.success($t('common.phoneUpdateSuccess'));
    phoneDialogVisible.value = false;
    // refresh userInfo
    const userInfo = await getUserInfoApi();
    if (userInfo.avatar) {
      userInfo.avatar = await getFileUrl(userInfo.avatar);
    }
    userStore.setUserInfo(userInfo);
  } finally {
    phoneSubmitting.value = false;
  }
}

// ---- email dialog ----
const emailDialogVisible = ref(false);
const emailForm = reactive({ email: '', emailCode: '', msgId: '' });
const emailSending = ref(false);
const emailCountdown = ref(0);
let emailTimer: null | ReturnType<typeof setInterval> = null;
const emailSubmitting = ref(false);

function openEmailDialog() {
  emailForm.email = '';
  emailForm.emailCode = '';
  emailForm.msgId = '';
  emailCountdown.value = 0;
  emailDialogVisible.value = true;
}

async function handleSendEmailCode() {
  if (!emailForm.email) {
    message.warning($t('common.enterEmail'));
    return;
  }
  const emailRegex = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]{2,3}){1,2}$/;
  if (!emailRegex.test(emailForm.email)) {
    message.warning($t('common.emailFormatError'));
    return;
  }
  emailSending.value = true;
  try {
    const msgId = await getCaptchaEmail(emailForm.email);
    if (msgId) {
      emailForm.msgId = msgId as unknown as string;
    }
    message.success($t('common.captchaSent'));
    emailCountdown.value = 60;
    emailTimer = setInterval(() => {
      emailCountdown.value--;
      if (emailCountdown.value <= 0 && emailTimer) {
        clearInterval(emailTimer);
        emailTimer = null;
      }
    }, 1000);
  } finally {
    emailSending.value = false;
  }
}

async function handleEmailSubmit() {
  if (!emailForm.email) {
    message.warning($t('common.enterEmail'));
    return;
  }
  const emailRegex = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]{2,3}){1,2}$/;
  if (!emailRegex.test(emailForm.email)) {
    message.warning($t('common.emailFormatError'));
    return;
  }
  if (!emailForm.emailCode) {
    message.warning($t('common.enterCaptcha'));
    return;
  }
  emailSubmitting.value = true;
  try {
    await updateEmailApi({
      email: emailForm.email,
      msgId: emailForm.msgId,
      emailCode: emailForm.emailCode,
    });
    message.success($t('common.emailUpdateSuccess'));
    emailDialogVisible.value = false;
    // refresh userInfo
    const userInfo = await getUserInfoApi();
    if (userInfo.avatar) {
      userInfo.avatar = await getFileUrl(userInfo.avatar);
    }
    userStore.setUserInfo(userInfo);
  } finally {
    emailSubmitting.value = false;
  }
}

// ---- computed display ----
const phoneDescription = computed(() => {
  const phone = userStore.userInfo?.phone;
  return phone ? $t('common.boundPhone', [phone]) : $t('common.unboundPhone');
});

const emailDescription = computed(() => {
  const email = userStore.userInfo?.email;
  return email ? $t('common.boundEmail', [email]) : $t('common.unboundEmail');
});

const phoneCaptchaBtnText = computed(() => {
  return phoneCountdown.value > 0 ? $t('common.captchaCountdown', [phoneCountdown.value]) : $t('common.getCaptcha');
});

const emailCaptchaBtnText = computed(() => {
  return emailCountdown.value > 0 ? $t('common.captchaCountdown', [emailCountdown.value]) : $t('common.getCaptcha');
});
</script>

<template>
  <div class="space-y-8">
    <div class="space-y-4">
      <!-- phone row -->
      <div class="flex flex-row items-center justify-between rounded-lg border p-4">
        <div class="space-y-0.5">
          <div class="space-y-0.5">
            <label class="text-base leading-none font-medium">
              {{ $t('common.bindPhone') }}
            </label>
            <p class="text-muted-foreground text-sm">
              {{ phoneDescription }}
            </p>
          </div>
        </div>
        <ElButton @click="openPhoneDialog">
          {{ $t('common.modify') }}
        </ElButton>
      </div>

      <!-- email row -->
      <div class="flex flex-row items-center justify-between rounded-lg border p-4">
        <div class="space-y-0.5">
          <label class="text-base leading-none font-medium">
            {{ $t('common.bindEmail') }}
          </label>
          <p class="text-muted-foreground text-sm">
            {{ emailDescription }}
          </p>
        </div>
        <ElButton @click="openEmailDialog">
          {{ $t('common.modify') }}
        </ElButton>
      </div>
    </div>

    <!-- phone dialog -->
    <ElDialog v-model="phoneDialogVisible" :title="$t('common.modifyPhone')" width="420px" destroy-on-close>
      <ElForm label-width="80px">
        <ElFormItem :label="$t('common.phone')">
          <ElInput v-model="phoneForm.phone" :placeholder="$t('common.enterPhone')" maxlength="11" />
        </ElFormItem>
        <ElFormItem :label="$t('common.captcha')">
          <div class="flex w-full gap-2">
            <ElInput v-model="phoneForm.phoneCode" :placeholder="$t('common.enterCaptcha')" />
            <ElButton
              type="primary"
              :disabled="phoneCountdown > 0"
              :loading="phoneSending"
              @click="handleSendPhoneCode">
              {{ phoneCaptchaBtnText }}
            </ElButton>
          </div>
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="phoneDialogVisible = false">
          {{ $t('common.cancel') }}
        </ElButton>
        <ElButton type="primary" :loading="phoneSubmitting" @click="handlePhoneSubmit">
          {{ $t('common.confirm') }}
        </ElButton>
      </template>
    </ElDialog>

    <!-- email dialog -->
    <ElDialog v-model="emailDialogVisible" :title="$t('common.modifyEmail')" width="420px" destroy-on-close>
      <ElForm label-width="80px">
        <ElFormItem :label="$t('common.email')">
          <ElInput v-model="emailForm.email" :placeholder="$t('common.enterEmail')" />
        </ElFormItem>
        <ElFormItem :label="$t('common.captcha')">
          <div class="flex w-full gap-2">
            <ElInput v-model="emailForm.emailCode" :placeholder="$t('common.enterCaptcha')" />
            <ElButton
              type="primary"
              :disabled="emailCountdown > 0"
              :loading="emailSending"
              @click="handleSendEmailCode">
              {{ emailCaptchaBtnText }}
            </ElButton>
          </div>
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="emailDialogVisible = false">
          {{ $t('common.cancel') }}
        </ElButton>
        <ElButton type="primary" :loading="emailSubmitting" @click="handleEmailSubmit">
          {{ $t('common.confirm') }}
        </ElButton>
      </template>
    </ElDialog>
  </div>
</template>
