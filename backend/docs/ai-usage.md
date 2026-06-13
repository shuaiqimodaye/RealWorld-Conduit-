# AI 使用记录

> 项目: RealWorld Conduit 博客系统
> AI 工具: Opencode (Claude)
> 时间: 2026年6月

## 目录

1. [功能 1：JPA 实体创建](#功能-1jpa-实体创建)
2. [功能 2：DTO 层实现](#功能-2dto-层实现)
3. [功能 3：Repository 层实现](#功能-3repository-层实现)
4. [功能 4：Service 业务逻辑](#功能-4service-业务逻辑)
5. [功能 5：Controller 层实现](#功能-5controller-层实现)
6. [功能 6：Security 安全配置](#功能-6security-安全配置)
7. [功能 7：构建系统迁移](#功能-7构建系统迁移)
8. [功能 8：API 端到端测试](#功能-8api-端到端测试)
9. [AI 失败案例总结](#ai-失败案例总结)

---

## 功能 1：JPA 实体创建

### 任务描述
创建 Article、Comment、Tag、Follow、Favorite 五个 JPA 实体类，含关联关系和唯一约束。

### Prompt 示例

**初始 Prompt:**
```
创建 Article、Comment、Tag、Follow、Favorite 实体类，使用 JPA 注解，包含关联关系和唯一约束
```

**修正 Prompt:**
```
Article 与 Tag 之间需要通过 ArticleTag 中间表关联，使用 @OneToMany + @ManyToOne 而非 @ManyToMany
```

### Prompt 演化过程
1. 初始生成 → AI 输出基本结构，但 Article-Tag 使用 `@ManyToMany`
2. 发现问题 → `@ManyToMany` 的中间表不可直接查询，无法扩展
3. 修正 Prompt → 要求使用独立实体 ArticleTag
4. 最终输出 → 完整的 6 个实体，含复合唯一约束

### AI 输出处理
- Article body 字段添加 `@Lob` + `columnDefinition = "CLOB"`
- 所有实体添加 `@Builder` 注解
- Follow/Favorite 添加 `@UniqueConstraint`
- 删除 Article 中冗余的 `@OneToMany cascade` 配置

---

## 功能 2：DTO 层实现

### 任务描述
创建符合 RealWorld API 规范的请求/响应 DTO，含 Jakarta Validation 校验。

### Prompt 示例

**初始 Prompt:**
```
创建 RealWorld API 的 DTO 类，请求格式为 { user/article/comment: {...} }，响应格式一致
```

**修正 Prompt:**
```
将 CreateArticleRequest 和 UpdateArticleRequest 拆分为两个独立文件
```

### Prompt 演化过程
1. 初始生成 → AI 创建一个 ArticleRequest 类，内部包含 Create 和 Update 内部类
2. 发现问题 → Controller 中 `request.getArticle()` 无法区分 Create/Update 类型
3. 修正 Prompt → 要求拆分为独立文件
4. 最终输出 → 两个独立 DTO，各自承担单一职责

### AI 输出处理
- CommentRequest 添加 `@NotBlank` 校验
- SingleArticleResponse 内部类添加 `@Builder`
- 保留 UserResponse 的 `fromUser` 工厂方法

---

## 功能 3：Repository 层实现

### 任务描述
创建 6 个 JPA Repository 接口，包含自定义查询方法（标签筛选、Feed 流、分页）。

### Prompt 示例

**初始 Prompt:**
```
创建 ArticleRepository 等仓库接口，包含按标签/作者/收藏筛选、Feed 流查询方法
```

**修正 Prompt:**
```
每种筛选查询都需要对应的 count 方法，用于计算总记录数
```

### Prompt 演化过程
1. 初始生成 → AI 输出正确的 `@Query` 方法，但缺少 count 方法
2. 发现问题 → 分页查询需要总记录数，缺少 `countBy*` 导致无法分页
3. 修正 Prompt → 要求补充 count 方法
4. 最终输出 → 每组查询都有对应的 count 方法

### AI 输出处理
- ArticleRepository.findByTag 使用 JOIN FETCH 避免 N+1
- 调整方法名以匹配 Spring Data JPA 命名规范

---

## 功能 4：Service 业务逻辑

### 任务描述
实现 Profile、Article、Comment、Tag 服务层，含关注/取消关注、文章 CRUD/Feed/收藏、评论增删。

### Prompt 示例

**初始 Prompt:**
```
创建 ArticleService，支持 CRUD、Feed、收藏功能，使用 JPA Repository
```

**修正 Prompt:**
```
服务方法参数改成原始类型（String title, String description 等），Controller 负责从 DTO 提取
```

### Prompt 演化过程
1. 初始生成 → AI 使用 DTO 类型作为服务方法参数（`CreateArticleData` / `UpdateArticleData`）
2. 发现问题 → Controller 必须感知 DTO 内部结构，分层耦合
3. 修正 Prompt → 要求使用原始类型参数
4. 最终输出 → 所有服务方法接受原始类型，Controller 负责 DTO 提取

### AI 输出处理
- 所有方法签名改为原始类型参数而非 DTO
- follower/followed 检查从 UserService 移到 ProfileService
- 抽取 `toSingleArticleResponse` 和 `toArticleItem` 私有方法避免重复
- 统一 ISO 日期格式使用 `DateTimeFormatter`

---

## 功能 5：Controller 层实现

### 任务描述
创建 REST 控制器，实现 16 个 API 端点，含参数校验和 `@AuthenticationPrincipal` 用户注入。

### Prompt 示例

**初始 Prompt:**
```
创建 ProfileController、ArticleController、TagController，使用 @AuthenticationPrincipal 获取用户
```

### Prompt 演化过程
1. 初始生成 → AI 输出基本控制器结构
2. 发现问题 → ArticleController 中 create/update 请求对象类型混乱（仍引用合并的 DTO）
3. 修复方式 → 前述 DTO 拆分后重新生成 Controller
4. 最终输出 → 结构清晰，各端点类型正确

### AI 输出处理
- 修正 `updateArticle` 的请求体类型（从 Create 改为 Update）
- 调整 `@Valid` 位置（createComment 时校验 CommentRequest）
- 统一 `ResponseEntity` 返回格式

---

## 功能 6：Security 安全配置

### 任务描述
配置 Spring Security，GET 请求公开访问，POST/PUT/DELETE 需要 JWT 认证。

### Prompt 示例

**初始 Prompt:**
```
更新 SecurityConfig，让 GET 请求不需要登录，但 POST/PUT/DELETE 需要登录
```

### Prompt 演化过程
1. 初始生成 → AI 输出 `.requestMatchers(HttpMethod.GET, "/api/**").permitAll()`
2. 发现问题 → 过于宽泛，`GET /api/user`（获取当前用户）也被公开
3. 修正 Prompt → 要求明确列出公开的 GET 路径
4. 最终输出 → 精确路径匹配

### AI 输出处理
- 添加 `import HttpMethod`

---

## 功能 7：构建系统迁移

### 任务描述
由于 Gradle wrapper 下载超时，将构建系统从 Gradle 迁移至 Maven。

### Prompt 示例

**初始 Prompt:**
```
将 build.gradle 转换为 Maven pom.xml，依赖版本保持一致
```

### Prompt 演化过程
1. 初始生成 → AI 输出正确的 POM 文件
2. 验证 → `mvn compile` 成功，`mvn test` 通过，`mvn spring-boot:run` 启动成功
3. 无演化，一次性通过

### AI 输出处理
直接使用，无需修改。

---

## 功能 8：API 端到端测试

### 任务描述
启动后端服务，测试全部 API 端点的正确性和 JSON 响应格式。

### Prompt 示例

**初始 Prompt:**
```
帮我测试后端 API，使用 Invoke-RestMethod 发送请求
```

### Prompt 演化过程
无演化，一次性通过。

### AI 输出处理
将 curl 命令转换为 PowerShell `Invoke-RestMethod`，处理 Windows PowerShell 的 cmdlet 别名差异。

---

## AI 失败案例总结

### 失败案例 1：Article-Tag 关系误用 @ManyToMany

**场景：** 创建 JPA 实体时，AI 使用 `@ManyToMany` 关联 Article 和 Tag。

**问题描述：**
- `@ManyToMany` 的中间表由 Hibernate 自动管理，无法直接查询
- 无法向中间表添加额外字段（如排序、创建时间）
- 查询 tagList 时需要 JOIN 操作，`@ManyToMany` 的默认行为不可控

**影响：** 需要重新设计实体结构，引入 ArticleTag 独立实体。

**解决方案：** 改用两个 `@OneToMany` + `@ManyToOne` 关系，通过 ArticleTag 独立实体维护关联。

**教训：** 对于需要查询中间表或未来可能扩展的多对多关系，始终使用独立实体而非 `@ManyToMany`。

---

### 失败案例 2：Create/Update DTO 未分离

**场景：** 创建 DTO 时，AI 将 Create 和 Update 合并到同一个类中（使用内部类）。

**问题描述：**
```java
public class ArticleRequest {
    private CreateArticle article;   // 用于 POST
    private UpdateArticle article;   // 用于 PUT — 同名冲突！
}
```
- Spring 反序列化 JSON 时 `{"article": {...}}` 绑定到名为 `article` 的字段
- 编译器无法区分 `CreateArticle` 和 `UpdateArticle`
- Controller 中 `request.getArticle()` 返回类型不明确

**影响：** 同一个请求体类型无法同时满足 Create（全部必填）和 Update（全部可选）的需求。

**解决方案：** 拆分为 `CreateArticleRequest` 和 `UpdateArticleRequest` 两个独立文件。

**教训：** DTO 设计应遵循单一职责原则，Create 和 Update 即使结构相似也应分开。

---

### 失败案例 3：服务层与 DTO 耦合

**场景：** 实现 Service 层时，AI 将 DTO 类型作为服务方法参数。

**问题描述：**
```java
// AI 生成（错误）
public SingleArticleResponse createArticle(CreateArticleData data) { ... }

// 手动修正（正确）
public SingleArticleResponse createArticle(String title, String description, String body, List<String> tagList, User author) { ... }
```
- Service 直接依赖 DTO 类型，违反分层架构原则
- Controller 必须感知 DTO 内部结构才能调用 Service
- 无法在 Controller 之外复用 Service（如测试、批处理脚本）

**影响：** 需重写所有服务方法签名，涉及 5 个 Service 类。

**解决方案：** 服务方法接受原始类型参数，Controller 负责从 DTO 提取字段。

**教训：** 分层架构中，Service 层应依赖 Repository/Entity，不依赖 DTO。DTO 是 Controller 层的关注点。

---

### 失败案例 4（附加）：Security 路径匹配过于宽泛

**场景：** 配置 Spring Security 时，AI 使用 `HttpMethod.GET, "/api/**"` 匹配所有 GET 请求。

**问题描述：**
```java
// AI 生成（错误 — GET /api/user 也被公开）
.requestMatchers(HttpMethod.GET, "/api/**").permitAll()

// 手动修正（正确）
.requestMatchers("/api/users/**").permitAll()
.requestMatchers(HttpMethod.GET, "/api/articles/**").permitAll()
.requestMatchers(HttpMethod.GET, "/api/profiles/**").permitAll()
.requestMatchers("/api/tags").permitAll()
.anyRequest().authenticated()
```
- `GET /api/user`（获取当前用户）被公开，无需 Token 即可访问
- 所有 GET 端点一概公开，过于粗放

**影响：** 敏感用户信息端点暴露。

**解决方案：** 明确列出每个公开路径，而非使用通配符。

**教训：** Security 配置应遵循最小权限原则，精确列出公开路径而非使用通配符。

---

## 功能 9：AI Code Review 发现并修复隐藏缺陷

### 任务描述
在项目基础功能完成后，使用 AI 进行全量代码审查，发现前端-后端契约不一致、安全漏洞、逻辑错误等问题。

### 审查结果

| 严重程度 | 数量 | 关键问题 |
|----------|------|----------|
| Critical | 2 | Auth响应未包装、Comment类型未导入 |
| Security | 3 | 存储型XSS(v-html+marked)、Feed端点未保护、CORS未配置 |
| High | 3 | Forbidden/Unauthorized混淆、分页除零、头像优先级错误 |

### Prompt 示例

**初始 Prompt:**
```
Review the RealWorld project at [path] for code quality issues, bugs, 
incomplete features, and areas for improvement. Check backend (Spring Boot Java) 
and frontend (Vue 3 + TypeScript). Be very thorough.
```

**审查结果处理:**
- AI 报告了 20+ 个问题，手动确认后修复了前 8 个优先级最高的问题
- 部分问题（如 CORS 配置、重复代码、非确定性测试）标记为后续迭代

### AI 输出处理
- 不直接使用 AI 生成的代码修改，而是根据 AI 问题报告手动编码修复
- 每个修复都经过编译验证（mvn compile + vite build）
- 修复后通过 mvn test 确保回归测试通过

---

## 功能 10：DOMPurify XSS 防御集成

### 任务描述
前端 Article.vue 使用 `marked` 将 Markdown 渲染为 HTML 并通过 `v-html` 输出，存在存储型 XSS 风险。

### Prompt 示例
```
Article.vue中使用marked将markdown转为HTML并通过v-html渲染,
如何防止XSS攻击?
```

### AI 输出处理
- AI 建议使用 DOMPurify 库
- 安装 `dompurify` + `@types/dompurify`
- 在 renderedBody computed 中添加 `DOMPurify.sanitize()`
- 验证前端构建成功

---

## 新增失败案例

### 失败案例 5：Auth 响应未按 RealWorld 规范包装

**场景：** AuthController 直接返回 `UserResponse` 对象，前端期望 `{ user: User }`。

**问题描述：**
```java
// 后端返回（错误）
{ "email": "...", "token": "...", "username": "..." }

// 前端期望
{ "user": { "email": "...", "token": "...", "username": "..." } }
```

- 前端所有 auth 相关请求都通过 `request<{ user: User }>()` 解包
- 后端直接返回扁平对象导致 `result.user` 为 `undefined`
- 整个用户认证流程完全不可用

**影响：** 注册、登录、用户信息获取全部功能不可用。

**解决方案：** 将所有 AuthController 方法的返回值包装为 `Map.of("user", response)`。

**教训：** 前后端分离开发中，API 契约一致性是最基本的要求。应始终先确认前后端约定的 JSON 格式。

---

### 失败案例 6：Feed 端点安全配置遗漏

**场景：** `/api/articles/feed` 端点被 `GET /api/articles/**` 通配规则覆盖，无需认证即可访问。

**问题描述：**
```java
// SecurityConfig（错误）
.requestMatchers(HttpMethod.GET, "/api/articles/**").permitAll()

// 实际路由
GET /api/articles/feed  ← 被上述规则匹配，无需 Token
```

- Feed 是"关注用户的文章流"，必须登录后才能查看
- 通配符 `**` 匹配了所有以 `/api/articles/` 开头的路由

**影响：** 敏感的用户关注信息和个性化内容暴露给未认证用户。

**解决方案：** 将 feed 的认证规则放在通配规则之前：
```java
.requestMatchers("/api/articles/feed").authenticated()
.requestMatchers(HttpMethod.GET, "/api/articles/**").permitAll()
```

**教训：** Spring Security 的规则是有序的，特定路径匹配必须放在通配之前。

---

### 失败案例 7：Vue computed 与 store 属性值恒等导致 watch 死代码

**场景：** Home.vue 中 watch 监听 `currentPage` computed，但 `currentPage` 返回 `articlesStore.currentPage`。

**问题描述：**
```ts
const currentPage = computed(() => articlesStore.currentPage)

watch([feedType, activeTag, currentPage], () => {
  if (currentPage.value === articlesStore.currentPage) return  // 恒为 true!
  router.push(...)
  loadArticles()
})
```

- `currentPage.value` 和 `articlesStore.currentPage` 是同一个值
- 条件 `currentPage.value === articlesStore.currentPage` 永远为 true
- watch 内的路由跳转和数据加载代码永不执行

**影响：** 切换标签分类、文章类型时不会更新 URL 查询参数。

**解决方案：** 移除 dead condition，改为监听到 feedType/activeTag 变化时自动重置到第1页。

**教训：** computed 属性的缓存机制可能导致与源头值"恒等"的问题，在 watch 中使用 computed 时需要特别注意。
