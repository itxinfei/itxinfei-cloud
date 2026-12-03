import { GlobalComponents } from 'vue';

/* prettier-ignore */
declare module 'vue' {
  export interface GlobalComponents {
    ElBadge: typeof import('element-plus/es')['ElBadge']
    ElButton: typeof import('element-plus/es')['ElButton']
    ElCol: typeof import('element-plus/es')['ElCol']
    ElContainer: typeof import('element-plus/es')['ElContainer']
    ElForm: typeof import('element-plus/es')['ElForm']
    ElFormItem: typeof import('element-plus/es')['ElFormItem']
    ElIcon: typeof import('element-plus/es')['ElIcon']
    ElInput: typeof import('element-plus/es')['ElInput']
    ElLink: typeof import('element-plus/es')['ElLink']
    ElPopover: typeof import('element-plus/es')['ElPopover']
    ElRow: typeof import('element-plus/es')['ElRow']
    ElSwitch: typeof import('element-plus/es')['ElSwitch']
    ElTable: typeof import('element-plus/es')['ElTable']
    ElTableColumn: typeof import('element-plus/es')['ElTableColumn']
    ElTag: typeof import('element-plus/es')['ElTag']
    ElTooltip: typeof import('element-plus/es')['ElTooltip']
    ElUpload: typeof import('element-plus/es')['ElUpload']
    RouterLink: typeof import('vue-router')['RouterLink']
    RouterView: typeof import('vue-router')['RouterView']
  }
  export interface GlobalDirectives {
    vLoading: typeof import('element-plus/es')['ElLoadingDirective']
  }
}

// For TSX support
declare global {
  const ElBadge: (typeof import('element-plus/es'))['ElBadge'];
  const ElButton: (typeof import('element-plus/es'))['ElButton'];
  const ElCol: (typeof import('element-plus/es'))['ElCol'];
  const ElContainer: (typeof import('element-plus/es'))['ElContainer'];
  const ElForm: (typeof import('element-plus/es'))['ElForm'];
  const ElFormItem: (typeof import('element-plus/es'))['ElFormItem'];
  const ElIcon: (typeof import('element-plus/es'))['ElIcon'];
  const ElInput: (typeof import('element-plus/es'))['ElInput'];
  const ElLink: (typeof import('element-plus/es'))['ElLink'];
  const ElPopover: (typeof import('element-plus/es'))['ElPopover'];
  const ElRow: (typeof import('element-plus/es'))['ElRow'];
  const ElSwitch: (typeof import('element-plus/es'))['ElSwitch'];
  const ElTable: (typeof import('element-plus/es'))['ElTable'];
  const ElTableColumn: (typeof import('element-plus/es'))['ElTableColumn'];
  const ElTag: (typeof import('element-plus/es'))['ElTag'];
  const ElTooltip: (typeof import('element-plus/es'))['ElTooltip'];
  const ElUpload: (typeof import('element-plus/es'))['ElUpload'];
  const RouterLink: (typeof import('vue-router'))['RouterLink'];
  const RouterView: (typeof import('vue-router'))['RouterView'];
}
