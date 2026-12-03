import { defineConfig } from '@vben/eslint-config';

export default defineConfig([
  // 自动生成的图标离线包，不需要 lint 检查
  { ignores: ['**/icon-bundle.ts'] },
]);
