// 小程序页面运行时回归：在 Node 中加载真实页面 JS，请求真实后端
const http = require('http');
const path = require('path');

const CFG = require('./config');
const { sql, check, summary } = require('./lib');

const WX_ROOT = CFG.WECHAT_ROOT;
const BASE = CFG.BASE_URL;

const storage = new Map();
const nav = [];
const toasts = [];
const modals = [];
const reqLog = [];
let pendingModal = null;

function httpReq(method, url, data, contentType, extraHeaders) {
  return new Promise((resolve, reject) => {
    let full = url;
    let body = null;
    if (data && Object.keys(data).length > 0) {
      if (method === 'GET') {
        const q = Object.keys(data).map(k => encodeURIComponent(k) + '=' + encodeURIComponent(data[k])).join('&');
        full += (full.includes('?') ? '&' : '?') + q;
      } else if (contentType && contentType.includes('x-www-form-urlencoded')) {
        body = Object.keys(data).map(k => encodeURIComponent(k) + '=' + encodeURIComponent(data[k])).join('&');
      } else {
        body = JSON.stringify(data);
      }
    }
    const u = new URL(full);
    const headers = Object.assign({}, extraHeaders || {});
    if (body) {
      headers['Content-Type'] = contentType || 'application/json';
      headers['Content-Length'] = Buffer.byteLength(body);
    }
    const r = http.request({ hostname: u.hostname, port: u.port, path: u.pathname + u.search, method, headers }, res => {
      let raw = '';
      res.setEncoding('utf8');
      res.on('data', c => raw += c);
      res.on('end', () => {
        let parsed = raw;
        try { parsed = JSON.parse(raw); } catch (e) {}
        resolve({ statusCode: res.statusCode, data: parsed });
      });
    });
    r.on('error', reject);
    if (body) r.write(body);
    r.end();
  });
}

global.wx = {
  getStorageSync: k => storage.has(k) ? storage.get(k) : '',
  setStorageSync: (k, v) => storage.set(k, v),
  removeStorageSync: k => storage.delete(k),
  request: async opt => {
    const token = storage.get('token');
    const header = Object.assign({ 'content-type': 'application/json' }, opt.header || {});
    if (token && !header['Authorization']) header['Authorization'] = 'Bearer ' + token;
    const url = opt.url.startsWith('http') ? opt.url : BASE + opt.url;
    const method = (opt.method || 'GET').toUpperCase();
    const res = await httpReq(method, url, opt.data || {}, header['content-type'], header);
    reqLog.push({ method, url: url.replace(BASE, ''), status: res.statusCode, code: res.data && res.data.code });
    opt.success && opt.success(res);
    return res;
  },
  showToast: o => toasts.push(o),
  showLoading: o => toasts.push({ loading: o && o.title }),
  hideLoading: () => toasts.push({ hideLoading: true }),
  showModal: o => { modals.push(o); pendingModal = o; },
  switchTab: o => nav.push('switchTab:' + o.url),
  navigateTo: o => nav.push('navigateTo:' + o.url),
  redirectTo: o => nav.push('redirectTo:' + o.url),
  navigateBack: () => nav.push('navigateBack'),
  getSystemInfoSync: () => ({ windowWidth: 375, windowHeight: 667, platform: 'devtools' })
};

let capturedApp = null;
let capturedPage = null;
global.App = cfg => { capturedApp = cfg; };
global.Page = cfg => { capturedPage = cfg; };

function setPath(obj, key, value) {
  const parts = key.split('.');
  let cur = obj;
  for (let i = 0; i < parts.length - 1; i++) {
    const p = parts[i];
    if (!cur[p]) cur[p] = /^\d+$/.test(parts[i + 1]) ? [] : {};
    cur = cur[p];
  }
  cur[parts[parts.length - 1]] = value;
}

function instantiate(cfg) {
  const inst = Object.assign({}, cfg, { data: JSON.parse(JSON.stringify(cfg.data || {})) });
  inst.setData = function (patch) {
    for (const k of Object.keys(patch)) setPath(this.data, k, patch[k]);
  };
  return inst;
}

function loadPage(rel) {
  capturedPage = null;
  const full = path.join(WX_ROOT, rel);
  delete require.cache[require.resolve(full)];
  require(full);
  if (!capturedPage) throw new Error('Page() 未捕获: ' + rel);
  return instantiate(capturedPage);
}

