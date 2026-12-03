import { oxfmtConfig } from '@vben/oxfmt-config';

import { defineConfig } from 'oxfmt';

export default defineConfig({
  ...oxfmtConfig,
  overrides: [
    {
      files: ['apps/web-admin/**', 'apps/web-custom/**'],
      options: {
        printWidth: 120,
        bracketSameLine: true,
        htmlWhitespaceSensitivity: 'ignore',
      },
    },
    ...(oxfmtConfig?.overrides ?? []),
  ],
  ignorePatterns: [
    'dist',
    'dev-dist',
    '.local',
    '.claude',
    '.agent',
    '.agents',
    '.codex',
    '.output.js',
    'node_modules',
    '.nvmrc',
    'coverage',
    'CODEOWNERS',
    '.nitro',
    '.output',
    '**/*.svg',
    '**/*.sh',
    'public',
    '.npmrc',
    '*-lock.yaml',
    'skills-lock.json',
    '**/icon-bundle.ts',
  ],
});
