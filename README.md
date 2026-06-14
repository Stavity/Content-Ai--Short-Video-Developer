# 短视频小白 AI 顾问

面向 0-1 阶段短视频创作者的 AI 内容助手。输入创作问题，AI 通过 Redis Stream 异步调用 `qwen-plus`，生成可执行的选题、脚本、标题、拍摄和复盘方案。

---

## 功能概览

### 核心工作流

```
选择场景 → 输入问题 → 异步生成 → Markdown 卡片化展示 → 继续加工
```

| 功能 | 说明 |
|------|------|
| **8 种创作场景** | 账号定位 / 选题策划 / 视频脚本 / 标题封面 / 拍摄剪辑 / 发布运营 / 数据复盘 / AI 提效 |
| **异步生成** | Redis Stream 解耦 HTTP 请求与 AI 调用，前端轮询展示进度，支持失败重试（最多 3 次） |
| **Markdown 卡片化** | AI 回答按 `##` 标题自动拆分为独立卡片，每张带场景图标和彩色分区 |
| **收藏与反馈** | 收藏满意方案到个人库，标记"有用 / 没用"帮助改进 |
| **一键变体** | 同一问题一键切换生成脚本版 / 标题版 / 拍摄清单版 / 复盘版 |
| **继续追问** | 带上下文的追问，基于当前方案继续深度优化 |
| **创作者画像** | 记录平台、粉丝量、内容风格、设备条件、历史案例，AI 据此个性化回答 |
| **模板中心** | 预置标题 / 脚本 / 复盘 / 拍摄清单模板，一键套用 |
| **AI 评分** | 对标题、脚本自动打分并给出各维度扣分原因 |
| **多账号管理** | 支持管理多个平台账号（小红书 / 抖音 / B站等） |
| **用量与会员** | FREE 30 次/月，PRO 1500 次/月（99元/月） |
| **一键导出** | 导出方案为 Markdown 格式 |

---

## 项目结构

```text
DXMWork/
  backend/     Spring Boot 3.5 + Spring AI + PostgreSQL + pgvector + Redis Stream
  frontend/    Vue 3 + Vite + TypeScript + Pinia + Element Plus + markdown-it
  docs/        产品规划与迭代计划
```

### 后端包结构

```
com.dxm.contentai
  ├── account/        多账号管理
  ├── ai/             AI 调用 (DashScope/qwen-plus) + 评分服务 + 提示词工程
  │   └── prompt/     基础提示词 + 8 场景专用提示词目录
  ├── auth/           Token 认证 + 密码哈希 (PBKDF2) + 拦截器
  ├── billing/        用量统计 + PRO 升级
  ├── common/         ApiResponse + 全局异常处理 + 健康检查
  ├── config/         CORS + Auth 拦截器 + Redis Stream 消费者组初始化
  ├── conversation/   对话核心 (提问/轮询/历史/追问/变体/线程)
  ├── dashboard/      首页仪表盘聚合
  ├── export/         导出服务
  ├── feedback/       有用/没用 反馈
  ├── library/        内容收藏库
  ├── profile/        创作者画像 CRUD
  ├── recommend/      用户行为日志 + 个性化推荐
  ├── task/           Redis Stream 生产者/消费者/重试策略
  ├── template/       模板中心
  └── user/           用户注册/登录/配额/等级
```

### 前端组件结构

```
src/
  ├── api/            Axios 封装 + 各模块 API 层
  ├── components/
  │   ├── auth/       LoginDialog / ProfileDialog / UpgradeDialog / UserBadge
  │   ├── QuestionInput.vue    场景选择 + 输入 + 示例问题
  │   ├── SolutionPanel.vue    进度条 + 骨架屏 + 卡片化答案 + 操作栏
  │   └── HistoryList.vue      历史记录列表
  ├── stores/         Pinia: conversation + auth
  ├── views/          HomeView (单页 SPA)
  └── styles.css      全局样式 (OKLCH 色板)
```

---

## 本地依赖

| 依赖 | 版本要求 |
|------|---------|
| Java | 21+ |
| Maven | 3.9+ |
| Node.js | 22+ |
| PostgreSQL | 16 + pgvector 扩展 |
| Redis | 7+ |

### Docker Compose 启动基础设施

```powershell
docker compose up -d
```

默认连接：

| 服务 | 地址 |
|------|------|
| PostgreSQL | `localhost:5432/content_ai` |
| Redis | `localhost:6379` |
| 前端 | `http://localhost:5173` |
| 后端 | `http://localhost:8080` |

---

## 环境变量

```powershell
cd backend
Copy-Item .env.example .env
```

在 `backend/.env` 中填写：

