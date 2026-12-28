# 党建知识学习平台

面向高校学院党建学习的多端管理系统：**Web 管理端 + 微信小程序端 + Spring Boot 后端**。覆盖党建资讯与公告、板块与活动、论坛交流、题库练习、在线答题、判分与答题记录统计等业务。

GitHub 仓库：<https://github.com/jwj22/party-building-learning-platform>

小程序端截图/演示可自行运行后查看；核心鉴权链路图见 [docs/鉴权链路图.svg](docs/鉴权链路图.svg)。

## 功能概览

### Web 管理端（`front-end/`）

- 三种角色登录：学生、负责人、管理员
- 学生端：板块/活动浏览与报名、论坛发帖回帖、党建资讯与公告、题库答题与历史记录
- 负责人端：板块管理、成员与申请审批、活动与资讯发布
- 管理员端：用户管理、板块与活动管理、公告/资讯/论坛管理、题库与题目管理、答题数据统计（ECharts 图表）

### 微信小程序端（`wechat/`）

- 登录 / 注册 / 修改密码 / 个人资料
- 首页轮播、党建资讯、公告、板块、活动、论坛
- 题库中心、在线答题、成绩评级、答题历史、错题与答案解析
- 我的板块、入团与成立申请等，共 26 个页面

### 后端（`back-end/`）

- 26 个 Controller，覆盖用户、板块、活动、公告、资讯、论坛、题库、答题、统计等模块
- JWT 登录鉴权（HandlerInterceptor + 白名单）、统一 CORS 配置
- 用户密码使用 BCrypt 哈希存储（历史明文密码登录成功后自动升级）
- 答题提交事务控制、文件上传、答题自动判分

## 技术栈

| 端       | 技术                                                                 |
| ------- | ------------------------------------------------------------------ |
| 后端      | Java 8、Spring Boot 2.3.5.RELEASE、MyBatis-Plus、MySQL 8.0、JJWT、BCrypt、Maven |
| Web 管理端 | Vue 2.6、Vue Router 3、Element UI 2.15、Axios、ECharts 5、Vue CLI       |
| 微信小程序端  | 微信小程序原生框架（JavaScript / WXML / WXSS）                                |
| 测试脚本    | Node.js（无第三方依赖，直接请求本地服务与 MySQL）                                    |

## 仓库结构

```
.
├── back-end/                  # Spring Boot 后端服务
├── front-end/                 # Vue 2 Web 管理端
├── wechat/                    # 微信小程序端（说明见 wechat/README.md）
├── structure.sql              # 19 张业务表结构（仅建表）
├── seed.sql                   # 脱敏演示数据（账号、题库、板块、活动、资讯等）
├── docs/                      # 缺陷与修复记录、鉴权链路图与口述稿
├── scripts/regression/        # 52 项回归断言，一键复跑
├── .gitignore
├── LICENSE
└── README.md
```

## 快速开始

### 环境要求

- JDK 8、Maven 3.6+
- Node.js 16+（回归脚本建议 18+）
- MySQL 8.0
- 微信开发者工具（运行小程序时需要）

### 1. 初始化数据库

```sql
CREATE DATABASE club_activity_system DEFAULT CHARSET utf8mb4;
```

```bash
# 1. 建表
mysql -uroot -p club_activity_system < structure.sql
# 2. 导入脱敏演示数据
mysql -uroot -p club_activity_system < seed.sql
```

`seed.sql` 包含 6 个演示账号、4 个题库共 24 道题，以及板块、活动、论坛、资讯、公告等演示数据；不含答题记录，姓名/学号/手机号/邮箱均为虚构测试数据。

演示账号（密码均为 `123456`）：

| 用户名              | 角色  |
| ---------------- | --- |
| `student1`       | 学生  |
| `clubpresident2` | 负责人 |
| `admin1`         | 管理员 |

也可以在 Web 登录页跳转注册页自行注册学生账号；种子数据中另有 `student2`、`student3`、`clubpresident1` 可选用。

### 2. 配置并启动后端

数据库密码不写入仓库：启动前设置环境变量 `MYSQL_PASSWORD`，或写入本地 `back-end/src/main/resources/application-local.yml`（`local` profile 默认激活）：

