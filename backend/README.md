# RealWorld Conduit 博客系统

基于 RealWorld 规范的前后端分离博客平台，涵盖用户认证、文章管理、评论、收藏、关注、标签等核心功能。

---

## 项目运行步骤

### 环境要求

- **Java** 17+
- **Node.js** 18+
- **Maven** 3.9+（或使用 `mvnw`）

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

# 创建文章（替换 <token>）
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -H "Authorization: Token <token>" \
  -d '{"article":{"title":"Hello","description":"My first article","body":"Content here","tagList":["java","vue"]}}'

# 获取文章列表
curl http://localhost:8080/api/articles
```

### 运行测试

```bash
# 后端测试
cd backend && mvn test

# 前端测试
cd frontend && npm run test:unit
```

---

## 技术选型说明

### 后端

| 技术 | 版本 | 选型原因 |
|------|------|----------|
| **Spring Boot** | 3.5.12 | 主流 Java 后端框架，内嵌 Tomcat，自动配置，生态成熟 |
| **Java** | 17 | LTS 长期支持版本，现代语言特性 |
| **Maven** | 3.9 | 比 Gradle 更稳定，国内镜像下载快 |
| **H2 Database** | 2.x | 开发/测试用内存数据库，零配置启动 |
| **JPA / Hibernate** | 6.x | ORM 标准，自动建表，减少 JDBC 样板代码 |
| **Spring Security** | 6.x | 官方安全框架，深度集成，无侵入认证授权 |
| **JJWT** | 0.12.6 | 轻量级 JWT 库，API 简洁，支持多种签名 |
| **Lombok** | 1.18 | `@Data` `@Builder` 消除 Getter/Setter/构造器样板代码 |

### 前端

| 技术 | 版本 | 选型原因 |
|------|------|----------|
| **Vue 3** | 3.x | Composition API，更好的 TypeScript 支持和逻辑复用 |
| **Vite** | 5.x | 快速 HMR，原生 ESM，开发体验优于 Webpack |
| **Pinia** | 2.x | Vue 官方推荐状态管理，比 Vuex 更轻量、类型安全 |
| **Vue Router** | 4.x | Vue 官方路由，与 Vue 3 深度集成 |
| **TypeScript** | 5.x | 类型安全，减少运行时错误 |

---

## 项目结构说明

```
realworld-project/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml                       # Maven 构建配置
│   ├── docs/
│   │   ├── ai-usage.md               # AI 使用记录
│   │   └── architecture.md           # 系统架构文档
│   └── src/main/java/cn/edu/xcc/it/realworld/
│       ├── RealworldApplication.java  # 入口
│       ├── config/                    # Security + JWT 配置
│       │   ├── SecurityConfig.java
│       │   ├── JwtAuthenticationFilter.java
│       │   └── JwtUtils.java
│       ├── controller/                # REST 控制器 (4 个)
│       │   ├── AuthController.java     # 认证
│       │   ├── ArticleController.java  # 文章/评论/收藏
│       │   ├── ProfileController.java  # 资料/关注
│       │   └── TagController.java      # 标签
│       ├── dto/                       # 数据传输对象 (8 个)
│       ├── entity/                    # JPA 实体 (7 个)
│       ├── exception/                 # 异常处理
│       ├── repository/                # JPA 仓库 (7 个)
│       └── service/                   # 业务逻辑 (6 个)
├── frontend/                         # Vue 3 前端
│   ├── vite.config.ts                 # Vite 配置（含 API 代理）
│   ├── src/
│   │   ├── api/index.ts              # HTTP 请求封装
│   │   ├── stores/                   # Pinia 状态管理 (auth, articles, comments, tags)
│   │   ├── views/                    # 页面组件 (7 个)
│   │   ├── components/               # 通用组件
│   │   └── router/index.ts           # 路由配置
│   └── package.json
└── .gitignore
```

### 后端分层架构

```
Controller (接收请求/封装响应)
    ↓  DTO → 原始类型
Service   (业务逻辑，不依赖 DTO)
    ↓
Repository (数据访问)
    ↓
Entity (数据模型)
```

### API 端点 (20 个)

| 模块 | 方法 | 端点 | 认证 |
|------|------|------|------|
| 用户 | POST | /api/users, /api/users/login | 否 |
| 用户 | GET/PUT | /api/user | 是 |
| 资料 | GET | /api/profiles/:username | 否 |
| 资料 | POST/DELETE | /api/profiles/:username/follow | 是 |
| 文章 | GET | /api/articles, /api/articles/feed, /api/articles/:slug | 仅 feed |
| 文章 | POST/PUT/DELETE | /api/articles/** | 是 |
| 收藏 | POST/DELETE | /api/articles/:slug/favorite | 是 |
| 评论 | GET | /api/articles/:slug/comments | 否 |
| 评论 | POST/DELETE | /api/articles/:slug/comments/** | 是 |
| 标签 | GET | /api/tags | 否 |

---

## AI 使用总结

本项目使用 **Opencode (Claude)** 辅助开发，AI 参与了从实体设计到 API 测试的全流程。

### 成功经验

| 方面 | 说明 |
|------|------|
| **效率提升** | 约 2 小时完成从需求到实现全过程，效率提升约 3-5 倍 |
| **代码生成** | AI 生成约 1000 行 Java 代码（实体 6 个、DTO 8 个、仓库 6 个、服务 4 个、控制器 3 个） |
| **规范遵循** | AI 能理解 RealWorld API 规范并正确实现 RESTful 接口 |
| **一次性通过** | Repository 层、Controller 层、构建系统迁移（Gradle → Maven）均一次性正确生成 |
| **API 测试** | 18 个端到端测试全部通过 |

### 失败案例

#### 案例 1：Article-Tag 关系误用 @ManyToMany

AI 使用 `@ManyToMany` 关联 Article 和 Tag，但中间表无法直接查询也无法扩展。**解决**：改为 ArticleTag 独立实体，使用 `@OneToMany` + `@ManyToOne`。

#### 案例 2：Create/Update DTO 未分离

AI 将 Create 和 Update 合并为同一个类，Spring 反序列化时无法区分。**解决**：拆分为 `CreateArticleRequest` 和 `UpdateArticleRequest` 两个独立文件。

#### 案例 3：服务层与 DTO 耦合

AI 将 DTO 类型作为服务方法参数，导致 Controller 必须感知 DTO 结构。**解决**：服务方法改为原始类型参数（`String title`, `String description` 等），Controller 负责从 DTO 提取。

#### 案例 4：Security 路径匹配过于宽泛

AI 使用 `HttpMethod.GET, "/api/**"` 匹配所有 GET 请求，导致 `GET /api/user`（获取当前用户）也被公开。**解决**：明确列出每个公开路径，遵循最小权限原则。

### 教训总结

- 多对多关系始终使用独立实体而非 `@ManyToMany`
- DTO 设计遵循单一职责原则，Create 和 Update 分开
- Service 层不应依赖 DTO，使用原始类型参数
- Security 配置精确列出公开路径，避免通配符
- AI 生成代码需要人工审查架构决策和分层边界

详细 AI 使用记录见 [docs/ai-usage.md](docs/ai-usage.md)
