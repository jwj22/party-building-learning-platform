// 一键运行全部回归脚本，任一失败则整体以非 0 退出
const path = require('path');
const { spawnSync } = require('child_process');

const scripts = [
  { label: '后端接口与鉴权回归', file: 'backend-api.js' },
  { label: '小程序页面运行时回归', file: 'wechat-pages.js' },
  { label: '小程序业务接口回归', file: 'wechat-api.js' }
];

let allOk = true;
for (const s of scripts) {
  console.log('\n============================================================');
  console.log('运行: ' + s.label + ' (' + s.file + ')');
  console.log('============================================================');
  const r = spawnSync(process.execPath, [path.join(__dirname, s.file)], { stdio: 'inherit' });
  if (r.status !== 0) {
    allOk = false;
    console.log('>>> 失败: ' + s.label + ' (exit=' + r.status + ')');
  }
}

console.log('\n============================================================');
console.log(allOk ? '全部回归通过' : '回归存在失败项');
process.exit(allOk ? 0 : 1);
