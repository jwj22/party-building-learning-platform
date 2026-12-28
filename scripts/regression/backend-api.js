// 后端接口回归：鉴权与白名单、错误路径、跨域、上传鉴权、答题判分与越权
const http = require('http');
const cfg = require('./config');
const { sql, check, section, summary } = require('./lib');

const ORIGIN = cfg.API_ORIGIN;
const createdRecordIds = [];

function request(method, path, opts = {}) {
  return new Promise((resolve, reject) => {
    const base = new URL(ORIGIN);
    const headers = Object.assign({}, opts.headers || {});
    let body = null;
    if (opts.json !== undefined) {
      body = Buffer.from(JSON.stringify(opts.json));
      headers['Content-Type'] = 'application/json';
    } else if (opts.form !== undefined) {
      body = Buffer.from(new URLSearchParams(opts.form).toString());
      headers['Content-Type'] = 'application/x-www-form-urlencoded';
    } else if (opts.raw !== undefined) {
      body = Buffer.isBuffer(opts.raw) ? opts.raw : Buffer.from(opts.raw);
    }
    if (body) headers['Content-Length'] = Buffer.byteLength(body);
    const req = http.request({
      hostname: base.hostname,
      port: base.port,
      path,
      method,
      headers
    }, res => {
      let raw = '';
      res.setEncoding('utf8');
      res.on('data', c => raw += c);
      res.on('end', () => {
        let json = null;
        try { json = JSON.parse(raw); } catch (e) {}
        resolve({ status: res.statusCode, headers: res.headers, text: raw, json });
      });
    });
    req.on('error', reject);
    if (body) req.write(body);
    req.end();
  });
}

async function login(username, password, role) {
  const res = await request('POST', '/api/login', { form: { username, password, role } });
  return res;
}

function auth(token) {
  return { Authorization: 'Bearer ' + token };
}

function multipartBody(boundary, filename) {
  const parts = [
    '--' + boundary,
    'Content-Disposition: form-data; name="userId"',
    '',
    '1',
    '--' + boundary,
    'Content-Disposition: form-data; name="file"; filename="' + filename + '"',
    'Content-Type: text/plain',
    '',
    'hi',
    '--' + boundary + '--',
    ''
  ];
  return Buffer.from(parts.join('\r\n'));
}

