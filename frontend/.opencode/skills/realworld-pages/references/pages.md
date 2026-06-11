# RealWorld 页面详细规范

按 RealWorld 官方模板规范实现以下 8 个页面。

---

## 1. Home (首页)

**路由**: `/`

**结构**:
- **Banner 区域**: 展示 logo "conduit" 和标语 "A place to share your knowledge."
- **标签栏 (col-md-3)**: 侧边栏展示 "Popular Tags" 标签列表
- **内容区 (col-md-9)**:
  - **Tab 切换**: `Your Feed`（需登录）和 `Global Feed`
  - **文章列表**: 每篇文章包含
    - 作者头像 + 名字 + 发布日期
    - 收藏按钮 + 数量
    - 标题 + 描述
    - 标签列表
    - 点击跳转文章详情
  - **分页**: 使用 `.pagination` 组件

**API**:
- `GET /api/tags` - 获取标签列表
- `GET /api/articles` - 获取文章列表（支持 `tag`, `author`, `favorited` 参数）
- `GET /api/articles/feed` - 获取关注者文章（需认证）

---

## 2. Login (登录页)

**路由**: `/login`

**结构**:
- 居中容器 `.auth-page`
- 标题 "Sign in"
- 链接 "Need an account?" 指向注册页
- 表单: Email 输入框, Password 输入框
- 提交按钮 "Sign in"
- 错误消息列表 `.error-messages`

**API**:
- `POST /api/users/login`

---

## 3. Register (注册页)

**路由**: `/register`

**结构**:
- 居中容器 `.auth-page`
- 标题 "Sign up"
- 链接 "Have an account?" 指向登录页
- 表单: Username 输入框, Email 输入框, Password 输入框
- 提交按钮 "Sign up"
- 错误消息列表 `.error-messages`

**API**:
- `POST /api/users`

---

## 4. Settings (设置页)

**路由**: `/settings`

**需认证**

**结构**:
- 标题 "Your Settings"
- 表单字段:
  - 头像 URL 输入框 (placeholder: "URL of profile picture")
  - 用户名输入框 (placeholder: "Your Name")
  - 个人简介文本域 (placeholder: "Short bio about you", rows=8)
  - Email 输入框
  - 新密码输入框 (placeholder: "New Password")
- 提交按钮 "Update Settings"
- 分割线 `<hr>`
- 退出登录按钮 `.btn.btn-outline-danger`

**API**:
- `GET /api/user` - 获取当前用户
- `PUT /api/user` - 更新用户信息

---

## 5. Editor (创建/编辑文章页)

**路由**: `/editor` (新建) 或 `/editor/:slug` (编辑)

**需认证**

**结构**:
- 标题 "Article Title" 输入框
- 描述输入框 (placeholder: "What's this article about?")
- Markdown 编辑器文本域 (placeholder: "Write your article (in markdown)", rows=8)
- 标签输入框 (placeholder: "Enter tags")
- 标签展示区 `.tag-list` (已添加的标签带删除按钮)
- 发布按钮 "Publish Article"
- 错误消息列表

**API**:
- `POST /api/articles` - 创建文章
- `PUT /api/articles/:slug` - 更新文章

**注意**: 
- 编辑模式需先调用 `GET /api/articles/:slug` 加载文章数据
- slug 可从标题自动生成

---

## 6. Article (文章详情页)

**路由**: `/article/:slug`

**结构**:
- **Banner 区域**: 标题 + 作者信息 + 操作按钮
  - 作者头像 + 名字 + 日期
  - 关注按钮 (未关注时) / 已关注 (已关注时)
  - 收藏按钮 + 数量
  - 编辑按钮 (仅作者可见)
  - 删除按钮 (仅作者可见)
- **文章内容区**: 渲染 Markdown 正文
- **标签列表**
- **底部操作栏**: 重复作者信息和操作按钮
- **评论区域 (col-md-8 offset-md-2)**:
  - 评论表单 (需登录)
  - 评论列表
  - 每条评论: 头像 + 名字 + 日期 + 内容 + 删除按钮 (仅评论者可见)

**API**:
- `GET /api/articles/:slug` - 获取文章
- `DELETE /api/articles/:slug` - 删除文章 (仅作者)
- `POST /api/articles/:slug/favorite` - 收藏
- `DELETE /api/articles/:slug/favorite` - 取消收藏
- `POST /api/profiles/:username/follow` - 关注
- `DELETE /api/profiles/:username/follow` - 取消关注
- `GET /api/articles/:slug/comments` - 获取评论
- `POST /api/articles/:slug/comments` - 添加评论
- `DELETE /api/articles/:slug/comments/:id` - 删除评论

**注意**: 使用 Markdown 渲染库 (如 marked) 渲染文章 body

---

## 7. Profile (个人资料页)

**路由**: `/profile/:username` 或 `/profile/:username/favorites`

**结构**:
- **用户信息区 `.user-info`**:
  - 头像 (`.user-img`)
  - 用户名
  - 个人简介
  - 关注按钮 (非本人时显示)
  - 编辑设置按钮 (本人时显示)
- **内容区**:
  - Tab 切换: "My Articles" / "Favorited Articles"
  - 文章列表 (同 Home 页)
  - 分页

**API**:
- `GET /api/profiles/:username` - 获取用户资料
- `GET /api/articles?author=:username` - 获取用户文章
- `GET /api/articles?favorited=:username` - 获取用户收藏
- `POST /api/profiles/:username/follow` - 关注
- `DELETE /api/profiles/:username/follow` - 取消关注

---

## 8. Layout (布局组件)

### Header 导航栏

**未登录时**:
```html
<nav class="navbar navbar-light">
  <div class="container">
    <a class="navbar-brand" href="/">conduit</a>
    <ul class="nav navbar-nav pull-xs-right">
      <li class="nav-item"><a class="nav-link active" href="/">Home</a></li>
      <li class="nav-item"><a class="nav-link" href="/login">Sign in</a></li>
      <li class="nav-item"><a class="nav-link" href="/register">Sign up</a></li>
    </ul>
  </div>
</nav>
```

**已登录时**:
```html
<nav class="navbar navbar-light">
  <div class="container">
    <a class="navbar-brand" href="/">conduit</a>
    <ul class="nav navbar-nav pull-xs-right">
      <li class="nav-item"><a class="nav-link" href="/">Home</a></li>
      <li class="nav-item"><a class="nav-link" href="/editor"><i class="ion-compose"></i>&nbsp;New Article</a></li>
      <li class="nav-item"><a class="nav-link" href="/settings"><i class="ion-gear-a"></i>&nbsp;Settings</a></li>
      <li class="nav-item"><a class="nav-link" href="/profile/{username}"><img class="user-pic" />{username}</a></li>
    </ul>
  </div>
</nav>
```

### Footer
```html
<footer>
  <div class="container">
    <a href="/" class="logo-font">conduit</a>
    <span class="attribution">An interactive learning project. Code & design licensed under MIT.</span>
  </div>
</footer>
```

---

## 共享组件

### ArticlePreview (文章预览)
- 作者头像 + 名字 + 日期
- 收藏按钮 + 数量
- 标题 + 描述 + "Read more..."
- 标签列表

### TagList (标签列表)
- `.tag-pill` 样式的标签

### Pagination (分页)
- `.pagination` 组件，`.page-item.active` 表示当前页

### ErrorMessages (错误消息)
- `.error-messages` 列表显示表单验证错误
