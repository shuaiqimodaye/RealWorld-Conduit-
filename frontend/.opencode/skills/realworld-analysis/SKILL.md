---
name: realworld-analysis
description: 分析 RealWorld 项目功能实现。当需要分析项目的某个功能（如分页、认证、文章CRUD、评论等）的实现原理、数据流向、代码结构时使用。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: code-analysis
---

# RealWorld 项目功能分析

## 技术栈背景

- **框架**: Vue 3 (Composition API + `<script setup>`)
- **语言**: TypeScript
- **路由**: Vue Router
- **状态管理**: Pinia
- **HTTP**: Fetch API
- **API Base URL**: `/api` (开发环境代理到后端)

## 1. 功能分析流程

### 1.1 确定分析范围

分析一个功能时，需要追踪三个层次：

```
┌─────────────────────────────────────────────────────────┐
│                    视图层 (views/)                       │
│    - 用户界面交互                                        │
│    - 事件处理                                            │
│    - 模板渲染                                            │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                   状态层 (stores/)                       │
│    - Pinia store 管理状态                                │
│    - 业务逻辑处理                                        │
│    - API调用编排                                         │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                   API层 (api/index.ts)                  │
│    - HTTP请求封装                                        │
│    - 请求/响应处理                                       │
└────────────────────────┬────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│                   后端 (localhost:8080)                  │
│    - 数据库操作                                          │
│    - 业务逻辑                                            │
└─────────────────────────────────────────────────────────┘
```

### 1.2 追踪数据流

使用 grep 工具搜索关键词：

- 功能名/按钮文本
- API endpoint
- Store actions
- 事件名/emit名

### 1.3 绘制图表

使用 PlantUML 绘制：

- **时序图**: 用户交互 → 视图 → Store → API → 后端
- **状态图**: 状态变化流转
- **流程图**: 业务流程

## 2. 项目结构速查表

```
src/
├── api/
│   └── index.ts          # API请求封装，包含所有endpoint
├── components/
│   ├── ArticlePreview.vue # 文章预览卡片
│   └── ...                # 其他通用组件
├── stores/
│   ├── auth.ts            # 认证状态 (登录/注册/登出)
│   ├── articles.ts        # 文章状态 (列表/详情/收藏)
│   ├── comments.ts        # 评论状态
│   └── tags.ts            # 标签状态
├── views/
│   ├── Home.vue           # 首页 (文章列表+标签+分页)
│   ├── Login.vue          # 登录页
│   ├── Register.vue       # 注册页
│   ├── Settings.vue       # 设置页
│   ├── Editor.vue         # 文章编辑/创建
│   ├── Article.vue        # 文章详情页
│   └── Profile.vue        # 用户资料页
├── router/
│   └── index.ts           # 路由配置
└── App.vue                # 根组件
```

## 3. 分析模板

````markdown
# [功能名] 分析报告

## 1. 功能概述

- 功能描述
- 使用场景
- 预期行为

## 2. 核心实现

### 2.1 视图层

- 文件路径: `src/views/[view].vue`
- 关键代码段
- 事件处理

### 2.2 状态层

- 文件路径: `src/stores/[store].ts`
- Store actions
- State管理

### 2.3 API层

- 文件路径: `src/api/index.ts`
- Endpoint
- 请求参数
- 响应格式

## 3. 数据流图

```plantuml
@startuml
[用户操作] --> [视图组件]
[视图组件] --> [Pinia Store]
[Pinia Store] --> [API层]
[API层] --> [后端API]
[后端API] --> [API层]: 响应数据
[API层] --> [Pinia Store]: 更新状态
[Pinia Store] --> [视图组件]: 触发更新
[视图组件] --> [用户]: 渲染结果
@enduml
```

## 4. 关键代码

### 核心算法/逻辑

```typescript
// 关键代码1
```

## 5. 总结

- 实现亮点
- 可优化点

## 4. 分析示例：分页功能

### 4.1 功能概述

分页功能允许用户浏览大量文章，通过点击页码或输入页码跳转到指定页面。

### 4.2 核心实现

#### 视图层 (`src/views/Home.vue`)

```typescript
// 页码计算
const totalPages = computed(() => Math.ceil(articlesCount.value / 10))

// 可见页码（智能省略）
const visiblePages = computed(() => {
  const pages: (number | string)[] = []
  const total = totalPages.value
  const current = currentPage.value

  if (total <= 7) {
    for (let i = 1; i <= total; i++) pages.push(i)
  } else {
    pages.push(1)
    if (current > 3) pages.push('...')
    const start = Math.max(2, current - 1)
    const end = Math.min(total - 1, current + 1)
    for (let i = start; i <= end; i++) pages.push(i)
    if (current < total - 2) pages.push('...')
    pages.push(total)
  }
  return pages
})

// 页码切换
async function changePage(page: number) {
  if (isLoading.value || page === currentPage.value) return
  isLoading.value = true
  try {
    articlesStore.setPage(page)
    router.push({ query: { page: page.toString() } })
    await loadArticles()
  } finally {
    isLoading.value = false
  }
}
```
````

