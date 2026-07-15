# CET-Correct

湖南师范大学暑假实训项目 —— 四六级备考学习平台，支持试卷拍照识别、智能批改、错题本、题库管理与 AI 助教等功能。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + TypeScript + Vite + Pinia + Vue Router + Tailwind CSS |
| 后端 | Spring Boot 3.2 + MyBatis-Plus + H2（内存数据库） |
| 认证 | JWT + BCrypt 密码加密 |
| 外部服务 | 百度智能云 OCR（试卷切题 / 手写识别） |

## 功能模块

| 页面 | 说明 |
|------|------|
| 拍照作业台 | 上传作业照片，客观题自动批改 |
| 智能批改 | 作文 / 翻译 / 客观题批改，支持拍照上传 |
| 智能错题本 | 错题列表、详情查看、错题重做 |
| 目标设定与复习计划 | 备考目标与周学习计划 |
| 我的题库 | 题库浏览、上传试题、手动组卷 |
| AI 助教 | 文字 / 图片对话式学习辅助 |

## 项目结构

```
CET-Correct/
├── backend/                    # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/cet/correct/
│       │   ├── common/         # 统一响应封装
│       │   ├── config/         # JWT、MyBatis-Plus 等配置
│       │   ├── controller/     # REST API 控制器
│       │   ├── dto/            # 请求 / 响应 DTO
│       │   ├── entity/         # 数据库实体
│       │   ├── mapper/         # MyBatis Mapper
│       │   ├── service/        # 业务逻辑
│       │   └── vo/             # 视图对象
│       └── resources/
│           ├── application.yml
│           └── db/             # schema.sql + data.sql
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/                # 接口封装
│   │   ├── layout/             # 主布局（侧边栏 + 顶栏）
│   │   ├── router/             # 路由（登录 / 主页）
│   │   ├── stores/             # Pinia 状态管理
│   │   ├── styles/             # 全局样式
│   │   ├── utils/              # 工具（axios 封装）
│   │   └── views/              # 页面组件
│   └── vite.config.ts          # 开发代理 → localhost:8080
└── README.md
```

## 快速启动

### 环境要求

- JDK 17+
- Maven 3.8+
- Node.js 18+

### 1. 启动后端

```bash
cd backend
mvn spring-boot:run
```

启动成功后：

- API 地址：`http://localhost:8080/api`
- H2 控制台：`http://localhost:8080/api/h2-console`（JDBC URL 填 `jdbc:h2:mem:cet_correct`）

### 2. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`

### 3. 测试账号

| 字段 | 值 |
|------|-----|
| 账号 | `test` |
| 密码 | `123456` |

## 配置说明

### 百度 OCR（可选）

拍照切题 / 手写识别依赖百度智能云 `paper_cut_edu` 接口。未配置时，相关功能会返回提示信息，其余功能可正常使用。

1. 复制配置模板：

```bash
cp backend/src/main/resources/application-local.yml.example \
   backend/src/main/resources/application-local.yml
```

2. 填入你的 API Key 和 Secret Key，或通过环境变量注入：

```bash
# Windows PowerShell
$env:BAIDU_OCR_API_KEY="your-api-key"
$env:BAIDU_OCR_SECRET_KEY="your-secret-key"

# Linux / macOS
export BAIDU_OCR_API_KEY=your-api-key
export BAIDU_OCR_SECRET_KEY=your-secret-key
```

> `application-local.yml` 已加入 `.gitignore`，请勿将密钥提交到仓库。

## API 概览

所有接口前缀为 `/api`，主要模块：

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 认证 | `/auth` | 登录、注册、登出 |
| 用户 | `/user` | 个人信息、仪表盘 |
| 批改 | `/correction` | 作文/翻译/客观题批改、拍照识别 |
| 错题 | `/error-question` | 错题列表、详情、重做 |
| 题库 | `/question` | 题目 CRUD、上传、组卷 |
| 试卷 | `/paper` | 试卷列表、组卷、提交 |
| 学习计划 | `/study-plan` | 周计划查询与更新 |
| AI 助教 | `/ai-chat` | 对话历史、发送消息 |

## 开发说明

- 前端通过 Vite 代理将 `/api` 转发到后端 `8080` 端口
- 后端使用 H2 内存数据库，每次重启会重新加载 `schema.sql` 和 `data.sql`
- 前端页面切换采用 `appStore.currentPage`（page1–page10），由 `MainLayout.vue` 统一调度
- 当前业务层使用 `DEFAULT_USER_ID = 1` 作为演示用户，JWT 鉴权拦截器待后续完善

## 管理端

登录页底部点击「管理端入口」，输入密码 `admin123`（可在 `application.yml` 的 `admin.password` 修改）。

管理端路由：`http://localhost:5173/admin`

功能：用户管理、试卷管理（添加/编辑题目）、数据仪表盘。

## 数据库（MySQL）

1. 创建数据库并执行 `backend/src/main/resources/db/schema.sql`
2. 配置 `application.yml` 或 `application-local.yml` 中的 MySQL 连接信息（默认库名 `english_cet_prep_db`，默认密码 `123456`）
3. 启动后端时会自动加载 `data.sql` 初始化样例数据


```bash
# 前端生产构建
cd frontend && npm run build

# 后端打包
cd backend && mvn package -DskipTests
```

构建产物：`frontend/dist/`、`backend/target/cet-correct-1.0.0.jar`
