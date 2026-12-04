/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 描述：演示环境水印与「重置演示数据」入口，仅在 demo 构建中挂载。
 */

const BADGE_ID = 'itxinfei-demo-badge';
const RESET_ID = 'itxinfei-demo-reset';

function clearDemoStorage() {
  const keys: string[] = [];
  for (let i = 0; i < localStorage.length; i += 1) {
    const key = localStorage.key(i);
    if (
      key &&
      (key.includes('jpower') ||
        key.includes('itxinfei') ||
        key.includes('xinfei') ||
        key.toUpperCase().startsWith('VBEN'))
    ) {
      keys.push(key);
    }
  }
  for (const key of keys) {
    localStorage.removeItem(key);
  }
  sessionStorage.clear();
  window.location.reload();
}

function mount() {
  if (document.getElementById(BADGE_ID)) return;

  const badge = document.createElement('div');
  badge.id = BADGE_ID;
  badge.textContent = '演示环境 · 心飞软件';
  badge.style.cssText = [
    'position:fixed',
    'right:16px',
    'bottom:16px',
    'z-index:2147483000',
    'padding:6px 12px',
    'border-radius:10px',
    'background:rgba(255,255,255,.72)',
    'backdrop-filter:saturate(180%) blur(16px)',
    '-webkit-backdrop-filter:saturate(180%) blur(16px)',
    'color:#8a6a2f',
    'font-size:12px',
    'line-height:18px',
    'letter-spacing:.02em',
    'border:1px solid rgba(201,152,52,.28)',
    'box-shadow:0 2px 10px rgba(0,0,0,.06)',
    'pointer-events:none',
    'user-select:none',
  ].join(';');
  document.body.appendChild(badge);

  const reset = document.createElement('button');
  reset.id = RESET_ID;
  reset.type = 'button';
  reset.textContent = '重置演示数据';
  reset.title = '清空本地演示数据并重新加载';
  reset.style.cssText = [
    'position:fixed',
    'left:16px',
    'bottom:16px',
    'z-index:2147483000',
    'padding:6px 12px',
    'border-radius:10px',
    'background:rgba(255,255,255,.72)',
    'backdrop-filter:saturate(180%) blur(16px)',
    '-webkit-backdrop-filter:saturate(180%) blur(16px)',
    'color:#3a3a3c',
    'font-size:12px',
    'line-height:18px',
    'border:1px solid rgba(0,0,0,.1)',
    'box-shadow:0 2px 10px rgba(0,0,0,.06)',
    'cursor:pointer',
    'transition:background-color 160ms cubic-bezier(.4,0,.2,1)',
  ].join(';');
  reset.addEventListener('mouseenter', () => {
    reset.style.background = 'rgba(255,255,255,.9)';
  });
  reset.addEventListener('mouseleave', () => {
    reset.style.background = 'rgba(255,255,255,.72)';
  });
  reset.addEventListener('click', clearDemoStorage);
  document.body.appendChild(reset);
}

export function mountDemoChrome() {
  if (document.body) {
    mount();
  } else {
    window.addEventListener('DOMContentLoaded', mount, { once: true });
  }
}