(async () => {
  try {
    section('测试账号与登录');
    const accountsRes = await request('POST', '/api/getTestAccounts');
    const accounts = (accountsRes.json && accountsRes.json.data && accountsRes.json.data.accounts) || {};
    check('测试账号接口返回三类角色',
      accountsRes.status === 200 && ['学生', '负责人', '管理员'].every(k => accounts[k] && accounts[k].username),
      '角色=' + Object.keys(accounts).join('/'));

    const loginRes = await login('student1', '123456', '学生');
    const token = loginRes.json && loginRes.json.data && loginRes.json.data.token;
    check('正确凭据登录成功并签发 JWT',
      loginRes.status === 200 && loginRes.json.success === true && !!token && token.length > 100 && loginRes.json.data.role === '学生',
      'token长度=' + (token || '').length + ', userId=' + (loginRes.json && loginRes.json.data && loginRes.json.data.userId));

    const badLogin = await login('student1', 'wrongpass', '学生');
    check('错误密码登录被拒且不返回令牌',
      badLogin.status === 200 && badLogin.json && badLogin.json.success === false && !(badLogin.json.data && badLogin.json.data.token),
      badLogin.json && badLogin.json.message);

    section('鉴权与错误分发');
    const noToken = await request('GET', '/api/answer/history');
    check('受保护接口无令牌返回 401',
      noToken.status === 401 && /token/i.test(noToken.text),
      'HTTP ' + noToken.status + ' ' + noToken.text.slice(0, 60));

    const withToken = await request('GET', '/api/answer/history', { headers: auth(token) });
    check('带令牌访问受保护接口成功',
      withToken.status === 200 && withToken.json && withToken.json.code === 200 && Array.isArray(withToken.json.data),
      'HTTP ' + withToken.status);

    const wrongMethod = await request('GET', '/api/getTestAccounts');
    check('错误请求方法返回 405 而非 401', wrongMethod.status === 405, 'HTTP ' + wrongMethod.status);

    const missingParam = await request('POST', '/api/login', { form: { username: 'student1', password: '123456' } });
    check('缺少必填参数返回 400 而非 401', missingParam.status === 400, 'HTTP ' + missingParam.status);

    section('跨域规则');
    const preflightOk = await request('OPTIONS', '/api/answer/history', {
      headers: {
        Origin: 'http://localhost:8080',
        'Access-Control-Request-Method': 'POST',
        'Access-Control-Request-Headers': 'authorization,content-type'
      }
    });
    check('跨域预检放行本地前端来源',
      preflightOk.status === 200 && preflightOk.headers['access-control-allow-origin'] === 'http://localhost:8080',
      'HTTP ' + preflightOk.status + ' ACAO=' + preflightOk.headers['access-control-allow-origin']);

    const preflightBad = await request('OPTIONS', '/api/answer/history', {
      headers: {
        Origin: 'http://evil.example',
        'Access-Control-Request-Method': 'POST'
      }
    });
    check('跨域预检拒绝陌生来源',
      preflightBad.status === 403 && !preflightBad.headers['access-control-allow-origin'],
      'HTTP ' + preflightBad.status);

    section('上传接口鉴权');
    const boundary = '----regression' + Date.now();
    const uploadHeaders = { 'Content-Type': 'multipart/form-data; boundary=' + boundary };
    const uploadNoToken = await request('POST', '/api/uploadAvatar', {
      headers: uploadHeaders,
      raw: multipartBody(boundary, 't.txt')
    });
    check('上传接口无令牌返回 401', uploadNoToken.status === 401, 'HTTP ' + uploadNoToken.status);

    const uploadWithToken = await request('POST', '/api/uploadAvatar', {
      headers: Object.assign({}, uploadHeaders, auth(token)),
      raw: multipartBody(boundary, 't.txt')
    });
    check('上传接口带令牌通过鉴权进入业务校验',
      uploadWithToken.status === 200 && uploadWithToken.json && uploadWithToken.json.success === false &&
        uploadWithToken.json.message === '请上传图片文件',
      'HTTP ' + uploadWithToken.status + ' ' + (uploadWithToken.json && uploadWithToken.json.message));

    section('答题创建、越权与判分');
    const qrows = sql('SELECT id,type,answer,score FROM question WHERE bankId=1 ORDER BY id')
      .split('\n').filter(Boolean).map(l => l.split('\t').map(x => x.trim()));
    const expectedTotal = qrows.reduce((s, r) => s + Number(r[3]), 0);
    const answerMap = {};
    for (const [id, type, answer] of qrows) {
      if (type === '1') answerMap[id] = answer;
      else if (type === '2') answerMap[id] = answer.split(',').reverse().join(','); // 乱序验证多选忽略顺序
      else answerMap[id] = answer.toLowerCase(); // 小写验证判断题忽略大小写
    }

    const startRes = await request('POST', '/api/answer/start', {
      headers: auth(token),
      json: { bankId: 1 }
    });
    const record1 = startRes.json && startRes.json.data;
    if (record1) createdRecordIds.push(record1);
    check('开始答题创建记录',
      startRes.status === 200 && startRes.json.code === 200 && typeof record1 === 'number' && record1 > 0 &&
        sql('SELECT CONCAT(userId,"/",status) FROM answer_record WHERE id=' + record1) === '1/0',
      'recordId=' + record1);

    const otherLogin = await login('clubpresident2', '123456', '负责人');
    const otherToken = otherLogin.json && otherLogin.json.data && otherLogin.json.data.token;
    const foreignSubmit = await request('POST', '/api/answer/submit', {
      headers: auth(otherToken),
      json: { recordId: record1, answerMap: {} }
    });
    check('他人提交非本人答题记录被拒',
      foreignSubmit.status === 200 && foreignSubmit.json && foreignSubmit.json.code === 500 &&
        /无权限/.test(foreignSubmit.json.msg || '') &&
        sql('SELECT status FROM answer_record WHERE id=' + record1) === '0',
      foreignSubmit.json && foreignSubmit.json.msg);

    const submitRes = await request('POST', '/api/answer/submit', {
      headers: auth(token),
      json: { recordId: record1, answerMap }
    });
    const score = submitRes.json && submitRes.json.data;
    check('全对提交（多选乱序、判断小写）判满分',
      submitRes.status === 200 && submitRes.json.code === 200 && score &&
        score.userScore === expectedTotal && score.totalScore === expectedTotal,
      'userScore=' + (score && score.userScore) + ', totalScore=' + (score && score.totalScore) + ', 预期=' + expectedTotal);

    const resubmit = await request('POST', '/api/answer/submit', {
      headers: auth(token),
      json: { recordId: record1, answerMap }
    });
    check('重复提交同一记录被拒',
      resubmit.status === 200 && resubmit.json && resubmit.json.code === 500 && /已提交/.test(resubmit.json.msg || ''),
      resubmit.json && resubmit.json.msg);

    const detailRes = await request('GET', '/api/answer/detail/' + record1, { headers: auth(token) });
    const details = (detailRes.json && detailRes.json.data) || [];
    check('答题详情返回全部题目且判对',
      detailRes.status === 200 && detailRes.json.code === 200 && details.length === qrows.length &&
        details.every(d => d.isCorrect === 1) &&
        details.reduce((s, d) => s + Number(d.score), 0) === expectedTotal,
      '明细数=' + details.length + ', 得分合计=' + details.reduce((s, d) => s + Number(d.score), 0));

    const historyRes = await request('GET', '/api/answer/history', { headers: auth(token) });
    const historyList = (historyRes.json && historyRes.json.data) || [];
    const found = historyList.find(r => r.id === record1);
    check('答题历史包含本次记录且状态为已提交',
      historyRes.status === 200 && !!found && found.status === 1 && found.userScore === expectedTotal,
      found ? ('recordId=' + found.id + ', userScore=' + found.userScore + ', bankName=' + found.bankName) : '未找到记录');

    section('空答案判分');
    const startRes2 = await request('POST', '/api/answer/start', {
      headers: auth(token),
      json: { bankId: 1 }
    });
    const record2 = startRes2.json && startRes2.json.data;
    if (record2) createdRecordIds.push(record2);
    const emptyRes = await request('POST', '/api/answer/submit', {
      headers: auth(token),
      json: { recordId: record2, answerMap: {} }
    });
    const emptyScore = emptyRes.json && emptyRes.json.data;
    check('空答案提交得 0 分且总分正确',
      emptyRes.status === 200 && emptyRes.json.code === 200 && emptyScore &&
        emptyScore.userScore === 0 && emptyScore.totalScore === expectedTotal,
      'recordId=' + record2 + ', userScore=' + (emptyScore && emptyScore.userScore) + ', totalScore=' + (emptyScore && emptyScore.totalScore));
  } catch (e) {
    check('后端接口回归执行未抛异常', false, e.message);
  } finally {
    if (createdRecordIds.length) {
      const ids = createdRecordIds.join(',');
      sql('DELETE FROM answer_detail WHERE recordId IN (' + ids + '); DELETE FROM answer_record WHERE id IN (' + ids + ');');
      const left = sql('SELECT COUNT(*) FROM answer_record WHERE id IN (' + ids + ');');
      console.log('已清理测试答题记录 recordId=' + ids + '，残留=' + left);
    }
  }
  process.exit(summary() ? 0 : 1);
})();