const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  let createdRecord = null;
  const createdRecords = [];
  try {
    // 0. app.js 未登录跳转
    capturedApp = null;
    require(path.join(WX_ROOT, 'app.js'));
    capturedApp.onLaunch();
    check('app.js 未登录跳转登录页', nav.includes('redirectTo:/pages/login/login'), nav.join(' ; '));

    // 1. login.js 表单校验
    const loginPage = loadPage('pages/login/login.js');
    loginPage.data.loginForm = { username: '', password: '' };
    loginPage.handleLogin();
    check('登录表单空值校验', loginPage.data.errorMessage === '请填写用户名和密码', loginPage.data.errorMessage);
    loginPage.data.loginForm = { username: 'ab', password: '123456' };
    loginPage.handleLogin();
    check('登录用户名长度校验', loginPage.data.errorMessage === '用户名至少3个字符', loginPage.data.errorMessage);
    loginPage.data.loginForm = { username: 'student1', password: '123' };
    loginPage.handleLogin();
    check('登录密码长度校验', loginPage.data.errorMessage === '密码至少6个字符', loginPage.data.errorMessage);

    // 2. login.js 真实登录
    loginPage.data.loginForm = { username: 'student1', password: '123456' };
    loginPage.handleLogin();
    await sleep(800);
    const token = storage.get('token');
    const userInfo = storage.get('userInfo');
    check('小程序登录成功并写入 token/userInfo', token && token.length > 100 && userInfo && userInfo.userId,
      'token_len=' + (token || '').length + ', userId=' + (userInfo && userInfo.userId));
    check('登录后 switchTab 到首页', nav.includes('switchTab:/pages/index/index'), nav.slice(-2).join(' ; '));

    // 3. qindex.js 题库列表
    const qindex = loadPage('pages/qindex/qindex.js');
    qindex.onLoad();
    await sleep(300);
    check('题库列表加载', qindex.data.bankList.length >= 3, '题库数=' + qindex.data.bankList.length);
    qindex.goToExam({ currentTarget: { dataset: { id: 1 } } });
    check('题库点击进入答题页', nav.includes('navigateTo:/pages/exam/exam?bankId=1'), nav.slice(-1)[0]);

    // 4. exam.js 开始答题
    const exam = loadPage('pages/exam/exam.js');
    exam.onLoad({ bankId: '1' });
    await sleep(400);
    createdRecord = exam.data.recordId;
    createdRecords.push(createdRecord);
    const qs = exam.data.questions;
    check('start 创建答题记录并存入 lastRecordId', createdRecord > 0 && storage.get('lastRecordId') === createdRecord,
      'recordId=' + createdRecord);
    check('题目列表解析 JSON 选项', qs.length === 6 && qs.every(q => Array.isArray(q.options) && q.options.length > 0),
      '题目数=' + qs.length);

    // 5. 逐题模拟用户作答（按 WXML radio/checkbox 的 value 语义）
    const ansRows = sql('SELECT id,type,answer,score FROM question WHERE bankId=1 ORDER BY id').split('\n')
      .filter(Boolean).map(l => l.split('\t'));
    const answerByType = {};
    for (const [id, type, answer] of ansRows) answerByType[id] = { type, answer };

    for (let i = 0; i < qs.length; i++) {
      const q = qs[i];
      exam.setData({ currentIndex: i });
      const meta = answerByType[q.id];
      let evtValue;
      if (q.type === 1) {
        evtValue = q.options.find(o => o.charAt(0) === meta.answer);
      } else if (q.type === 2) {
        const letters = meta.answer.split(',');
        evtValue = q.options.filter(o => letters.includes(o.charAt(0)));
      } else {
        evtValue = meta.answer.toUpperCase(); // WXML 判断题 radio 固定 T/F
      }
      exam.onAnswerChange({ currentTarget: { dataset: { qid: q.id } }, detail: { value: evtValue } });
    }
    check('onAnswerChange 用户答案写入 userAnswers', Object.keys(exam.data.userAnswers).length === 6,
      JSON.stringify(exam.data.userAnswers));
    exam.prev();
    check('上一题导航', exam.data.currentIndex === 4, 'index=' + exam.data.currentIndex);
    exam.next();
    check('下一题导航', exam.data.currentIndex === 5, 'index=' + exam.data.currentIndex);

    // 6. 提交试卷
    exam.submitExam();
    await sleep(400);
    const toResult = nav.find(n => n.startsWith('redirectTo:/pages/result/result'));
    const expectedTotal = ansRows.reduce((s, r) => s + Number(r[3]), 0);
    check('提交判分并跳转成绩页', !!toResult && toResult.includes('userScore=' + expectedTotal) && toResult.includes('totalScore=' + expectedTotal),
      (toResult || '无跳转') + ', 期望满分=' + expectedTotal);

    // 7. result.js 评级与查看明细
    const resultPage = loadPage('pages/result/result.js');
    resultPage.onLoad({ userScore: String(expectedTotal), totalScore: String(expectedTotal) });
    check('成绩页满分评级', resultPage.data.gradeText === '太棒了！满分！', resultPage.data.gradeText);
    resultPage.viewDetail();
    check('成绩页跳转错题详情', nav.includes('navigateTo:/pages/detail/detail?recordId=' + createdRecord), nav.slice(-1)[0]);

    // 8. history.js 历史记录
    const history = loadPage('pages/history/history.js');
    history.onShow();
    await sleep(300);
    const found = history.data.historyList.find(x => x.id === createdRecord);
    check('历史页包含本次答题且时间已格式化', !!found && /\d{4}-\d{1,2}-\d{1,2} \d{1,2}:\d{1,2}/.test(found.startTime),
      found ? ('startTime=' + found.startTime + ', userScore=' + found.userScore) : '未找到记录');

    // 9. detail.js 答题明细
    const detail = loadPage('pages/detail/detail.js');
    detail.onLoad({ recordId: String(createdRecord) });
    await sleep(300);
    check('详情页展示判分明细', detail.data.detailList.length === 6 && detail.data.detailList.every(d => d.isCorrect === 1),
      '明细数=' + detail.data.detailList.length);

    // 10. 未答完提交弹窗 + 部分错答评级 + 错题回看
    const exam2 = loadPage('pages/exam/exam.js');
    exam2.onLoad({ bankId: '1' });
    await sleep(400);
    if (exam2.data.recordId) createdRecords.push(exam2.data.recordId);
    const qs2 = exam2.data.questions;
    for (let i = 0; i < qs2.length - 1; i++) {
      const q = qs2[i];
      exam2.setData({ currentIndex: i });
      const meta = answerByType[q.id];
      let v;
      if (q.type === 1) v = q.options.find(o => o.charAt(0) === (i === 0 ? 'Z' : meta.answer));
      else if (q.type === 2) {
        const letters = meta.answer.split(',');
        v = q.options.filter(o => letters.includes(o.charAt(0)));
      } else v = meta.answer.toUpperCase();
      exam2.onAnswerChange({ currentTarget: { dataset: { qid: q.id } }, detail: { value: v } });
    }
    exam2.submitExam();
    check('未答完提交弹出确认框', modals.length > 0 && modals[modals.length - 1].content.includes('还有 1 题未答'),
      modals.length ? modals[modals.length - 1].content : '无弹窗');
    pendingModal.success({ confirm: true });
    await sleep(400);
    const partialExpected = expectedTotal - Number(ansRows[0][3]) - Number(ansRows[ansRows.length - 1][3]);
    const toResult2 = nav.filter(n => n.startsWith('redirectTo:/pages/result/result')).pop();
    check('部分错答提交得分正确', !!toResult2 && toResult2.includes('userScore=' + partialExpected),
      (toResult2 || '无跳转') + ', 期望=' + partialExpected);
    const result2 = loadPage('pages/result/result.js');
    result2.onLoad({ userScore: String(partialExpected), totalScore: String(expectedTotal) });
    check('成绩页良好评级(75%)', result2.data.gradeText === '良好', result2.data.gradeText);
    const wrongDetail = loadPage('pages/detail/detail.js');
    wrongDetail.onLoad({ recordId: String(exam2.data.recordId) });
    await sleep(300);
    const wrong = wrongDetail.data.detailList.filter(d => d.isCorrect === 0);
    check('错题详情标记并回显正确答案', wrong.length === 2 && wrong.every(d => !!d.correctAnswer),
      '错题数=' + wrong.length + ', 正确答案=' + wrong.map(d => d.correctAnswer).join('/'));

    // 11. 异常路径：错误密码登录
    storage.delete('token');
    storage.delete('userInfo');
    const loginBad = loadPage('pages/login/login.js');
    loginBad.data.loginForm = { username: 'student1', password: 'wrongpass' };
    loginBad.handleLogin();
    await sleep(300);
    check('错误密码登录被拒', !!loginBad.data.errorMessage && !storage.get('token'), loginBad.data.errorMessage);

    console.log('\n请求日志 (' + reqLog.length + ' 条):');
    reqLog.forEach(r => console.log('  ' + r.method + ' ' + r.url + ' -> ' + r.status + (r.code !== undefined ? ' code=' + r.code : '')));
  } finally {
    if (createdRecords.length) {
      const ids = createdRecords.join(',');
      sql('DELETE FROM answer_detail WHERE recordId IN (' + ids + '); DELETE FROM answer_record WHERE id IN (' + ids + ');');
      console.log('已清理测试答题记录 recordId=' + ids);
    }
  }
  process.exit(summary() ? 0 : 1);
})();
