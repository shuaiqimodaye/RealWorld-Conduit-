---
name: realworld-router
description: 配置 RealWorld 项目路由。使用当需要设置 Vue Router 路由规则和导航守卫时。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: frontend-development
---

# RealWorld 路由配置

## 路由表

| 路径 | 组件 | 说明 | 认证 |
|------|------|------|------|
| `/` | Home | 首页（标签、文章列表、分页） | 可选 |
| `/login` | Login | 登录页 | 否 |
| `/register` | Register | 注册页 | 否 |
| `/settings` | Settings | 用户设置 | 需 |
| `/editor` | Editor | 创建文章 | 需 |
| `/editor/:slug` | Editor | 编辑文章 | 需 |
| `/article/:slug` | Article | 文章详情、评论 | 可选 |
| `/profile/:username` | Profile | 用户资料 | 可选 |
| `/profile/:username/favorites` | Profile | 收藏文章 | 可选 |

## 路由配置示例

```typescript
// src/router/index.ts
import { createRouter, createWebHistory } from 'vue-router'
import Home from '@/views/Home.vue'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import Settings from '@/views/Settings.vue'
import Editor from '@/views/Editor.vue'
import Article from '@/views/Article.vue'
import Profile from '@/views/Profile.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'home', component: Home },
    { path: '/login', name: 'login', component: Login },
    { path: '/register', name: 'register', component: Register },
    { path: '/settings', name: 'settings', component: Settings, meta: { requiresAuth: true } },
    { path: '/editor', name: 'editor', component: Editor, meta: { requiresAuth: true } },
    { path: '/editor/:slug', name: 'editor-edit', component: Editor, meta: { requiresAuth: true } },
    { path: '/article/:slug', name: 'article', component: Article },
    { path: '/profile/:username', name: 'profile', component: Profile },
    { path: '/profile/:username/favorites', name: 'profile-favorites', component: Profile },
  ],
})

export default router
```

## 导航守卫

在 `main.ts` 或 router 文件中添加认证检查：

```typescript
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next({ name: 'login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})
```
