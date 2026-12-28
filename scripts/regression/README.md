# 回归脚本（scripts/regression）

本目录把项目的手工联调固化为可一键复跑的回归脚本，共 52 项断言，覆盖后端接口、小程序页面链路与小程序业务接口。脚本只读取本地运行中的服务，不改项目源码。

## 前置条件

1. MySQL 已启动（端口 3307，库 `club_activity_system`，已导入 `structure.sql` 与 `seed.sql`，题库 1 为「党史知识竞赛」6 题）。
2. 后端已启动（端口 18007；未启动时先在 `back-end` 执行 `mvn spring-boot:run`）。
3. Node.js 18+，Windows 下 MySQL 客户端默认路径为 `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`。

数据库连接信息与后端端口自动从 `back-end/src/main/resources/application.yml` 推导；需要覆盖时用环境变量：

| 环境变量 | 说明 | 默认 |
|---|---|---|
| `REGRESSION_API_ORIGIN` | 后端地址 | `http://127.0.0.1:18007` |
| `REGRESSION_BASE_URL` | 接口前缀 | `http://127.0.0.1:18007/api` |
| `REGRESSION_SERVER_PORT` | 后端端口 | `18007` |
| `MYSQL_BIN` | mysql 客户端路径 | 本机 MySQL 8.0 安装路径 |
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_USER` / `MYSQL_PASSWORD` / `MYSQL_DATABASE` | 数据库连接 | 取自 `application-local.yml`（本地忽略文件）或 `application.yml` |

## 运行

```bash
# 一键运行全部三组
node scripts/regression/run-all.js

# 或单独运行
node scripts/regression/backend-api.js   # 18 项：接口、鉴权、跨域、上传、判分
node scripts/regression/wechat-pages.js  # 23 项：小程序页面 JS 运行时链路
node scripts/regression/wechat-api.js    # 11 项：小程序业务接口
```

全部通过退出码为 0，任一失败退出码非 0，可直接接入 CI 或提交前检查。

## 覆盖范围

| 脚本 | 覆盖点 |
|---|---|
| `backend-api.js` | 测试账号接口；正确/错误密码登录；无令牌 401 与带令牌 200；错误方法 405、缺参 400 不被误报为 401；跨域预检放行本地来源、拒绝陌生来源；上传接口无令牌 401、带令牌通过鉴权；开始答题建记录；他人代交、重复提交被拒；多选乱序与判断小写判满分；详情、历史数据一致；空答案得 0 分 |
| `wechat-pages.js` | 未登录跳转；登录表单校验与真实登录；题库列表；开始答题；逐题作答与翻页；提交判分与成绩页评级；历史与详情；未答完确认弹窗；部分错答判分；错误密码登录被拒 |
| `wechat-api.js` | 小程序登录接口及 10 个业务接口（轮播图、板块、活动、资讯、公告、分类、论坛、资料、申请、评论） |

## 测试数据清理

- 三个脚本只写入 `answer_record` 与 `answer_detail`，并在 `finally` 中按本次生成的 `recordId` 精确删除，执行失败也会清理。
- 每次运行结束后会打印清理结果与残留计数（应为 0）；上传接口只发送非图片文件，不会落盘。
- 如需手工复核：`SELECT COALESCE(MAX(id),0) FROM answer_record;` 应回到运行前基线（当前为 92）。

## 约定与注意

- `wechat-pages.js` 直接用真实页面 JS + 模拟 `wx` 运行时跑通链路，不依赖微信开发者工具模拟器；真机与模拟器的界面验证仍需手工完成。
- `scripts/regression/` 属于黑盒回归，不替代后续引入的 JUnit 单元测试（第一周 D5 任务）。
- 接口契约变化（如错误提示文案）时需同步更新对应断言。
