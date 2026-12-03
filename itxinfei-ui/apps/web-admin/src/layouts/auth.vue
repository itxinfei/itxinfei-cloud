<script lang="ts" setup>
import { computed, ref } from 'vue';

import { AuthPageLayout } from '@vben/layouts';
import { preferences } from '@vben/preferences';

import { $t } from '#/locales';
import { getTenantConfig } from '#/utils/tenant';

const appName = computed(() => preferences.app.name);
const logo = computed(() => preferences.logo.source);
const logoDark = computed(() => preferences.logo.sourceDark);
const slogan = computed(() => preferences.logo.slogan);

// 租户配置
const tenantConfig = ref<any | null>(null);
const configLoaded = ref(false);

// 初始化系统配置
async function initConfig() {
  try {
    tenantConfig.value = await getTenantConfig(window.location.host);
  } catch (error) {
    console.error('Failed to load system config:', error);
  } finally {
    configLoaded.value = true;
  }
}

// 在组件加载时初始化配置
initConfig();
</script>

<template>
  <AuthPageLayout
    v-if="configLoaded"
    :copyright="true"
    :app-name="tenantConfig?.title ?? appName"
    :logo="tenantConfig?.config?.logo ?? logo"
    :logo-dark="tenantConfig?.config?.logoDark ?? logoDark"
    :slogan-image="tenantConfig?.config?.slogan ?? slogan"
    :toolbar="tenantConfig?.config?.toolbar?.length !== 0"
    :toolbar-list="tenantConfig?.config?.toolbar ?? ['color', 'language', 'layout', 'theme']"
    :page-title="tenantConfig?.config?.pageTitle ?? $t('authentication.pageTitle')"
    :page-description="tenantConfig?.config?.pageDesc ?? $t('authentication.pageDesc')">
    <!-- 自定义工具栏 -->
    <!-- <template #toolbar></template> -->
  </AuthPageLayout>
</template>
