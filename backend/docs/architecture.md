# 系统架构文档

## 一、技术选型及原因

| 技术 | 版本 | 选型原因 |
|------|------|----------|
| **Spring Boot** | 3.5.12 | 主流 Java 后端框架，内嵌 Tomcat，自动配置，生态成熟，社区活跃 |
| **Java** | 17 | LTS 长期支持版本，支持 Records、 sealed class、模式匹配等现代语言特性 |
| **Maven** | 3.9.11 | 比 Gradle 更稳定，国内镜像下载快，无需 Gradle wrapper 网络连接 |
| **H2 Database** | 2.x | 开发/测试用内存数据库，零配置启动，兼容 MySQL SQL 语法 |
| **JPA / Hibernate** | 6.x | 对象关系映射标准，自动建表，减少 JDBC 样板代码 |
| **Spring Security** | 6.x | Spring 官方安全框架，与 Spring Boot 深度集成，无侵入的认证授权 |
| **JJWT** | 0.12.6 | 轻量级 JWT 库，API 简洁，支持 HMAC/RSA/ECDSA 多种签名算法 |
| **Spring Validation** | 6.x | Jakarta Bean Validation 集成，注解式校验请求参数 |
| **Lombok** | 1.18 | `@Data` `@Builder` `@RequiredArgsConstructor` 消除 Getter/Setter/构造器样板代码 |
| **JUnit 5** | 5.x | Java 标准测试框架，与 Spring Boot Test 无缝集成 |

## 二、前后端交互方式

### 通信协议

前后端通过 **RESTful HTTP API** 进行通信：

```
前端 (Vue 3)  ─── HTTP JSON ───>  后端 (Spring Boot)
    ↑                                      │
    │                                      │
    └────────── JSON Response <────────────┘
```

### 交互细节

| 方面 | 说明 |
|------|------|
| **数据格式** | 全部使用 JSON，请求体 `{"module": {...}}` 嵌套结构，响应体一致 |
| **认证机制** | JWT Token，存于前端 localStorage，通过 `Authorization: Token xxx` 请求头发送 |
| **开发代理** | Vite 开发服务器配置 `/api` 反向代理到 `http://localhost:8080`，解决跨域 |
| **状态码** | 201 创建成功、200 操作成功、204 删除成功、400 参数错误、401 未认证、403 无权限、404 未找到、409 冲突 |
| **错误响应** | 统一 `{ errors: { body: ["error message"] } }` 格式 |

### 请求/响应格式示例

```json
// 请求：嵌套结构
POST /api/articles
{ "article": { "title": "Hello", "description": "...", "body": "...", "tagList": ["java"] } }

// 响应：一致嵌套
{ "article": { "slug": "hello", "title": "Hello", "tagList": ["java"], ... } }

// 列表响应
{ "articles": [...], "articlesCount": 1 }
```

### 认证流程

```
1. 用户注册/登录 → 后端返回 JWT Token
2. 前端存储 Token（localStorage）
3. 后续请求自动附加 Authorization: Token <jwt>
4. 未登录用户 GET 请求可访问公开资源，@AuthenticationPrincipal 为 null
5. 未登录用户写操作返回 401/403
```

## 三、模块划分

### 3.1 后端模块

| 模块 | 包路径 | 核心职责 |
|------|--------|----------|
| **Config** | `config/` | Security 策略、JWT 过滤器、JWT 工具类 |
| **Controller** | `controller/` | 接收 HTTP 请求、参数校验、调用 Service、封装响应 |
| **Service** | `service/` | 业务逻辑编排、事务管理、跨 Repository 协调 |
| **Repository** | `repository/` | 数据库访问、自定义 JPQL 查询、分页支持 |
| **Entity** | `entity/` | JPA 数据模型、关联关系、唯一约束 |
| **DTO** | `dto/` | 请求体反序列化、响应体序列化、Validation 注解 |
| **Exception** | `exception/` | 自定义异常（NotFound/Unauthorized/Conflict）、全局异常处理器 |

### 3.2 功能模块划分

| 功能模块 | 涉及 Controller | 涉及 Service | 涉及 Repository | 说明 |
|----------|-----------------|--------------|-----------------|------|
| **用户认证** | AuthController | AuthService, UserService | UserRepository | 注册、登录、获取/更新用户 |
| **个人资料** | ProfileController | ProfileService | UserRepository, FollowRepository | 查看资料、关注/取消关注 |
| **文章管理** | ArticleController | ArticleService | ArticleRepository, UserRepository, TagRepository, ArticleTagRepository, FavoriteRepository, FollowRepository | CRUD、Feed、分页、标签筛选 |
| **评论管理** | ArticleController | CommentService | CommentRepository, ArticleRepository | 添加、查看、删除评论 |
| **收藏管理** | ArticleController | ArticleService | FavoriteRepository, ArticleRepository | 收藏/取消收藏 |
| **标签管理** | TagController | TagService | TagRepository | 查询所有标签 |

