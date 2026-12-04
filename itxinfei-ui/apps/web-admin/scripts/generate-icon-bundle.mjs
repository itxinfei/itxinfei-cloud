/**
 * 图标离线包生成脚本
 *
 * 自动扫描 apps/ 下所有项目的源码中使用的 Iconify 图标，
 * 从 @iconify/json 中提取对应的图标数据，
 * 生成一个最小化的离线图标包文件 (src/icon-bundle.ts)。
 *
 * 使用方式：
 *   cd apps/web-admin && node scripts/generate-icon-bundle.mjs
 *
 * 此脚本放在 web-admin 中，所有继承 web-admin 的项目（如 web-smart、web-xxx 等）
 * 会自动被发现并扫描其图标，无需手动修改脚本。
 * 各继承项目通过 import '#/icon-bundle' 引用离线包（由 Source Fallback Resolver 解析到 web-admin）。
 *
 * 生成的文件会在应用启动时自动注册所有图标到 @iconify/vue 的内存中，
 * 从而避免运行时的网络请求，确保内网环境下图标正常显示。
 */

import { readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import { join, relative, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = fileURLToPath(new URL('.', import.meta.url));
const APP_ROOT = resolve(__dirname, '..');
const SRC_DIR = resolve(APP_ROOT, 'src');
const PROJECT_ROOT = resolve(APP_ROOT, '../..');
const APPS_DIR = resolve(PROJECT_ROOT, 'apps');

/**
 * 自动发现 apps/ 下所有项目的 src 目录。
 * 新增继承项目（如 web-xxx）时无需修改此脚本，会被自动扫描。
 */
function discoverAppSrcDirs() {
  const dirs = [SRC_DIR]; // web-admin 自身始终包含
  try {
    const entries = readdirSync(APPS_DIR);
    for (const entry of entries) {
      if (entry === 'web-admin') continue; // 已通过 SRC_DIR 包含
      const srcDir = resolve(APPS_DIR, entry, 'src');
      try {
        const stat = statSync(srcDir);
        if (stat.isDirectory()) {
          dirs.push(srcDir);
        }
      } catch {
        // 没有 src 目录的项目跳过
      }
    }
  } catch {
    // apps 目录不存在时忽略
  }
  return dirs;
}

// Scan directories: all apps/*/src (auto-discovered) + all shared packages
const SCAN_DIRS = [...discoverAppSrcDirs(), resolve(PROJECT_ROOT, 'packages')];

// Icon sets to preload ENTIRELY (for dynamic/backend-driven icons and icon picker)
// These are needed for:
//   - Menu icons (come from backend, use lucide/mdi/ep etc.)
//   - Icon picker (needs full carbon set for selection)
const FULL_PRELOAD_SETS = ['lucide', 'carbon'];

// @iconify/json location
const ICONIFY_JSON_DIR = findIconifyJsonDir();

function findIconifyJsonDir() {
  // Try common pnpm locations
  const candidates = [resolve(PROJECT_ROOT, 'node_modules/@iconify/json/json')];

  // Try to find dynamically via .pnpm store
  const pnpmDir = resolve(PROJECT_ROOT, 'node_modules/.pnpm');
  try {
    const entries = readdirSync(pnpmDir);
    const iconifyEntry = entries.find((e) => e.startsWith('@iconify+json@'));
    if (iconifyEntry) {
      candidates.push(resolve(pnpmDir, iconifyEntry, 'node_modules/@iconify/json/json'));
    }
  } catch {
    // ignore
  }

  for (const candidate of candidates) {
    try {
      statSync(candidate);
      return candidate;
    } catch {
      // continue
    }
  }

  throw new Error('Cannot find @iconify/json package. Please run pnpm install first.');
}

/**
 * Recursively get all files with specific extensions from a directory
 */
function getAllFiles(dir, extensions = ['.vue', '.ts', '.tsx']) {
  const files = [];
  try {
    const entries = readdirSync(dir);
    for (const entry of entries) {
      if (entry === 'node_modules' || entry === 'dist' || entry === '.turbo') continue;
      const fullPath = join(dir, entry);
      try {
        const stat = statSync(fullPath);
        if (stat.isDirectory()) {
          files.push(...getAllFiles(fullPath, extensions));
        } else if (extensions.some((ext) => entry.endsWith(ext))) {
          files.push(fullPath);
        }
      } catch {
        // skip inaccessible files
      }
    }
  } catch {
    // skip inaccessible directories
  }
  return files;
}

/**
 * Extract all icon names (prefix:name format) from source files
 */
function extractIconNames(files) {
  const iconNames = new Set();

  for (const file of files) {
    try {
      const content = readFileSync(file, 'utf8');
      // Patterns to match icon usage (re-created per file to reset lastIndex)
      const patterns = [
        /icon[=:]["'`]([a-z][a-z0-9-]*:[a-z][a-z0-9-]*)/gi,
        /icon:\s*['"`]([a-z][a-z0-9-]*:[a-z][a-z0-9-]*)/gi,
        /createIconifyIcon\(\s*['"`]([a-z][a-z0-9-]*:[a-z][a-z0-9-]*)/gi,
        /['"`]([a-z][a-z0-9-]*:[a-z][a-z0-9-]*)['"`]/gi,
      ];

      for (const pattern of patterns) {
        for (const match of content.matchAll(pattern)) {
          const iconName = match[1].toLowerCase();
          // Filter out false positives (CSS values, URLs, etc.)
          // Only exclude patterns that look like actual URLs, not icon names containing 'http'
          if (
            !iconName.startsWith('http://') &&
            !iconName.startsWith('https://') &&
            !iconName.includes('//') &&
            !iconName.startsWith('var:') &&
            !iconName.startsWith('data:')
          ) {
            iconNames.add(iconName);
          }
        }
      }
    } catch {
      // skip unreadable files
    }
  }

  return iconNames;
}

/**
 * Group icons by prefix
 */
function groupByPrefix(iconNames) {
  const groups = {};
  for (const name of iconNames) {
    const [prefix, ...rest] = name.split(':');
    const iconName = rest.join(':');
    if (!groups[prefix]) {
      groups[prefix] = [];
    }
    groups[prefix].push(iconName);
  }
  return groups;
}

/**
 * Load specific icons from an @iconify/json collection file
 */
function loadIconsFromCollection(prefix, iconNames) {
  const jsonPath = resolve(ICONIFY_JSON_DIR, `${prefix}.json`);
  try {
    const data = JSON.parse(readFileSync(jsonPath, 'utf8'));
    const result = {
      prefix: data.prefix,
      icons: {},
      aliases: {},
    };

    // Copy base properties
    if (data.width) result.width = data.width;
    if (data.height) result.height = data.height;
    if (data.lastModified) result.lastModified = data.lastModified;

    // Extract only the needed icons
    for (const name of iconNames) {
      if (data.icons[name]) {
        result.icons[name] = data.icons[name];
      }
      // Also check aliases
      if (data.aliases && data.aliases[name]) {
        result.aliases[name] = data.aliases[name];
        // Also include the parent icon that the alias references
        const parent = data.aliases[name].parent;
        if (parent && data.icons[parent]) {
          result.icons[parent] = data.icons[parent];
        }
      }
    }

    // Remove empty aliases
    if (Object.keys(result.aliases).length === 0) {
      delete result.aliases;
    }

    const foundCount = Object.keys(result.icons).length + (result.aliases ? Object.keys(result.aliases).length : 0);
    if (foundCount === 0) {
      console.warn(`  ⚠️  No icons found for prefix "${prefix}": ${iconNames.join(', ')}`);
      return null;
    }

    return result;
  } catch (error) {
    console.warn(`  ⚠️  Cannot load icon set "${prefix}": ${error.message}`);
    return null;
  }
}

/**
 * Load entire icon set from @iconify/json for dynamic/offline use.
 * Used for: menu icons (from backend), icon picker, etc.
 */
function loadFullIconSet(prefix) {
  const jsonPath = resolve(ICONIFY_JSON_DIR, `${prefix}.json`);
  try {
    const data = JSON.parse(readFileSync(jsonPath, 'utf8'));
    const iconCount = Object.keys(data.icons).length + (data.aliases ? Object.keys(data.aliases).length : 0);
    return { data, iconCount };
  } catch (error) {
    console.warn(`  ⚠️  Cannot load full icon set "${prefix}": ${error.message}`);
    return null;
  }
}

/**
 * Generate the TypeScript bundle file
 */
function generateBundle(specificCollections, fullPreloadSets) {
  const totalSpecific = specificCollections.reduce(
    (sum, c) => sum + Object.keys(c.icons).length + (c.aliases ? Object.keys(c.aliases).length : 0),
    0,
  );

  const lines = [
    '/**',
    ' * 图标离线包 - 自动生成文件，请勿手动编辑',
    ' *',
    ' * 此文件包含 web-admin 和 web-smart 项目中所有使用的 Iconify 图标数据，',
    ' * 在应用启动时注册到 @iconify/vue 的内存存储中，',
    ' * 确保内网环境下无需网络请求即可显示图标。',
    ' *',
    ` * 生成时间: ${new Date().toISOString()}`,
    ` * 提取图标集: ${specificCollections.length} (共 ${totalSpecific} 个图标)`,
    ` * 完整预加载集: ${fullPreloadSets.join(', ') || '(无)'}`,
    ' *',
    ' * 重新生成: cd apps/web-admin && node scripts/generate-icon-bundle.mjs',
    ' */',
    '',
  ];

  // ============ 所有 import 语句（排序后放在文件顶部，满足 import/first 和 perfectionist 规则）============
  const importLines = ["import { addCollection } from '@iconify/vue';"];
  for (const prefix of fullPreloadSets) {
    importLines.push(`import ${prefix.replaceAll('-', '_')}_data from '@iconify/json/json/${prefix}.json';`);
  }
  importLines.sort();

  lines.push(...importLines, '');

  // 图标加载策略（无需额外代码）：
  // @iconify/vue 内置了「本地优先 + 网络回退」机制：
  //   1. addCollection() 注册的图标存储在内存中，渲染时零延迟命中
  //   2. 未注册的图标自动回退到 Iconify API 网络请求
  //   3. 网络不可用时（如内网）静默失败，显示占位符
  // 因此不需要手动调用 _api.setFetch() 来禁用网络请求

  // Full preload addCollection calls
  if (fullPreloadSets.length > 0) {
    lines.push('// ============ 完整预加载图标集 (用于菜单动态图标 / 图标选择器) ============');
    for (const prefix of fullPreloadSets) {
      const varName = `${prefix.replaceAll('-', '_')}_data`;
      if (prefix === 'carbon') {
        // 演示构建的菜单图标已全部统一为 lucide，carbon 全集只在真实后台注册，
        // 这样演示首屏不会多带 1.2MB 的 carbon 图标数据；
        // 非演示构建条件恒真，登记行为与原来一致。
        lines.push(
          '// carbon 全集仅非演示构建注册（演示菜单已统一 lucide）',
          `if (!import.meta.env.VITE_DEMO_MODE) addCollection(${varName} as any);`,
        );
      } else {
        lines.push(`addCollection(${varName} as any);`);
      }
    }
    lines.push('');
  }

  // Specific icon extractions
  if (specificCollections.length > 0) {
    lines.push('// ============ 源码中提取的特定图标 ============');
    for (const collection of specificCollections) {
      const iconCount =
        Object.keys(collection.icons).length + (collection.aliases ? Object.keys(collection.aliases).length : 0);
      lines.push(
        `// ${collection.prefix} (${iconCount} icons)`,
        `addCollection(${JSON.stringify(collection)} as any);`,
        '',
      );
    }
  }

  return lines.join('\n');
}

// Main execution
console.log('🔍 Scanning source files for icon usage...\n');

// Collect all source files to scan
const allFiles = SCAN_DIRS.flatMap((dir) => getAllFiles(dir));

console.log(`   Found ${allFiles.length} source files to scan`);

// Extract all icon names
const iconNames = extractIconNames(allFiles);
console.log(`   Found ${iconNames.size} unique icon references\n`);

// Group by prefix
const groups = Object.entries(groupByPrefix(iconNames)).toSorted(([a], [b]) => a.localeCompare(b, 'en'));
console.log('📦 Icon sets found in source:');
for (const [prefix, names] of groups) {
  const isFullPreload = FULL_PRELOAD_SETS.includes(prefix);
  console.log(`   ${prefix}: ${names.length} icons ${isFullPreload ? '(FULL PRELOAD)' : `(${names.join(', ')})`}`);
}
console.log('');

// Load specific icons from @iconify/json (excluding full-preload sets)
console.log('📥 Loading icon data from @iconify/json...');
const specificCollections = [];
for (const [prefix, names] of groups) {
  if (FULL_PRELOAD_SETS.includes(prefix)) continue; // Skip - will be fully preloaded
  const collection = loadIconsFromCollection(prefix, names);
  if (collection) {
    const count =
      Object.keys(collection.icons).length + (collection.aliases ? Object.keys(collection.aliases).length : 0);
    console.log(`   ✅ ${prefix}: ${count} icons loaded (specific)`);
    specificCollections.push(collection);
  }
}

// Load full icon sets for preloading
console.log('\n📦 Preloading full icon sets (for menus/icon picker)...');
const fullPreloadSets = [];
for (const prefix of FULL_PRELOAD_SETS) {
  const result = loadFullIconSet(prefix);
  if (result) {
    console.log(`   ✅ ${prefix}: ${result.iconCount} icons loaded (FULL)`);
    fullPreloadSets.push(prefix);
  }
}
console.log('');

// Generate the bundle file
const outputPath = resolve(SRC_DIR, 'icon-bundle.ts');
const bundleContent = generateBundle(specificCollections, fullPreloadSets);
writeFileSync(outputPath, bundleContent, 'utf8');

const bundleSize = (new TextEncoder().encode(bundleContent).length / 1024).toFixed(1);
const totalSpecificIcons = specificCollections.reduce(
  (sum, c) => sum + Object.keys(c.icons).length + (c.aliases ? Object.keys(c.aliases).length : 0),
  0,
);
console.log(`✅ Icon bundle generated successfully!`);
console.log(`   Output: ${relative(APP_ROOT, outputPath)}`);
console.log(`   Size: ${bundleSize} KB`);
console.log(`   Specific icon sets: ${specificCollections.length} (${totalSpecificIcons} icons)`);
console.log(`   Full preload sets: ${fullPreloadSets.join(', ')}`);
console.log('');
console.log('💡 Remember to re-run this script when adding new icons to either project.');
