# YunMo Edu · 云墨教务运营平台

> 面向教培与实训机构的一体化教务与师资运营管理中台（Spring Boot 3 + MyBatis-Plus + Vue 3 + Vite + ECharts）

## 项目简介

**YunMo Edu（云墨教务运营平台）** 围绕教培机构的核心运营链路构建，涵盖 **组织与人事、班级与学员教务、多维经营报表、全链路操作审计** 四大业务域。后端采用 Spring Boot 3 + MyBatis-Plus + JWT 无状态鉴权 + Spring AOP 审计切面 + 阿里云 OSS 对象存储；前端基于 Vue 3 + Vite 6 从零构建极简 B 端设计系统（参考 Linear / Vercel 的克制排版与高效交互）。

## 核心功能模块

| 模块 | 核心能力 |
| --- | --- |
| **身份认证与安全** | 分栏式登录页、JWT 无状态签发与拦截器验签、401 自动失效跳转、员工个人密码修改（校验旧密码） |
| **数据工作台** | 组织/班级/教职工/学员 4 项实时 KPI 指标、部门人员柱状图、学员学历环形图、高频快捷入口与最新 AOP 审计动态 |
| **班级与学员管理** | 班级排期自动计算开班状态（SQL 动态计算未开班/已开班/已结课）、班主任指派；学员多条件组合检索、多选批量删除、原子级违纪记分累加 |
| **部门与员工管理** | 部门唯一性校验与全局异常翻译；员工多选批量删除、阿里云 OSS 头像上传、抽屉式动态增删多段工作经历（主子表事务管理） |
| **多维数据统计** | 员工职位柱状图、性别环形图、部门编制横向柱状图；各班级人数柱状图、学员学历环形图与结构化比例明细表 |
| **操作审计日志** | 基于 Spring AOP `@Around` 环绕通知自动采集业务操作人、方法签名、入参/返回值 JSON 与耗时（ms），抽屉式格式化查看报文并支持一键复制 |
| **高效交互体验** | `Ctrl / ⌘ + K` 全局命令搜索面板（跨页面导航 + 实时检索班级/员工）、可持久化折叠侧边栏 + 移动端抽屉、融合式管理卡片、全页面骨架屏 / 空态 / 错误重试态 |

## 技术栈

- **后端 (`yunmo-edu-server`)**：Java 17+、Spring Boot 3.2、MyBatis-Plus 3.5、MySQL 8、JJWT、Spring AOP、Aliyun OSS SDK
- **前端 (`yunmo-edu-web`)**：Vue 3 (`<script setup>`)、Vite 6、Vue Router 4、Axios、ECharts 5、Lucide Icons

## 仓库目录结构

```text
yunmo-edu-platform/
├── yunmo-edu-server/              # 后端服务（Spring Boot 3 + MyBatis-Plus，包名 com.yunmo.edu）
├── yunmo-edu-web/                 # 前端工程（Vue 3 + Vite 6 + ECharts 5）
├── README.md
└── LICENSE
```

## 快速启动

### 1. 启动后端服务（`yunmo-edu-server`）

1. 确保本地 MySQL 已运行并初始化业务数据表（`dept`、`emp`、`emp_expr`、`emp_log`、`clazz`、`student`、`operate_log`）。
2. 复制 `yunmo-edu-server/src/main/resources/application-local.yml.example` 为 `application-local.yml`（已被 `.gitignore` 忽略），填入本机数据库密码及阿里云 OSS 凭证（或通过环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`ALIYUN_OSS_ACCESS_KEY_ID`、`ALIYUN_OSS_ACCESS_KEY_SECRET`、`YUNMO_JWT_SECRET` 注入）。
3. 启动 Spring Boot 应用（默认端口 `8080`）：

```bash
cd yunmo-edu-server
mvn spring-boot:run
```

### 2. 启动前端服务（`yunmo-edu-web`）

```bash
cd yunmo-edu-web
npm install
npm run dev
```

访问 `http://localhost:5173`：
- **真实联调模式**：输入数据库员工账号密码登录，所有 `/api/*` 请求自动通过 Vite 代理转发至 `http://localhost:8080`。
- **演示预览模式**：无需启动数据库，可在登录页点击 **「进入演示模式体验全部页面」**，在浏览器本地交互体验完整 CRUD、违纪记分、报表联动与审计日志。

## 生产构建与校验

```bash
# 后端编译与单元测试
mvn -f yunmo-edu-server/pom.xml test

# 前端生产打包（已配置 vue-vendor / echarts 独立分包）
npm --prefix yunmo-edu-web run build
```

## License

[MIT](./LICENSE)