#### 状态层 (`src/stores/articles.ts`)

```typescript
async fetchArticles(tag?: string) {
  const params: Record<string, string | number> = {
    limit: 10,
    offset: (this.currentPage - 1) * 10,  // 关键计算
  }
  const result = await api.getArticles(params)
  this.articles = result.articles || []
  this.articlesCount = result.articlesCount ?? 0
}

setPage(page: number) {
  this.currentPage = page
}
```

#### API层 (`src/api/index.ts`)

```typescript
getArticles: (params?: {
  tag?: string
  author?: string
  favorited?: string
  limit?: number
  offset?: number
}) => {
  const query = params ? '?' + new URLSearchParams(params as Record<string, string>).toString() : ''
  return request<{ articles: Article[]; articlesCount?: number }>(`/articles${query}`)
}
```

### 4.3 数据流时序图

```plantuml
@startuml
actor User
participant "Home.vue" as View
participant "articlesStore" as Store
participant "API Layer" as API
participant "Backend" as Backend

User -> View : 点击页码按钮
View -> View : changePage(page)

alt URL同步
    View -> View : router.push({ query: { page } })
end

View -> Store : setPage(page)
Store -> API : getArticles({ limit: 10, offset: (page-1)*10 })
API -> Backend : GET /api/articles?limit=10&offset=20
Backend -> Backend : SQL: OFFSET 20 LIMIT 10
Backend -> API : { articles: [...], articlesCount: 161 }
API -> Store : 更新 articles 和 articlesCount
Store --> View : 返回新数据
View -> View : 更新 visiblePages
View -> User : 渲染新页面内容

note right of Backend
  offset = (page - 1) * limit
  第3页 → offset = 20
end note
@enduml
```

### 4.4 分页状态流转

```plantuml
@startuml
state "初始加载" as S1
state "URL参数解析" as S2
state "加载数据" as S3
state "渲染列表+分页栏" as S4
state "用户点击页码" as S5

[*] --> S1 : 用户访问首页
S1 --> S2 : onMounted
S2 -> S3 : 解析 ?page=N
S3 --> S4
S4 --> S5 : 点击第N页
S5 -> S3 : 重新加载
S5 -> S2 : URL刷新
@enduml
```

### 4.5 总结

| 层面         | 实现                                               |
| ------------ | -------------------------------------------------- |
| **分页参数** | `limit=10`, `offset=(page-1)*10`                   |
| **总页数**   | `Math.ceil(articlesCount / 10)`                    |
| **页码省略** | 总页>7时，显示 `1 ... 当前-1 当前 当前+1 ... 总页` |
| **URL同步**  | `router.push({ query: { page } })`                 |
| **快速跳转** | 输入框 + GO 按钮                                   |
| **切换重置** | 切换标签/Tab时 `currentPage = 1`                   |

## 5. 保存分析结果

### 5.1 保存路径规范

```
docs/analysis/[功能名]-analysis.md
```

示例：

- `docs/analysis/pagination-analysis.md`
- `docs/analysis/authentication-analysis.md`
- `docs/analysis/article-crud-analysis.md`

### 5.2 创建分析文档

````markdown
# [功能名] 分析报告

> 分析日期: YYYY-MM-DD
> 分析者: Claude

## 1. 功能概述

[功能描述]

## 2. 核心实现

### 2.1 视图层

- 文件: `src/views/[file].vue`
- 关键逻辑

### 2.2 状态层

- 文件: `src/stores/[store].ts`
- Store actions

### 2.3 API层

- 文件: `src/api/index.ts`
- Endpoint

## 3. 数据流图

[PlantUML时序图]

## 4. 关键代码

```typescript
;[核心代码]
```
````

## 5. 总结

- 实现亮点
- 可优化点
- 相关链接

````

### 5.3 PlantUML图表使用

在markdown中嵌入PlantUML：

```markdown
```plantuml
@startuml
...图表内容...
@enduml
````

```

推荐工具：
- **在线渲染**: https://www.plantuml.com/plantuml/uml/
- **VS Code插件**: PlantUML extension
- **Markdown预览**: MarkText, Typora

### 5.4 执行步骤

1. 完成功能分析
2. 创建文档目录: `mkdir -p docs/analysis`
3. 创建分析文档
4. 插入时序图/状态图
5. 添加总结和关键代码

---

## 附录：常用搜索关键词

| 功能 | 搜索关键词 |
|------|-----------|
| 认证 | login, register, logout, token, auth |
| 文章列表 | articles, fetchArticles, getArticles |
| 分页 | pagination, limit, offset, page |
| 评论 | comments, addComment, deleteComment |
| 收藏 | favorite, unfavorite |
| 用户资料 | profile, getProfile, follow |
| 标签 | tags, getTags, tagList |
```
