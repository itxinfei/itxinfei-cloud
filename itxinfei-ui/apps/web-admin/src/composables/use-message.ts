import type { Component } from 'vue';

import type { IconType } from '@vben/common-ui';

import { confirm } from '@vben/common-ui';

import { ElMessage, ElNotification } from 'element-plus';

/**
 * 全局消息提示组合式函数
 *
 * 封装 Element Plus 命令式消息组件，提供统一的调用入口。
 * 这些组件已在 bootstrap.ts 中通过 app.use() 注册为全局属性，
 * 此处直接导出供 setup() 中解构使用，无需在每个页面单独 import。
 *
 * 用法：
 *   import { useMessage } from '#/composables/use-message';
 *   const { message, notify, msgbox } = useMessage();
 *   message.success('操作成功');
 *   notify.success({ title: '提示', message: '操作完成' });
 */
export function useMessage() {
  return {
    /** ElMessage - 轻量消息提示，用于操作结果反馈 */
    message: ElMessage,
    /** ElNotification - 通知提示框，带标题，支持右上角弹出 */
    notify: ElNotification,
    confirm: async (content: string, title?: string, icon?: Component | IconType) => {
      return await confirm(content, {
        icon,
        title,
        centered: false,
      });
    },
  };
}