```yaml
spring:
  datasource:
    password: 你的数据库密码
```

其余配置可在 `back-end/src/main/resources/application.yml` 中按本机环境调整（数据库地址/端口、用户名、文件上传目录 `file.upload.path`）。

```bash
# Windows PowerShell
$env:MYSQL_PASSWORD="你的数据库密码"
cd back-end
mvn spring-boot:run
```

```bash
# macOS / Linux / Git Bash
MYSQL_PASSWORD="你的数据库密码" mvn spring-boot:run
```

常用环境变量：

| 变量                                            | 说明                                | 默认                                                |
| --------------------------------------------- | --------------------------------- | ------------------------------------------------- |
| `MYSQL_PASSWORD`                              | 数据库密码（必填）                         | 空                                                 |
| `MYSQL_USERNAME`                              | 数据库用户名                            | `root`                                            |
| `JWT_SECRET` / `JWT_EXPIRATION`               | JWT 密钥与有效期（生产环境务必设置 `JWT_SECRET`） | 开发默认值 / 86400000                                  |
| `FILE_UPLOAD_PATH` / `FILE_UPLOAD_URL_PREFIX` | 上传文件目录与访问前缀                       | `D:/uploads/` / `http://localhost:18007/uploads/` |

后端默认端口 `18007`；数据库地址与端口直接在 `application.yml` 的 `spring.datasource.url` 中修改。

### 3. 启动 Web 管理端

```bash
cd front-end
npm install
npm run serve
```

访问 `http://localhost:8080`。前端请求地址在 `front-end/src/api/axios.js` 的 `baseURL` 中配置，默认指向 `http://localhost:18007`。

### 4. 运行微信小程序端

1. 打开微信开发者工具，导入 `wechat/` 目录；
2. 将 `wechat/project.config.json` 中的 `appid` 替换为自己的小程序 AppID 或测试号 AppID；
3. 本地联调时在开发者工具中勾选「不校验合法域名」（`urlCheck: false`）；
4. 后端地址在 `wechat/utils/api.js` 的 `BASE_URL` 中配置，默认 `http://localhost:18007/api`。

更多小程序端说明见 [wechat/README.md](wechat/README.md)。

## 回归测试

项目把后端接口、小程序页面链路与小程序业务接口固化为 52 项断言，可一键复跑：

```bash
# 前置：MySQL 与后端已启动
node scripts/regression/run-all.js
```

| 脚本                | 断言数 | 覆盖内容                                  |
| ----------------- | --- | ------------------------------------- |
| `backend-api.js`  | 18  | 登录鉴权、401/405/400、CORS 预检、上传鉴权、答题判分与事务 |
| `wechat-pages.js` | 23  | 未登录跳转、登录校验、题库、答题流程、成绩、历史、详情           |
| `wechat-api.js`   | 11  | 小程序登录与 10 个业务接口                       |

脚本在 `finally` 中清理本次写入的 `answer_record` / `answer_detail` 数据。环境变量、数据库连接推导等细节见 [scripts/regression/README.md](scripts/regression/README.md)。

## 文档

- [docs/缺陷与修复记录.md](docs/缺陷与修复记录.md)：7 项已修缺陷的现象、根因、修复提交与验证结果
- [docs/鉴权链路说明.md](docs/鉴权链路说明.md)：JWT 鉴权链路图配套口述稿与高频追问
- [docs/鉴权链路图.svg](docs/鉴权链路图.svg)：登录签发 → 两端注入 → 放行分叉 → 拦截器校验 → Controller 取 userId

## 已知不足

- 种子数据不含用户上传的图片/视频，相关封面和轮播使用外链占位图。
- 数据源端口、上传目录、前端/小程序接口地址均为本地开发默认值，部署时需修改。
- 暂无单元测试，当前以 52 项回归脚本作为主要质量保障。
- 部分 Controller 仍直接调用 Mapper，日期查询使用 `DATE(startTime)`，数据量大时存在索引失效风险，后续可继续重构。

## 许可证

本项目采用 [MIT License](LICENSE) 开源。
