import { defineOverridesPreferences, preferences, updatePreferences } from '@vben/preferences';

/**
 * @description 项目配置文件
 * 只需要覆盖项目中的一部分配置，不需要的配置不用覆盖，会自动使用默认配置
 * !!! 更改配置后请清空缓存，否则可能不生效
 */
export const overridesPreferences = defineOverridesPreferences({
  // overrides
  app: {
    // 登录模式
    loginExpiredMode: 'modal',
    dynamicTitle: true,
    /** 是否显示偏好设置 */
    enablePreferences: true,
    /** 是否显示复制偏好设置按钮 */
    enableCopyPreferences: false,
    /** 默认首页路径 */
    defaultHomePath: '/analytics',
    name: import.meta.env.VITE_APP_TITLE,
    /* 是否显示水印 */
    watermark: true,
    /* 水印内容 */
    watermarkContent: import.meta.env.VITE_APP_TITLE,
    client: {
      code: import.meta.env.VITE_APP_CLIENT_CODE,
      secret: import.meta.env.VITE_APP_CLIENT_SECRET,
    },
    accessMode: 'mixed',
    /* 默认头像走本地资源，避免依赖 unpkg 外链（国内网络加载失败） */
    defaultAvatar: `${import.meta.env.BASE_URL}avatar-it.svg`,
  },
  logo: {
    source: `${import.meta.env.BASE_URL}logo.png`,
    sourceDark: `${import.meta.env.BASE_URL}logo-dark.png`,
    slogan: '',
  },
  footer: {
    enable: true,
    fixed: false,
  },
  /** 版权信息 */
  copyright: {
    /** 版权公司名 */
    companyName: 'Itxinfei',
    /** 版权公司名链接 */
    companySiteLink: '',
    /** 版权日期 */
    date: new Date().getFullYear().toString(),
    /** 版权是否可见 */
    enable: true,
    /** 备案号 */
    icp: '',
    /** 备案号链接 */
    icpLink: '',
    /** 设置面板是否显示*/
    settingShow: true,
  },
  /** 是否显示logo */
  // logo: {
  //   enable: true,
  //   fit: 'cover',
  //   source: '/logo.png',
  //   sourceDark: '/logo-dark.png',
  // },
});

/**
 * 应用租户配置覆盖默认的 logo、应用名称等偏好设置
 */
export async function applyTenantPreferences() {
  let tenantConfig: any | null = null;
  try {
    // 必须使用动态 import：`#/utils/tenant` 会级联触发 `#/api/core` → `#/api/request`，
    const { getTenantConfig } = await import('#/utils/tenant');
    tenantConfig = await getTenantConfig(window.location.host);
  } catch (error) {
    console.error('Failed to load tenant config:', error);
  }

  // 未获取到有效的租户配置时，保持默认的全局 preferences 配置不变
  if (!tenantConfig) {
    return;
  }

  // 仅从租户配置中取用需要的字段，若未提供则回退到当前默认全局 preferences 的值
  const appName = tenantConfig.title ?? preferences.app.name;
  const logo = tenantConfig.config?.logo ?? preferences.logo.source;
  const logoDark = tenantConfig.config?.logoDark ?? preferences.logo.sourceDark;
  const slogan = tenantConfig.config?.slogan ?? preferences.logo.slogan;

  // 采用局部字段更新，避免全量覆盖：
  updatePreferences({
    app: {
      ...preferences.app,
      name: appName,
    },
    logo: {
      ...preferences.logo,
      source: logo,
      sourceDark: logoDark,
      slogan,
    },
  });
}
