---
name: realworld-pages
description: 实现 RealWorld 8个页面组件。使用当需要开发 Home、Login、Register、Settings、Editor、Article、Profile 等页面时。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: frontend-development
---

# RealWorld 页面开发

## 8 个页面

| # | 页面 | 路由 | 核心功能 |
|---|------|------|----------|
| 1 | Home | `/` | 标签列表、Your Feed/Global Feed 切换、文章列表、分页 |
| 2 | Login | `/login` | 登录表单、错误提示 |
| 3 | Register | `/register` | 注册表单、错误提示 |
| 4 | Settings | `/settings` | 修改头像/用户名/简介、退出登录 |
| 5 | Editor | `/editor`, `/editor/:slug` | Markdown 编辑器、标签管理、发布 |
| 6 | Article | `/article/:slug` | Markdown 渲染、关注/收藏/评论、删除 |
| 7 | Profile | `/profile/:username` | 用户信息、我的文章/收藏列表、关注 |
| 8 | Layout | 共享 | Header (登录/未登录)、Footer |

## 页面详细规范

参考 `references/pages.md` 获取每个页面的：
- HTML 结构（基于 RealWorld 官方模板）
- API 端点
- 认证要求
- 共享组件

## API 端点参考

详细 API 格式见 `references/api-endpoints.md`。

## 关键约束

1. API Base URL: `https://api.realworld.show/api`
2. JWT token 存储在 localStorage
3. 文章 body 使用 Markdown 格式，需安装 `marked` 库渲染
4. RealWorld API 响应格式：`{ user: {...} }`, `{ article: {...} }` 等包装
5. 分页参数: `limit`（默认20）, `offset`（默认0）

## 实现顺序建议

1. **Layout** - Header/Footer（所有页面共享）
2. **Home** - 先有首页可展示
3. **Login/Register** - 认证入口
4. **Article** - 核心内容展示
5. **Editor** - 创建/编辑文章
6. **Profile** - 用户资料
7. **Settings** - 用户设置
