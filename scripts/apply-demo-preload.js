/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-cloud
 * 描述：把 scripts/demo-preload.json 里的登录页资源写进演示站 index.html，首屏不再一层层串行等待。
 *
 * 用法：node scripts/apply-demo-preload.js
 * 说明：重新构建演示产物后，文件名会变，先跑 capture-demo-preload.js 重新抓序列，再跑本脚本。
 */
const fs = require('fs');
const path = require('path');

const indexFile = path.join(__dirname, '..', 'docs', 'demo', 'admin', 'index.html');
const dataFile = path.join(__dirname, 'demo-preload.json');

const data = JSON.parse(fs.readFileSync(dataFile, 'utf8'));
const base = data.base || '/itxinfei-cloud/demo/admin/';
const files = (data.files || []).filter(f => f.startsWith('js/') || f.startsWith('css/'));

const tags = [...new Set(files)].map(f => f.endsWith('.js')
  ? `<link rel="modulepreload" crossorigin href="${base}${f}" data-preload-hint>`
  : `<link rel="prefetch" as="style" href="${base}${f}" data-preload-hint>`).join('');

let html = fs.readFileSync(indexFile, 'utf8');
html = html.replace(/<link rel="(?:modulepreload|prefetch)"[^>]*data-preload-hint[^>]*>/g, '');

if (html.includes('data-preload-hint')) {
  console.error('清理旧标记失败，请检查 index.html');
  process.exit(1);
}
html = html.replace('</head>', tags + '</head>');

// 演示站首屏门禁：构建会重建 index.html，这里保证公众号口令门禁始终存在（幂等）
const GATE_TAG = '<script src="../assets/gate/demo-gate.js" data-demo-project="itxinfei-cloud"'
  + ' data-demo-title="心飞云" data-demo-code="itxinfei"'
  + ' data-demo-qrcode="../assets/gate/qrcode.jpg" data-demo-mp-name="心飞为你飞"'
  + ' data-demo-scaffold="1"></script>';
if (!html.includes('assets/gate/demo-gate.js')) {
  html = html.replace('</head>', GATE_TAG + '</head>');
  console.log('已补公众号口令门禁脚本');
}

// 校验：注入的每个路径都要在产物目录中存在，避免 preload 到 404
const adminDir = path.join(__dirname, '..', 'docs', 'demo', 'admin');
const missing = [...new Set(files)].filter(f => !fs.existsSync(path.join(adminDir, f)));
if (missing.length) {
  console.error('以下文件在产物中不存在，请重新抓取序列：');
  missing.slice(0, 10).forEach(m => console.error('  ' + m));
  process.exit(1);
}

fs.writeFileSync(indexFile, html);
console.log(`已写入 ${new Set(files).size} 条预载提示`);
