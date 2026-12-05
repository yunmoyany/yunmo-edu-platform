<div align="center">

# YunMo Edu · 云墨教务运营平台

**面向教培与实训机构的一体化教务与师资运营管理中台**

![Java](https://img.shields.io/badge/Java-17%2B-172033?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.10-23845A?style=flat-square)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.5-356AE6?style=flat-square)
![Vue 3](https://img.shields.io/badge/Vue-3.5-1F845A?style=flat-square)
![Vite 6](https://img.shields.io/badge/Vite-6.0-356AE6?style=flat-square)
![ECharts 5](https://img.shields.io/badge/ECharts-5.6-172033?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-64748B?style=flat-square)

[运行界面展示](#-运行界面展示) · [系统架构](#-系统架构与技术亮点) · [快速开始与使用指南](#-快速开始与使用指南) · [日常操作说明](#-功能与快捷操作指南) · [API 接口文档](#-后端核心-rest-api-一览) · [常见问题](#-常见问题排查)

</div>

---

## 项目简介

**YunMo Edu（云墨教务运营平台）** 是一款前后端分离的全栈企业级教务与人事管理中台，围绕教培机构日常运营中的 **组织人事、班级排期、学员成长与违纪追踪、多维经营分析、全链路操作审计** 五大核心场景打造。

- **后端（`yunmo-edu-server`）**：基于 Spring Boot 3.2 + MyBatis-Plus 3.5 构建，提供 JWT 无状态鉴权拦截、主子表事务一致性保障、MySQL 原子自增违纪记分、Spring AOP 环绕操作审计切面与阿里云 OSS 文件存储。
- **前端（`yunmo-edu-web`）**：基于 Vue 3 (`<script setup>`) + Vite 6 从零构建极简克制的现代 B 端设计系统（参考 Linear / Vercel 排版规范），内置融合式管理卡片、`Ctrl / ⌘ + K` 全局命令面板、ECharts 多维可视化报表、完整异步骨架屏/空态/错误重试态以及**零数据库一键演示模式**。

---

## 运行界面展示

### 1. 数据工作台（核心 KPI + 多维 ECharts + 最近审计动态）

首屏聚合组织部门、开设班级、在职教职工与在籍学员四项实时指标，搭配部门人员分布柱状图、学员学历环形图、高频快捷入口与 AOP 最新操作流水。

![数据工作台](docs/screenshots/02-dashboard.png)

### 2. 分栏式登录页（真实联调 + 一键演示体验）

桌面端采用 42% 深色品牌展示区 + 右侧表单区布局；支持回车登录、防重复提交锁定，并提供无需启动数据库的**演示模式**入口。

![分栏式登录页](docs/screenshots/01-login.png)

### 3. 班级管理（自动计算排期状态 + 融合式卡片）

筛选区、工具栏、数据表格与底部分页融合为连续卡片；后端 SQL 根据当前日期实时计算「未开班 / 已开班 / 已结课」状态，支持按名称与日期区间检索。

![班级管理](docs/screenshots/03-clazzs.png)

### 4. 学员管理（组合筛选 + 批量删除 + 违纪记分）

支持按姓名、学历、所属班级多条件组合筛选，提供多选批量删除二次确认，以及独立的**违纪记分**弹窗（服务端数据库原子累加违纪次数与扣分）。

![学员管理](docs/screenshots/04-students.png)

### 5. 员工管理（头像 OSS 上传 + 抽屉式动态工作经历）

支持按姓名、性别、入职日期区间查询及批量删除；点击「新增员工 / 编辑」可打开右侧抽屉维护头像（对接阿里云 OSS）并动态增删多段过往工作经历。

![员工管理](docs/screenshots/05-emps.png)

### 6. 数据统计报表（双 ECharts 视图 + 学历结构明细表）

员工与学员统计页面均采用响应式双图布局，图表提供精确数值标注与环形中心汇总，并辅以结构化比例明细表保证信息无障碍可读。

![学员信息统计](docs/screenshots/06-reports-student.png)

### 7. 操作审计日志（Spring AOP 自动采集 + JSON 报文抽屉）

通过 Spring AOP `@Around` 环绕通知自动记录每次业务接口调用的操作人、控制器方法、请求入参、响应结果与耗时（ms），支持抽屉内格式化查看并一键复制 JSON 报文。

![操作审计日志](docs/screenshots/07-logs.png)

---

## 系统架构与技术亮点

```mermaid
flowchart LR
    U["浏览器客户端<br/>Vue 3 + Vite + ECharts"] -->|"/api/* (Vite 代理 + Token 请求头)"| I["TokenInterceptor<br/>JWT HS256 无状态验签"]
    I -->|"校验通过"| C["REST Controllers<br/>Dept / Emp / Clazz / Student / Report / Log"]
    C -.->|"AOP 环绕切面"| A["LogAspect<br/>自动采集入参/出参/耗时"]
    C --> S["Service 层<br/>事务管理 + 业务编排"]
    S --> M["MyBatis-Plus + XML<br/>分页插件 + 联表/统计 SQL"]
    M --> DB[("MySQL 8.0<br/>yunmo_edu")]
    A --> DB
    C -->|"头像上传 /upload"| OSS[("阿里云 OSS")]
```

### 核心工程亮点

| 维度 | 实现细节 |
| --- | --- |
| **无状态认证与安全** | 登录签发 HS256 JWT（12 小时有效），全局拦截器校验请求头 `token`，失效返回 `401` 触发前端自动登出；所有敏感密钥（数据库密码、JWT 密钥、OSS AK/SK）均支持环境变量或本地 `application-local.yml` 注入，仓库零明文凭证。 |
| **主子表事务与隔离日志** | 新增/修改员工时通过 `@Transactional(rollbackFor = Exception.class)` 同步维护 `emp` 与 `emp_expr`；员工业务变更日志通过 `Propagation.REQUIRES_NEW` 独立事务记录，保证业务回滚时日志仍留痕。 |
| **并发安全原子记分** | 学员违纪记分采用 SQL 原子累加 `violation_count = violation_count + 1, violation_score = violation_score + #{score}`，避免高并发场景下的读-改-写覆盖问题。 |
| **非侵入式 AOP 审计** | `LogAspect` 环绕切面统一采集 Controller 调用流水与耗时，并主动排除登录、查日志与修改密码方法，防止日志递归写入或明文密码落库。 |
| **现代 B 端前端架构** | 零厚重框架侵入，自研轻量设计令牌与组件库（弹窗/抽屉/二次确认/Toast/骨架屏/空态/错误重试）；Vite 配置 `vue-vendor` 与 `echarts` 独立分包，主包体积精简。 |

---

## 快速开始与使用指南

本项目提供 **两种运行方式**：如果你只想快速预览完整界面与交互，选 **方式一（30 秒启动）**；如果需要连接 MySQL 体验真实数据持久化和后端联调，选 **方式二**。

### 环境要求

- **方式一（纯前端演示）**：Node.js `18+`（推荐 `20+`）
- **方式二（完整前后端联调）**：JDK `17+`、Maven `3.9+`、MySQL `8.0+`、Node.js `18+`

---

### 方式一：30 秒零配置体验（无需启动数据库）

仅需启动前端工程即可通过内置的**本地演示模式**体验全部 9 个页面的增删改查、违纪扣分、图表联动与审计日志：

```bash
# 1. 克隆仓库
git clone https://github.com/yunmoyan912-lab/yunmo-edu-platform.git
cd yunmo-edu-platform/yunmo-edu-web

# 2. 安装依赖
npm install

# 3. 启动前端开发服务
npm run dev
```

启动后浏览器访问：`http://localhost:5173`
- 点击登录卡片底部的 **「进入演示模式体验全部页面」** 按钮即可免密进入系统；
- 或直接访问 `http://localhost:5173/dashboard?demo=1` 直达演示工作台。

> 演示模式下顶栏会明确展示 `演示模式` 徽标，所有增删改操作仅在当前浏览器内存中模拟生效，刷新后恢复初始数据。

---

### 方式二：完整前后端本地部署与联调

#### 第 1 步：初始化 MySQL 数据库

导入仓库内置的建表与初始数据脚本 [`sql/yunmo_edu.sql`](sql/yunmo_edu.sql)（自动创建 `yunmo_edu` 数据库、7 张业务表及测试数据）：

```bash
mysql -u root -p < sql/yunmo_edu.sql
```

> 也可在 Navicat / DataGrip / MySQL Workbench 中直接打开并运行 `sql/yunmo_edu.sql`。

#### 第 2 步：配置后端凭证（数据库 & 可选 OSS）

复制配置模板为本地私有配置（已在 `.gitignore` 中忽略，不会被提交）：

```bash
cd yunmo-edu-server/src/main/resources
cp application-local.yml.example application-local.yml
```

编辑 `application-local.yml`，填入你的 MySQL 密码（以及可选的阿里云 OSS 凭证，不填不影响除头像上传外的所有功能）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/yunmo_edu?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
    username: root
    password: your_mysql_password

aliyun:
  oss:
    endpoint: https://oss-cn-beijing.aliyuncs.com
    bucketName: your_bucket_name
    region: cn-beijing
    accessKeyId: your_aliyun_access_key_id
    accessKeySecret: your_aliyun_access_key_secret
```

也可以完全通过系统环境变量注入配置：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `SERVER_PORT` | 后端服务端口 | `8080` |
| `DB_URL` | MySQL JDBC 连接串 | `jdbc:mysql://localhost:3306/yunmo_edu?...` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | `1234` |
| `YUNMO_JWT_SECRET` | JWT HS256 签名密钥（Base64） | 内置开发默认密钥 |
| `ALIYUN_OSS_ENDPOINT` / `BUCKET` / `REGION` | 阿里云 OSS 基础配置 | 北京节点示例值 |
| `ALIYUN_OSS_ACCESS_KEY_ID` / `SECRET` | 阿里云 OSS 访问密钥 | 空（需自行配置） |

#### 第 3 步：启动后端服务

```bash
cd yunmo-edu-server
mvn spring-boot:run
```

看到 Tomcat 启动在 `8080` 端口即表示后端就绪。

#### 第 4 步：启动前端并登录联调

```bash
cd yunmo-edu-web
npm install
npm run dev
```

打开浏览器访问 `http://localhost:5173`，使用 `sql/yunmo_edu.sql` 预置的管理员账号登录：

- **默认账号**：`admin`
- **默认密码**：`123456`

前端 Vite 开发服务器已内置代理规则，所有 `/api/*` 请求会自动转发至 `http://localhost:8080`。

---

## 功能与快捷操作指南

| 场景 | 操作方式 |
| --- | --- |
| **全局快速搜索与跳转** | 在任意页面按下 `Ctrl + K`（macOS 为 `⌘ + K`）或点击顶栏搜索框，输入页面名、班级名或员工姓名，使用 `↑ / ↓` 移动、`Enter` 直达并自动带入筛选、`Esc` 关闭。 |
| **折叠/展开侧边栏** | 点击左下角「收起导航」切换紧凑图标模式（状态自动持久化到 `localStorage`）；窗口窄于 `960px` 时自动切换为移动端抽屉导航。 |
| **员工建档与工作经历** | 进入「员工管理」点击右上角 **+ 新增员工**，可在抽屉内上传 OSS 头像并点击 **+ 添加经历** 动态维护多段企业履历。 |
| **学员违纪记分与批量删除** | 进入「学员管理」，点击单行 **违纪** 输入扣分值即可原子累加；勾选多条记录后点击工具栏 **批量删除** 并二次确认即可批量移除。 |
| **查看审计 JSON 报文** | 进入「操作审计日志」，点击任意记录右侧 **查看报文** 展开抽屉，支持格式化阅读入参/返回值并一键复制到剪贴板。 |
| **修改登录密码** | 点击顶栏右上角用户头像 → **修改密码**，校验旧密码通过后自动失效旧会话并引导重新登录。 |

---

## 后端核心 REST API 一览

所有业务接口统一返回 `Result` 结构：`{ "code": 1, "msg": "success", "data": ... }`（`code=1` 表示成功，`code=0` 表示失败；未登录或 Token 失效返回 HTTP `401`）。

| 模块 | 方法与路径 | 说明 |
| --- | --- | --- |
| **认证** | `POST /login` | 员工登录签发 JWT（唯一免鉴权业务接口） |
| **认证** | `PUT /emps/updatePwd` | 从请求头 `token` 解析当前员工并修改密码 |
| **部门** | `GET /depts` · `POST /depts` · `PUT /depts` · `DELETE /depts?id=` | 部门列表与单表 CRUD |
| **班级** | `GET /clazzs` · `GET /clazzs/list` · `GET /clazzs/{id}` · `POST /clazzs` · `PUT /clazzs` · `DELETE /clazzs/{id}` | 班级分页（含实时状态计算）、下拉列表与 CRUD |
| **学员** | `GET /students` · `GET /students/{id}` · `POST /students` · `PUT /students` · `DELETE /students/{ids}` | 学员分页、详情、CRUD 与路径参数批量删除 |
| **违纪** | `PUT /students/violation/{id}/{score}` | 学员违纪原子记分（次数 +1、扣分累加） |
| **员工** | `GET /emps` · `GET /emps/list` · `GET /emps/{id}` · `POST /emps` · `PUT /emps` · `DELETE /emps?ids=` | 员工分页、工作经历联表详情、事务维护与批量删除 |
| **文件** | `POST /upload` | 上传员工头像至阿里云 OSS（表单字段 `file`） |
| **统计** | `GET /report/empJobData` · `empGenderData` · `empDeptData` · `studentDegreeData` · `studentCountData` | 5 维经营与人口结构 ECharts 数据接口 |
| **审计** | `GET /log/page?page=1&pageSize=10` | AOP 操作审计日志分页查询（联表操作人姓名） |

---

## 仓库目录结构

```text
yunmo-edu-platform/
├── yunmo-edu-server/                  # 后端服务（Spring Boot 3.2 + MyBatis-Plus 3.5）
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/yunmo/edu/
│       │   ├── YunMoEduApplication.java
│       │   ├── aspect/                # LogAspect 操作审计切面
│       │   ├── config/                # WebConfig (拦截器 + CORS) / MybatisPlusConfig
│       │   ├── controller/            # REST 控制器层
│       │   ├── exception/             # GlobalExceptionHandler 全局异常翻译
│       │   ├── interceptor/           # TokenInterceptor JWT 鉴权拦截器
│       │   ├── mapper/                # MyBatis-Plus Mapper 接口
│       │   ├── pojo/                  # 实体、查询参数、统一返回封装
│       │   ├── service/               # 业务逻辑层与事务管理
│       │   └── utils/                 # JwtUtils / AliyunOSSOperator
│       ├── main/resources/
│       │   ├── application.yml
│       │   ├── application-local.yml.example
│       │   ├── logback.xml
│       │   └── com/yunmo/edu/mapper/  # 复杂联表与分组统计 XML
│       └── test/                      # JUnit 5 单元测试
├── yunmo-edu-web/                     # 前端工程（Vue 3 + Vite 6 + ECharts 5）
│   ├── vite.config.js                 # /api 代理 + vue-vendor/echarts 分包
│   └── src/
│       ├── api/                       # Axios 封装、各领域接口与演示模式适配器
│       ├── components/                # 命令面板、抽屉/弹窗、确认框、图表卡片、骨架屏等
│       ├── layout/                    # AppLayout 主框架（折叠侧边栏 + 移动抽屉 + 顶栏）
│       ├── router/                    # 路由表、登录守卫与 ?demo=1 快捷演示支持
│       ├── styles/                    # tokens.css / base.css / components.css 设计系统
│       ├── utils/                     # 会话管理、格式化枚举、全局 Toast
│       └── views/                     # 登录、工作台、班级、学员、部门、员工、双统计、日志
├── sql/
│   └── yunmo_edu.sql                  # 一键建表与初始化测试数据脚本
├── docs/screenshots/                  # README 运行界面高清截图
├── README.md
└── LICENSE
```

---

## 生产构建与测试

```bash
# 后端编译与单元测试
mvn -f yunmo-edu-server/pom.xml test

# 后端打包可执行 JAR
mvn -f yunmo-edu-server/pom.xml package -DskipTests

# 前端生产构建（输出至 yunmo-edu-web/dist）
npm --prefix yunmo-edu-web run build
```

---

## 常见问题排查

1. **前端登录提示“无法连接后端服务”**
   - 确认 `yunmo-edu-server` 已在 `8080` 端口启动；如未启动数据库，可直接点击登录页的「进入演示模式体验全部页面」。
2. **上传头像提示失败**
   - 请检查 `application-local.yml` 或环境变量中是否正确配置了有效的阿里云 OSS `accessKeyId`、`accessKeySecret`、`bucketName` 与 `endpoint`。
3. **本机 MySQL 已有同名结构但库名不同**
   - 无需改源码，在 `application-local.yml` 中修改 `spring.datasource.url` 的库名或启动前设置 `DB_URL` 环境变量即可。
4. **访问接口自动跳回登录页**
   - JWT 令牌默认有效期为 12 小时，过期或服务端重启更换签名密钥后拦截器会返回 `401`，重新登录获取新令牌即可。

---

## License

本项目基于 [MIT License](./LICENSE) 开源。