```properties
DASHSCOPE_DXM_API_KEY=你的 DashScope API Key

# 以下为可选覆盖
SERVER_PORT=8080
POSTGRES_URL=jdbc:postgresql://localhost:5432/content_ai
POSTGRES_USER=content_ai
POSTGRES_PASSWORD=content_ai_pwd
REDIS_HOST=localhost
REDIS_PORT=6379
AI_CHAT_MODEL=qwen-plus
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

`.env` 已由 `.gitignore` 忽略，不会提交到仓库。

---

## 启动

### 后端

```powershell
cd backend
mvn spring-boot:run
```

或使用启动脚本（自动检测 Docker 容器状态）：

```powershell
.\start-backend.ps1
```

健康检查：

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

### 前端

```powershell
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`

---

## API 端点

### 公开

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/health` | 健康检查 |
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/login` | 用户登录 |
| GET | `/api/templates` | 模板列表 |

### 需认证 (Bearer Token)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/auth/me` | 当前用户信息 |
| POST | `/api/conversations/ask` | 提交问题 |
| GET | `/api/conversations/tasks/{taskId}` | 轮询任务状态 |
| GET | `/api/conversations/recent?limit=` | 历史记录 |
| POST | `/api/conversations/tasks/{taskId}/regenerate` | 一键变体 |
| POST | `/api/conversations/tasks/{taskId}/follow-up` | 追问 |
| GET | `/api/conversations/threads/{threadId}` | 线程历史 |
| POST | `/api/library/items` | 收藏 |
| GET | `/api/library/items` | 收藏列表 |
| DELETE | `/api/library/items/{taskId}` | 取消收藏 |
| GET | `/api/library/items/{taskId}/saved` | 查询是否已收藏 |
| POST | `/api/feedback` | 提交有用/没用 |
| GET | `/api/feedback/stats/{taskId}` | 反馈统计 |
| POST | `/api/score` | AI 评分 |
| GET | `/api/recommend/questions` | 个性化推荐 |
| GET | `/api/recommend/next-action` | 推荐下一步 |
| GET | `/api/billing/usage` | 用量统计 |
| POST | `/api/billing/upgrade-pro` | 升级 PRO |
| GET | `/api/profile/me` | 创作者画像 |
| PUT | `/api/profile/me` | 更新画像 |
| GET | `/api/accounts` | 账号列表 |
| POST | `/api/accounts` | 添加账号 |
| PUT | `/api/accounts/{id}` | 更新账号 |
| DELETE | `/api/accounts/{id}` | 删除账号 |
| POST | `/api/export` | 导出 |
| GET | `/api/dashboard` | 首页仪表盘 |

---

## 数据库迁移

| 版本 | 表 / 改动 |
|------|----------|
| V1 | `conversation_records` 基础表 + pgvector 扩展 |
| V2 | 增加 `scenario` 列 |
| V3 | `users` + `auth_tokens` + 关联 `user_id` |
| V4 | `creator_profiles` + 配额字段 + PRO 支持 |
| V5 | `saved_items` + `feedback` |
| V6 | `conversation_threads` + `workflow_steps` + 多轮字段 |
| V7 | `creator_profiles` 扩充 9 个画像字段 |
| V8 | `user_behavior_logs` |
| V9 | `templates` + 预置 6 条模板 |
| V10 | `accounts` + 关联字段 |

---

## 八种创作场景

| 场景 | 枚举值 | AI 角色 |
|------|--------|---------|
| 账号定位 | `ACCOUNT_POSITIONING` | 账号定位顾问 |
| 选题策划 | `TOPIC_PLANNING` | 选题策划顾问 |
| 视频脚本 | `VIDEO_SCRIPT` | 脚本导演（默认） |
| 标题封面 | `TITLE_COVER` | 标题/封面顾问 |
| 拍摄剪辑 | `SHOOTING_EDITING` | 拍摄剪辑指导 |
| 发布运营 | `PUBLISH_OPERATION` | 发布运营顾问 |
| 数据复盘 | `DATA_REVIEW` | 数据复盘顾问 |
| AI 提效 | `AI_EFFICIENCY` | AI 效率顾问 |

---

## 技术亮点

- **异步任务队列**：Redis Stream 消费者组，at-least-once 语义 + 幂等保护，前端 1.5s 轮询
- **三层提示词架构**：BaseBloggerPrompt → ScenarioPromptCatalog → CreatorProfile，个性化但不微调
- **Token 认证**：48 字节随机串 + PBKDF2WithHmacSHA256 (12万次迭代)，数据库存储 + 30 天过期
- **OKLCH 色板**：使用现代 CSS OKLCH 色彩空间，支持 P3 广色域
- **骨架屏**：shimmer 动画 + 交错渐入动效
- **实体-迁移验证**：Hibernate `ddl-auto: validate` + Flyway，杜绝代码与数据库 schema 漂移

---

