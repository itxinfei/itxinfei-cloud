/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/itxinfei-cloud
 * 描述：抓取演示站登录页实际加载的资源序列，写入 scripts/demo-preload.json，供 apply-demo-preload.js 使用。
 *
 * 用法：node scripts/capture-demo-preload.js [url]
 * 依赖：本机 Chrome；Node 22 内置 WebSocket。
 */
const http = require('http');
const fs = require('fs');
const path = require('path');
const { spawn } = require('child_process');

const CHROME = process.env.CHROME_PATH || 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const targetUrl = process.argv[2] || 'https://itxinfei-cloud.pages.dev/itxinfei-cloud/demo/admin/';
const outFile = path.join(__dirname, 'demo-preload.json');
const PORT = 9633 + (Date.now() % 300);
const profile = path.join(process.env.TEMP, 'capture-preload-' + Date.now());

const chrome = spawn(CHROME, [
  '--headless=new', '--disable-gpu', '--no-first-run', '--hide-scrollbars',
  '--remote-debugging-port=' + PORT, '--user-data-dir=' + profile,
  '--window-size=1360,860', 'about:blank'
], { stdio: 'ignore' });

const sleep = ms => new Promise(r => setTimeout(r, ms));
const getJson = p => new Promise((res, rej) => {
  http.get({ host: '127.0.0.1', port: PORT, path: p, timeout: 2000 }, r => {
    let b = ''; r.on('data', c => b += c); r.on('end', () => { try { res(JSON.parse(b)); } catch (e) { rej(e); } });
  }).on('error', rej);
});

(async () => {
  let list = null;
  for (let i = 0; i < 60; i++) {
    try { list = await getJson('/json/list'); if (list && list.some(t => t.type === 'page')) break; } catch (e) { /* 等端口 */ }
    await sleep(300);
  }
  if (!list) { console.error('Chrome 未就绪'); chrome.kill(); return; }

  const page = list.find(t => t.type === 'page');
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  let id = 0; const pending = new Map(); const seen = [];
  const send = (m, p) => new Promise(r => { const mid = ++id; pending.set(mid, r); ws.send(JSON.stringify({ id: mid, method: m, params: p || {} })); });

  ws.addEventListener('message', ev => {
    const msg = JSON.parse(ev.data);
    if (msg.id && pending.has(msg.id)) { pending.get(msg.id)(msg.result); pending.delete(msg.id); return; }
    if (msg.method === 'Network.requestWillBeSent') {
      const u = msg.params.request.url;
      const idx = u.indexOf('/demo/admin/');
      if (idx > -1) {
        const rel = u.slice(idx + '/demo/admin/'.length).split('?')[0];
        if ((rel.startsWith('js/') || rel.startsWith('css/')) && !seen.includes(rel)) seen.push(rel);
      }
    }
  });

  await new Promise(r => ws.addEventListener('open', r));
  await send('Page.enable'); await send('Network.enable');
  await send('Page.navigate', { url: targetUrl });

  // 等登录按钮出现
  const evalJs = e => send('Runtime.evaluate', { expression: e, returnByValue: true });
  for (let i = 0; i < 120; i++) {
    await sleep(250);
    const r = await evalJs(`(()=>Array.from(document.querySelectorAll('button')).some(x=>x.textContent.trim()==='登录')?1:0)()`);
    if (r && r.result && r.result.value === 1) break;
  }
  await sleep(1500);

  const payload = { base: '/itxinfei-cloud/demo/admin/', capturedFrom: targetUrl, capturedAt: new Date().toISOString(), files: seen };
  fs.writeFileSync(outFile, JSON.stringify(payload, null, 2));
  console.log('captured ' + seen.length + ' files -> ' + outFile);
  ws.close(); chrome.kill(); process.exit(0);
})();
