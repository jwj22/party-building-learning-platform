// 回归脚本公共工具：统一断言输出、汇总与数据库访问
const { execFileSync } = require('child_process');
const cfg = require('./config');

const results = [];

function sql(query) {
  return execFileSync(cfg.mysql.bin, [
    '-h', cfg.mysql.host,
    '-P', String(cfg.mysql.port),
    '-u', cfg.mysql.user,
    '-p' + cfg.mysql.password,
    '--get-server-public-key',
    '--default-character-set=utf8mb4',
    '-D', cfg.mysql.database,
    '-N', '-B',
    '-e', query
  ], { stdio: ['ignore', 'pipe', 'ignore'] }).toString('utf8').trim();
}

function check(name, cond, detail) {
  const ok = !!cond;
  results.push({ name, ok });
  console.log((ok ? 'PASS ' : 'FAIL ') + name + (detail ? ' | ' + detail : ''));
  return ok;
}

function section(title) {
  console.log('\n== ' + title + ' ==');
}

function summary() {
  const passed = results.filter(r => r.ok).length;
  const allOk = passed === results.length && results.length > 0;
  console.log('\n汇总: ' + passed + '/' + results.length + ' 通过' + (allOk ? '' : '，存在失败项'));
  return allOk;
}

const sleep = ms => new Promise(r => setTimeout(r, ms));

module.exports = { sql, check, section, summary, sleep };
