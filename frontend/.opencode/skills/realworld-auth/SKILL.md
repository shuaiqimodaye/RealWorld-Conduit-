---
name: realworld-auth
description: 实现 RealWorld 用户认证系统。使用当需要开发登录、注册、登出和 JWT token 管理功能时。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: frontend-development
---

# RealWorld 认证系统

## 认证机制

- 使用 JWT token 认证
- Token 存储在 `localStorage`
- 请求头格式: `Authorization: Token <token>`

## 功能

### 登录
```typescript
// POST /api/users/login
const response = await fetch('https://api.realworld.show/api/users/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ user: { email, password } })
})
const { user } = await response.json()
localStorage.setItem('token', user.token)
localStorage.setItem('user', JSON.stringify(user))
```

### 注册
```typescript
// POST /api/users
const response = await fetch('https://api.realworld.show/api/users', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ user: { username, email, password } })
})
```

### 登出
```typescript
localStorage.removeItem('token')
localStorage.removeItem('user')
// 跳转到首页
```

### 更新用户
```typescript
// PUT /api/user
// 需要 Authorization 头
```

## Auth Store 设计

```typescript
// src/stores/auth.ts
import { defineStore } from 'pinia'

interface User {
  email: string
  username: string
  bio: string
  image: string
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as User | null,
    token: localStorage.getItem('token') || '',
  }),
  getters: {
    isAuthenticated: (state) => !!state.token,
  },
  actions: {
    async login(email: string, password: string) { /* ... */ },
    async register(username: string, email: string, password: string) { /* ... */ },
    logout() { /* ... */ },
    async updateUser(data: Partial<User>) { /* ... */ },
  },
})
```
