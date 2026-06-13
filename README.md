# RealWorld Conduit 博客系统

基于 RealWorld 规范的前后端分离博客平台，涵盖用户认证、文章管理、评论、收藏、关注、标签等核心功能。

## 快速启动

### 环境要求

- **Java** 17+
- **Node.js** 18+
- **Maven** 3.9+

### 启动后端

```bash
cd backend
mvn spring-boot:run
# 服务运行于 http://localhost:8080
```

### 启动前端

```bash
cd frontend
npm install
npm run dev
# 应用运行于 http://localhost:5173
```

前端开发服务器已配置 `/api` 反向代理到后端 `http://localhost:8080`，无需手动处理跨域。

### 验证 API

```bash
# 注册
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"user":{"username":"demo","email":"demo@test.com","password":"password123"}}'

# 登录
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"user":{"email":"demo@test.com","password":"password123"}}'

# 获取标签（无需认证）
curl http://localhost:8080/api/tags
```

### 运行测试

```bash
# 后端测试
cd backend && mvn test

# 前端单元测试
cd frontend && npm run test:run
```

## 项目结构

```
realworld-project/
├── backend/                           # Spring Boot 后端
│   ├── pom.xml                        # Maven 构建配置
│   ├── README.md                      # 后端详细文档
│   ├── docs/
│   │   ├── ai-usage.md                # AI 使用记录
│   │   └── architecture.md            # 系统架构文档
│   └── src/
│       ├── main/java/cn/edu/xcc/it/realworld/
│       │   ├── config/                # Security + JWT 配置
│       │   ├── controller/            # REST 控制器
│       │   ├── dto/                   # 数据传输对象
│       │   ├── entity/                # JPA 实体
│       │   ├── exception/             # 异常处理
│       │   ├── repository/            # JPA 仓库
│       │   └── service/               # 业务逻辑
│       └── main/resources/
│           ├── application.yaml       # 应用配置
│           └── openapi.yml            # API 规范
├── frontend/                          # Vue 3 前端
│   ├── package.json
│   ├── README.md                      # 前端文档
│   ├── vite.config.ts                 # Vite 配置（含 API 代理）
│   └── src/
│       ├── api/index.ts               # HTTP 请求封装
│       ├── stores/                    # Pinia 状态管理
│       ├── views/                     # 页面组件
│       ├── components/                # 通用组件
│       └── router/index.ts            # 路由配置
└── .gitignore
```

## 技术栈

| 层次 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 3.5.12 |
| 语言 | Java | 17 |
| 构建工具 | Maven | 3.9 |
| 数据库 | H2 (内存) | 2.x |
| ORM | JPA / Hibernate | 6.x |
| 安全 | Spring Security + JJWT | 0.12.6 |
| 前端框架 | Vue 3 | 3.x |
| 构建工具 | Vite | 7.x |
| 状态管理 | Pinia | 3.x |
| 路由 | Vue Router | 5.x |
| 语言 | TypeScript | 5.x |

## 文档

- [后端详细文档](backend/README.md)
- [前端文档](frontend/README.md)
- [AI 使用记录](backend/docs/ai-usage.md)
- [系统架构文档](backend/docs/architecture.md)

## API 端点一览

| 模块 | 方法 | 端点 | 认证 |
|------|------|------|------|
| 用户 | POST | /api/users, /api/users/login | 否 |
| 用户 | GET/PUT | /api/user | 是 |
| 资料 | GET | /api/profiles/:username | 否 |
| 资料 | POST/DELETE | /api/profiles/:username/follow | 是 |
| 文章 | GET | /api/articles, /api/articles/feed, /api/articles/:slug | 仅 feed |
| 文章 | POST/PUT/DELETE | /api/articles/:slug | 是 |
| 收藏 | POST/DELETE | /api/articles/:slug/favorite | 是 |
| 评论 | GET | /api/articles/:slug/comments | 否 |
| 评论 | POST/DELETE | /api/articles/:slug/comments/:id | 是 |
| 标签 | GET | /api/tags | 否 |

## AI 辅助开发

本项目使用 Opencode (Claude) 辅助开发，详细记录见 [AI 使用记录](backend/docs/ai-usage.md)。

### 失败案例（4 个）

1. **@ManyToMany 误用** → 改用独立实体 ArticleTag
2. **DTO 未分离** → 拆分 Create/Update 为独立文件
3. **Service-DTO 耦合** → 改用原始类型参数
4. **Security 路径过于宽泛** → 精确路径匹配
