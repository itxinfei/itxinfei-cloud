import { existsSync, statSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

import { defineConfig } from '@vben/vite-config';

import ElementPlus from 'unplugin-element-plus/vite';

const __filename = fileURLToPath(import.meta.url);
const __dirname = dirname(__filename);

/** web-admin 源码目录 (基座项目) */
const webEleSrc = resolve(__dirname, '../web-admin/src');
/** 当前项目源码目录 */
const localSrc = resolve(__dirname, 'src');

// #region ---- Source Fallback Resolver ----

const RESOLVE_EXTENSIONS = ['.ts', '.tsx', '.vue', '.js', '.jsx', '.json'];

/**
 * 尝试解析一个模块路径（支持省略后缀、目录 index 文件）
 */
function tryResolvePath(basePath: string): null | string {
  // 1. 精确匹配（含后缀）
  if (existsSync(basePath)) {
    const stat = statSync(basePath);
    if (stat.isFile()) return basePath;
    // 如果是目录，尝试 index 文件
    if (stat.isDirectory()) {
      for (const ext of RESOLVE_EXTENSIONS) {
        const indexPath = join(basePath, `index${ext}`);
        if (existsSync(indexPath)) return indexPath;
      }
    }
  }
  // 2. 尝试追加后缀
  for (const ext of RESOLVE_EXTENSIONS) {
    const fullPath = basePath + ext;
    if (existsSync(fullPath)) return fullPath;
  }
  return null;
}

/**
 * Vite 插件：源码回退解析器（Source Fallback Resolver）
 *
 * 核心机制：
 *   对所有 `#/xxx` 导入执行双路径解析 —
 *     1. 优先查找 web-custom/src/xxx（本地覆盖）
 *     2. 若本地不存在，则回退到 web-admin/src/xxx（基座项目）
 *
 * 效果：
 *   - web-custom 只需保留【需要覆盖或新增】的文件
 *   - 未覆盖的模块自动使用 web-admin 的实现
 *   - web-admin 源码中的 `#/` 导入同样经过此链路，
 *     因此当 web-custom 覆盖了某个模块后，
 *     即使是 web-admin 的其他文件也会引用到覆盖后的版本
 */
function sourceFallbackPlugin() {
  return {
    name: 'vite-plugin-source-fallback',
    enforce: 'pre' as const,

    resolveId(source: string) {
      if (!source.startsWith('#/')) return null;

      const relativePath = source.slice(2); // '#/locales' → 'locales'

      // 1️⃣ 优先解析本地 src
      const localResolved = tryResolvePath(resolve(localSrc, relativePath));
      if (localResolved) return localResolved;

      // 2️⃣ 回退到 web-admin src
      const fallbackResolved = tryResolvePath(resolve(webEleSrc, relativePath));
      if (fallbackResolved) return fallbackResolved;

      return null;
    },
  };
}

// #endregion

export default defineConfig(async () => {
  return {
    application: {},
    vite: {
      plugins: [
        // ⭐ 源码回退解析器 — 必须在所有插件之前
        sourceFallbackPlugin(),
        ElementPlus({
          format: 'esm',
        }),
      ],
      resolve: {
        alias: {
          // 别名保留以便非 glob 的普通 import 仍可使用（如进一步扩展时）
        },
      },
      server: {
        proxy: {
          '/api': {
            changeOrigin: true,
            rewrite: (path) => path.replace(/^\/api/, ''),
            // mock代理目标地址
            target: 'http://127.0.0.1:9999',
            ws: true,
          },
        },
      },
    },
  };
});
