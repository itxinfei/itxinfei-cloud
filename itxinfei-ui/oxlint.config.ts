import {
  oxlintConfigs,
  oxlintEnv,
  oxlintGlobals,
  oxlintIgnorePatterns,
  tailwindcssSettings,
} from '@vben/oxlint-config';

import { defineConfig } from 'oxlint';

export default defineConfig({
  // 原生 extends 的字段合并例外，例外项一律在根级直供（oxlint 1.90 实测）：
  // - ignorePatterns / env / globals：extends 完全不合并，需根级声明；
  // - settings：extends 虽合并该字段，但不会投递给 JS 插件；
  // - options（含 typeAware）：合并且生效，无例外。
  // 清单与 env/globals 由包导出共享，eslint 桥接同样消费，保持两工具口径一致。
  extends: [...oxlintConfigs],
  ignorePatterns: [...oxlintIgnorePatterns, '**/icon-bundle.ts'],
  env: oxlintEnv,
  globals: oxlintGlobals,
  settings: tailwindcssSettings,
  overrides: [
    {
      // Preserve the existing rollout for Itxinfei app code.
      files: ['apps/web-admin/**', 'apps/web-custom/**'],
      rules: {
        'eslint/no-useless-rename': 'off',
        'typescript/no-duplicate-type-constituents': 'off',
        'typescript/no-floating-promises': 'off',
        'typescript/no-non-null-assertion': 'off',
        'typescript/no-redundant-type-constituents': 'off',
        'typescript/no-unnecessary-type-arguments': 'off',
        'typescript/no-unnecessary-type-assertion': 'off',
      },
    },
    {
      files: ['apps/**/scripts/**/*.{js,cjs,mjs,ts,mts}'],
      rules: {
        'no-console': 'off',
        'unicorn/no-process-exit': 'off',
      },
    },
  ],
});