### 3.3 前端模块

| 模块 | 核心文件 | 职责 |
|------|----------|------|
| **API 层** | `src/api/index.ts` | 封装 HTTP 请求，自动附加 Token，统一错误处理 |
| **Store** | `src/stores/` | Pinia 状态管理（auth, articles, comments, tags） |
| **路由** | `src/router/index.ts` | 7 个页面路由，导航守卫 |
| **视图** | `src/views/` | 7 个页面组件 |
| **组件** | `src/components/` | 通用 UI 组件（ArticlePreview） |

## 四、项目结构

```
realworld-project/
├── backend/                     # 后端 Spring Boot 项目
│   ├── pom.xml
│   ├── README.md
│   ├── docs/
│   │   ├── ai-usage.md
│   │   └── architecture.md
│   └── src/main/java/cn/edu/xcc/it/realworld/
│       ├── RealworldApplication.java
│       ├── config/              # Security + JWT
│       ├── controller/          # REST 控制器
│       ├── dto/                 # 数据传输对象
│       ├── entity/              # JPA 实体
│       ├── exception/           # 异常处理
│       ├── repository/          # JPA 仓库
│       └── service/             # 业务逻辑
├── frontend/                    # 前端 Vue 3 项目
└── .gitignore
```

## 五、分层架构

```
Controller (接收请求/封装响应)
    ↓  DTO → Entity 转换
Service   (业务逻辑)
    ↓
Repository (数据访问)
    ↓
Entity (数据模型)
```

### 分层原则
- Controller 层依赖 DTO 和 Service
- Service 层依赖 Repository 和 Entity，**不依赖 DTO**
- Repository 层仅操作 Entity，自定义查询使用 JPQL
- DTO 是 Controller 层的关注点，Service 使用原始类型参数

## 六、数据模型

```
User (1) ──< author ──> Article (N)
User (1) ──< author ──> Comment (N)
Article (1) ──< article ──> Comment (N)
Article (1) ──< article ──> ArticleTag (N) ──> tag ──> Tag (1)
User (1) ──< follower ──> Follow (N) ──< followed ──> User (1)
User (1) ──< user ──> Favorite (N) ──< article ──> Article (1)
```

### 关键设计决策
- **多对多关系**：使用独立实体（ArticleTag, Follow, Favorite）而非 @ManyToMany，便于查询中间表和未来扩展
- **复合唯一约束**：Follow (follower_id, followed_id)、Favorite (user_id, article_id)、ArticleTag (article_id, tag_id)
- **唯一约束**：User(email), User(username), Article(slug), Tag(name)

## 七、API 端点 (20 个)

| 模块 | 方法 | 端点 | 认证 |
|------|------|------|------|
| 用户 | POST | /api/users | 否 |
| 用户 | POST | /api/users/login | 否 |
| 用户 | GET | /api/user | 是 |
| 用户 | PUT | /api/user | 是 |
| 资料 | GET | /api/profiles/:username | 否 |
| 资料 | POST | /api/profiles/:username/follow | 是 |
| 资料 | DELETE | /api/profiles/:username/follow | 是 |
| 文章 | GET | /api/articles | 否 |
| 文章 | GET | /api/articles/feed | 是 |
| 文章 | GET | /api/articles/:slug | 否 |
| 文章 | POST | /api/articles | 是 |
| 文章 | PUT | /api/articles/:slug | 是 |
| 文章 | DELETE | /api/articles/:slug | 是 |
| 收藏 | POST | /api/articles/:slug/favorite | 是 |
| 收藏 | DELETE | /api/articles/:slug/favorite | 是 |
| 评论 | GET | /api/articles/:slug/comments | 否 |
| 评论 | POST | /api/articles/:slug/comments | 是 |
| 评论 | DELETE | /api/articles/:slug/comments/:id | 是 |
| 标签 | GET | /api/tags | 否 |

## 八、安全设计

- GET 请求公开访问（未登录可读），登录/注册端点完全公开
- POST/PUT/DELETE 需要 JWT 认证
- JWT 从 `Authorization: Token xxx` 头解析（RealWorld 规范使用 `Token` 前缀而非 `Bearer`）
- 未认证用户：`@AuthenticationPrincipal` 为 null，服务层通过 `currentUser != null` 控制个性化数据（favorited/following）
- 密码使用 BCrypt 加密存储

## 九、业务逻辑

| 服务 | 职责 |
|------|------|
| AuthService | 注册（唯一性校验）、登录（密码验证） |
| UserService | 获取/更新当前用户信息 |
| ProfileService | 查看资料、关注/取消关注 |
| ArticleService | 文章 CRUD、Feed 流、收藏、标签筛选、Slug 生成 |
| CommentService | 评论增删（仅作者或文章作者可删） |
| TagService | 查询所有标签 |

### Slug 生成策略
1. title → kebab-case（小写、非字母数字替换为 `-`）
2. 冲突时追加 UUID 前 8 位
