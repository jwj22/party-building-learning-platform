// 回归脚本共享配置：优先读取环境变量，未设置时从后端 application.yml 推导，避免脚本再抄一份凭据
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..', '..');
const APPLICATION_YML = path.join(ROOT, 'back-end', 'src', 'main', 'resources', 'application.yml');
const LOCAL_YML = path.join(ROOT, 'back-end', 'src', 'main', 'resources', 'application-local.yml');

function readYml(file) {
  try {
    return fs.readFileSync(file, 'utf8');
  } catch (e) {
    return '';
  }
}

function pickEnv(name, fallback) {
  const v = process.env[name];
  return v === undefined || v === '' ? fallback : v;
}

const yml = readYml(APPLICATION_YML);
const localYml = readYml(LOCAL_YML);
const serverPortMatch = yml.match(/^\s{2}port:\s*(\d+)/m);
const dsUrlMatch = yml.match(/url:\s*jdbc:mysql:\/\/([^:/\s]+):(\d+)\/([^?\s]+)/);
const dsUserMatch = yml.match(/^\s+username:\s*(\S+)/m);
const dsPwdMatch = yml.match(/^\s+password:\s*(\S+)/m);

// 解析 yml 中的 ${ENV_VAR:默认值} 占位符
function resolvePlaceholder(raw, fallback) {
  if (!raw) return fallback;
  const m = raw.match(/^\$\{([A-Za-z0-9_]+)(?::([^}]*))?\}$/);
  if (!m) return raw;
  return pickEnv(m[1], m[2] !== undefined ? m[2] : fallback);
}

const serverPort = pickEnv('REGRESSION_SERVER_PORT', serverPortMatch ? serverPortMatch[1] : '18007');

let ymlHost = dsUrlMatch ? dsUrlMatch[1] : '127.0.0.1';
if (ymlHost === 'localhost') ymlHost = '127.0.0.1';

const localPwdMatch = localYml.match(/^\s+password:\s*(\S+)/m);
const pwdRaw = localPwdMatch ? localPwdMatch[1] : (dsPwdMatch ? dsPwdMatch[1] : '');

const mysql = {
  bin: pickEnv('MYSQL_BIN', process.platform === 'win32'
    ? 'C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe'
    : 'mysql'),
  host: pickEnv('MYSQL_HOST', ymlHost),
  port: pickEnv('MYSQL_PORT', dsUrlMatch ? dsUrlMatch[2] : '3307'),
  user: pickEnv('MYSQL_USER', resolvePlaceholder(dsUserMatch ? dsUserMatch[1] : '', 'root')),
  password: pickEnv('MYSQL_PASSWORD', resolvePlaceholder(pwdRaw, '')),
  database: pickEnv('MYSQL_DATABASE', dsUrlMatch ? dsUrlMatch[3] : 'club_activity_system')
};

const apiOrigin = pickEnv('REGRESSION_API_ORIGIN', 'http://127.0.0.1:' + serverPort);

module.exports = {
  ROOT,
  WECHAT_ROOT: path.join(ROOT, 'wechat'),
  API_ORIGIN: apiOrigin,
  BASE_URL: pickEnv('REGRESSION_BASE_URL', apiOrigin + '/api'),
  mysql
};
