# 党建知识学习平台 - 微信小程序端

## 项目介绍

微信小程序端是「党建知识学习平台」的移动端，面向学生用户提供党建资讯、公告、板块与活动浏览、论坛交流、题库练习与在线答题等功能。与 Web 管理端共用同一套 Spring Boot 后端和 MySQL 数据库，同一账号可在两端登录。

## 功能特性

### 1. 用户认证

- **登录**（`pages/login/login`）：调用 `/api/wechat/login`，以学生身份登录
- **注册**（`pages/register/register`）：用户名 + 密码 + 确认密码，注册成功后返回登录
- **修改密码**（`pages/changePassword/changePassword`）、**编辑资料**（`pages/changeProfile/changeProfile`）
- 登录成功后保存 `userInfo` 与 `token`；未登录访问受限页面自动跳转登录页
- 业务请求在请求头注入 `Authorization: Bearer <token>`，上传接口（`wx.uploadFile`）同样携带鉴权头

### 2. 党建学习

- **首页**（`pages/index/index`）：轮播图、咨询/公告入口等
- **题库中心**（`pages/qindex/qindex`）：题库列表，进入答题
- **在线答题**（`pages/exam/exam`）：单题作答、上一题/下一题、提交判分；支持单选、多选、判断
- **成绩页**（`pages/result/result`）：展示本次得分与评级
- **答题历史**（`pages/history/history`）：历史记录列表
- **答题详情**（`pages/detail/detail`）：逐题查看作答结果、正确答案与解析（错题集）

### 3. 校园与党建活动

- **板块**（`pages/club/club`、`pages/clubDetail/clubDetail`）、**我的板块**（`pages/myClubs/myClubs`）
- **活动**（`pages/activity/activity`、`pages/activityDetail/activityDetail`）
- **论坛**（`pages/forum/forum`、`pages/forumDetail/forumDetail`、`pages/myReplies/myReplies`）
- **资讯与公告**（`pages/news/news`、`pages/newsDetail/newsDetail`、`pages/announcement/announcement`、`pages/announcementDetail/announcementDetail`）
- **申请**（`pages/clubApplication/clubApplication`、`pages/clubEstablishment/clubEstablishment`）
- **我的**（`pages/mine/mine`）

> 小程序端以学生身份使用；负责人和管理员请使用 Web 管理端。

### 4. 页面清单

共 26 个页面，已在 `app.json` 中注册：

```
login / register / index / qindex / exam / result / history / detail
club / clubDetail / myClubs / activity / activityDetail
forum / forumDetail / myReplies
news / newsDetail / announcement / announcementDetail
clubApplication / clubEstablishment / changePassword / changeProfile / mine / logs
```

## 技术栈

- 微信小程序原生框架（JavaScript / WXML / WXSS）
- RESTful API，统一在 `utils/api.js` 中封装
- 本地存储：`wx.getStorageSync` / `wx.setStorageSync`（`token`、`userInfo`）

## 项目结构

```
wechat/
├── pages/                 # 26 个页面，每页含 .wxml / .js / .wxss / .json
├── utils/
│   ├── api.js             # 接口与上传封装，统一注入 Bearer token
│   └── util.js            # 工具函数
├── app.js                 # 应用入口与登录态检查
├── app.json               # 页面注册与 tabBar（首页 / 板块 / 活动 / 题库 / 我的）
├── app.wxss               # 全局样式
├── project.config.json    # 开发者工具项目配置
└── README.md
```

## 运行说明

1. 先启动 MySQL 与后端服务（默认 `http://localhost:18007`，启动方式见仓库根目录 README）；
2. 打开微信开发者工具，导入 `wechat/` 目录；
3. 将 `project.config.json` 中的 `appid` 替换为自己的小程序 AppID 或测试号 AppID；
4. 开发者工具中勾选「不校验合法域名」（本地联调）；
5. 后端地址在 `utils/api.js` 中修改：

```javascript
const BASE_URL = 'http://localhost:18007/api';
```

如使用真机调试，请将 `BASE_URL` 改为局域网或公网可访问的后端地址。

## 接口说明

### 登录

```
POST /api/wechat/login
Content-Type: application/x-www-form-urlencoded

username=xxx&password=xxx
```

响应 `data` 包含 `userId`、`username`、`role`、`token`。

### 注册

```
POST /api/wechat/register
Content-Type: application/x-www-form-urlencoded

username=xxx&password=xxx
```

注册用户角色固定为「学生」，用户名不能重复。

### 鉴权约定

除登录、注册等白名单接口外，其余接口需携带：

```
Authorization: Bearer <token>
```

令牌缺失或失效时返回 HTTP 401。`utils/api.js` 中的通用请求和 4 个上传方法（头像、板块 Logo、论坛图片、论坛视频）均已注入该请求头。

### 主要业务接口

- 登录 / 注册：`/api/wechat/login`、`/api/wechat/register`
- 学生端：`/api/student/*`（板块、活动、公告、资讯、论坛、资料、申请、评论、上传等）
- 题库与答题：选题库、开始答题、提交答案、历史记录、答题详情
- 完整接口清单见 `utils/api.js`

## 数据存储

```javascript
// 登录成功后
wx.setStorageSync('userInfo', { userId, username, role, ... });
wx.setStorageSync('token', token);

// 退出登录
wx.removeStorageSync('userInfo');
wx.removeStorageSync('token');
```

## 常见问题

**Q1：如何修改后端服务器地址？**
修改 `utils/api.js` 中的 `BASE_URL`。

**Q2：请求返回 401？**
确认已登录且本地存有 `token`；若修改了后端 `JWT_SECRET` 或令牌已过期，需要重新登录。

**Q3：真机预览请求失败？**
真机无法访问 `localhost`，请改为局域网 IP 或公网地址，并在开发者工具/小程序后台配置合法域名，本地调试可继续关闭域名校验。

**Q4：支持哪些身份？**
小程序端仅支持学生身份登录；负责人、管理员通过 Web 管理端登录。

## 许可证

本项目采用仓库根目录的 [MIT License](../LICENSE) 开源。
