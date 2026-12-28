// 小程序业务接口回归：模拟 wx.request，加载真实 utils/api.js，请求真实后端
const http = require('http');
const path = require('path');
const CFG = require('./config');
const { check, summary } = require('./lib');

const storage = new Map([['token', '']]);

global.wx = {
  getStorageSync: k => storage.get(k) || '',
  setStorageSync: (k, v) => storage.set(k, v),
  request: opt => new Promise((resolve, reject) => {
    let url = opt.url.startsWith('http') ? opt.url : CFG.BASE_URL + opt.url;
    let body = null;
    const method = (opt.method || 'GET').toUpperCase();
    if (opt.data && Object.keys(opt.data).length) {
      if (method === 'GET') {
        url += (url.includes('?') ? '&' : '?') + Object.keys(opt.data)
          .map(k => encodeURIComponent(k) + '=' + encodeURIComponent(opt.data[k])).join('&');
      } else {
        body = Object.keys(opt.data)
          .map(k => encodeURIComponent(k) + '=' + encodeURIComponent(opt.data[k])).join('&');
      }
    }
    const headers = Object.assign({}, opt.header || {});
    if (storage.get('token')) headers['Authorization'] = 'Bearer ' + storage.get('token');
    if (body) headers['Content-Length'] = Buffer.byteLength(body);
    const u = new URL(url);
    const req = http.request({
      hostname: u.hostname,
      port: u.port,
      path: u.pathname + u.search,
      method,
      headers
    }, res => {
      let raw = '';
      res.setEncoding('utf8');
      res.on('data', c => raw += c);
      res.on('end', () => {
        let data = raw;
        try { data = JSON.parse(raw); } catch (e) {}
        const out = { statusCode: res.statusCode, data };
        opt.success && opt.success(out);
        resolve(out);
      });
    });
    req.on('error', reject);
    if (body) req.write(body);
    req.end();
  })
};

const api = require(path.join(CFG.WECHAT_ROOT, 'utils', 'api.js'));

(async () => {
  try {
    const login = await api.login('student1', '123456');
    const token = login && login.data && login.data.token;
    storage.set('token', token);
    check('小程序登录接口返回令牌', !!(login && login.success === true && token && token.length > 100),
      'success=' + (login && login.success) + ', token长度=' + (token || '').length);

    const cases = [
      ['轮播图', () => api.getCarouselImages()],
      ['板块列表', () => api.getClubList({})],
      ['活动列表', () => api.getActivityList({ studentId: 1, pageNumber: 1, pageSize: 10 })],
      ['资讯列表', () => api.getNewsList({})],
      ['公告列表', () => api.getAnnouncementList({})],
      ['板块分类', () => api.getAllClubCategories()],
      ['论坛帖子', () => api.getForumPostList({ clubId: 1, studentId: 1, pageNumber: 1, pageSize: 10 })],
      ['个人资料', () => api.getUserProfile(1)],
      ['我的申请', () => api.getMyApplications(1)],
      ['我的评论', () => api.getMyReplyList({ studentId: 1 })]
    ];

    for (const [name, fn] of cases) {
      try {
        const r = await fn();
        const data = r && r.data;
        const size = Array.isArray(data) ? data.length : (data && typeof data === 'object' ? Object.keys(data).length : 0);
        check('业务接口: ' + name, !!(r && r.success === true),
          'success=' + (r && r.success) + ', data=' + size + (r && r.message ? ', message=' + r.message : ''));
      } catch (e) {
        check('业务接口: ' + name, false, e.message);
      }
    }
  } catch (e) {
    check('小程序业务接口回归执行未抛异常', false, e.message);
  }
  process.exit(summary() ? 0 : 1);
})();
