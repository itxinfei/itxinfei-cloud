<script lang="ts" setup>
import type {
  WorkbenchProjectItem,
  WorkbenchQuickNavItem,
  WorkbenchTodoItem,
  WorkbenchTrendItem,
} from '@vben/common-ui';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import {
  AnalysisChartCard,
  WorkbenchHeader,
  WorkbenchProject,
  WorkbenchQuickNav,
  WorkbenchTodo,
  WorkbenchTrends,
} from '@vben/common-ui';
import { preferences } from '@vben/preferences';
import { useUserStore } from '@vben/stores';
import { openWindow } from '@vben/utils';

import AnalyticsVisitsSource from '../analytics/analytics-visits-source.vue';

const userStore = useUserStore();

// 演示数据：对外展示的仓库与入口，均指向心飞系列真实地址
const projectItems: WorkbenchProjectItem[] = [
  {
    color: '',
    content: '多租户后台与静态演示站，Cloudflare Pages 发布。',
    date: '2026-12-04',
    group: '平台主仓',
    icon: 'lucide:cloud',
    title: 'itxinfei-cloud',
    url: 'https://gitee.com/itxinfei/itxinfei-cloud',
  },
  {
    color: '#3fb27f',
    content: '运单调度与轨迹跟踪，覆盖揽收、转运、派送全流程。',
    date: '2026-12-04',
    group: '业务系统',
    icon: 'lucide:truck',
    title: '心飞物流',
    url: 'https://gitee.com/itxinfei/itxinfei-logistics',
  },
  {
    color: '#e18525',
    content: '商城与订单管理，商品、库存、营销一体化。',
    date: '2026-12-03',
    group: '业务系统',
    icon: 'lucide:shopping-bag',
    title: '心飞',
    url: 'https://gitee.com/itxinfei',
  },
  {
    color: '#bf0c2c',
    content: '家政服务预约与派单，支付走统一交易网关。',
    date: '2026-12-01',
    group: '业务系统',
    icon: 'lucide:house',
    title: '心飞家政',
    url: 'https://gitee.com/itxinfei/itxinfei-housekeeping',
  },
];

const quickNavItems: WorkbenchQuickNavItem[] = [
  {
    color: '',
    icon: 'lucide:layout-dashboard',
    title: '分析页',
    url: '/dashboard/analytics',
  },
  {
    color: '#3fb27f',
    icon: 'lucide:building-2',
    title: '租户管理',
    url: '/tenant',
  },
  {
    color: '#e18525',
    icon: 'lucide:settings',
    title: '系统设置',
    url: '/system',
  },
  {
    color: '#bf0c2c',
    icon: 'lucide:scroll-text',
    title: '日志管理',
    url: '/log',
  },
  {
    color: '#606266',
    icon: 'lucide:github',
    title: '代码仓库',
    url: 'https://github.com/itxinfei',
  },
  {
    color: '#1b6ff0',
    icon: 'lucide:life-buoy',
    title: '帮助文档',
    url: 'https://itxinfei-cloud.pages.dev/itxinfei-cloud/',
  },
];

const todoItems = ref<WorkbenchTodoItem[]>([
  {
    completed: false,
    content: '核对演示菜单与接口返回的权限项，避免出现无效入口。',
    date: '2026-12-04 09:00:00',
    title: '核对演示菜单权限',
  },
  {
    completed: true,
    content: '统一菜单与统计卡图标到 lucide，去除 carbon 全集。',
    date: '2026-12-04 10:30:00',
    title: '图标体系统一',
  },
  {
    completed: false,
    content: '检查首屏资源序列，确认预加载名单与产物 hash 对齐。',
    date: '2026-12-04 14:00:00',
    title: '校验首屏预加载',
  },
  {
    completed: true,
    content: '演示站发布到 Cloudflare Pages，并核对两端提交一致。',
    date: '2026-12-04 16:00:00',
    title: '发布演示站',
  },
  {
    completed: false,
    content: '补齐移动端窄屏下的表格列宽预算，避免操作列被挤出。',
    date: '2026-12-05 10:00:00',
    title: '窄屏表格验收',
  },
]);

const trendItems: WorkbenchTrendItem[] = [
  {
    avatar: 'svg:avatar-1',
    content: '在 <a>itxinfei-cloud</a> 发布了 Cloudflare 部署 <a>ef0c00d2</a>',
    date: '刚刚',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-2',
    content: '合并分支 <a>master</a>，两端提交已对齐',
    date: '1 小时前',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-3',
    content: '提交了 <a>图标体系统一</a> 的改动',
    date: '3 小时前',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-4',
    content: '优化首屏 <a>carbon 全集</a> 剥离，最大包体下降 1.18MB',
    date: '今天',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-1',
    content: '更新 <a>演示环境</a> 数据与登录文案',
    date: '1 天前',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-2',
    content: '推送代码到 <a>Gitee</a> 与 <a>GitHub</a>',
    date: '1 天前',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-3',
    content: '完成 <a>官网</a> 与演示站的分目录发布',
    date: '2 天前',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-4',
    content: '整理 <a>中间件版本表</a>，统一 dev/test 容器栈',
    date: '3 天前',
    title: '心飞',
  },
  {
    avatar: 'svg:avatar-1',
    content: '初始化 <a>itxinfei-cloud</a> 仓库并设定 master 主分支',
    date: '1 周前',
    title: '心飞',
  },
];

const router = useRouter();

// 外部链接走新窗口，内部路由走 router
function navTo(nav: WorkbenchProjectItem | WorkbenchQuickNavItem) {
  if (nav.url?.startsWith('http')) {
    openWindow(nav.url);
    return;
  }
  if (nav.url?.startsWith('/')) {
    router.push(nav.url).catch((error) => {
      console.error('Navigation failed:', error);
    });
  } else {
    console.warn(`Unknown URL for navigation item: ${nav.title} -> ${nav.url}`);
  }
}
</script>

<template>
  <div class="p-5">
    <WorkbenchHeader :avatar="userStore.userInfo?.avatar || preferences.app.defaultAvatar">
      <template #title>
        你好，
        {{ userStore.userInfo?.username ?? userStore.userInfo?.nickName }}
      </template>
      <template #description>
        Itxinfei Cloud 演示环境 · 全部数据由本地 mock 生成，可随时重置
      </template>
    </WorkbenchHeader>

    <div class="mt-5 flex flex-col lg:flex-row">
      <div class="mr-4 w-full lg:w-3/5">
        <WorkbenchProject :items="projectItems" title="项目" @click="navTo">
          <template #content="{ item }">
            <div class="text-foreground/80 mt-4 line-clamp-2 min-h-10 text-sm leading-5">
              {{ item.content }}
            </div>
          </template>
          <template #footer="{ item }">
            <div class="text-foreground/60 flex justify-between text-xs">
              <span>{{ item.group }}</span>
              <span>{{ item.date }}</span>
            </div>
          </template>
        </WorkbenchProject>
        <WorkbenchTrends :items="trendItems" class="mt-5" title="最新动态" />
      </div>
      <div class="w-full lg:w-2/5">
        <WorkbenchQuickNav :items="quickNavItems" class="mt-5 lg:mt-0" title="快捷导航" @click="navTo" />
        <WorkbenchTodo :items="todoItems" class="mt-5" title="待办事项" />
        <AnalysisChartCard class="mt-5" title="访问来源">
          <AnalyticsVisitsSource />
        </AnalysisChartCard>
      </div>
    </div>
  </div>
</template>
