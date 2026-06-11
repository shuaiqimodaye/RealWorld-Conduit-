---
name: realworld-api
description: 封装 RealWorld API 请求层。使用当需要统一处理 API 调用、认证头和错误响应时。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: frontend-development
---

# RealWorld API 层封装

## Base URL

```
https://api.realworld.show/api
```

## 请求封装

```typescript
// src/api/index.ts
const BASE_URL = 'https://api.realworld.show/api'

async function request<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const token = localStorage.getItem('token')
  
  const headers: HeadersInit = {
    'Content-Type': 'application/json',
    ...(token && { Authorization: `Token ${token}` }),
    ...options.headers,
  }

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers,
  })

  if (response.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    window.location.href = '/login'
    throw new Error('Unauthorized')
  }

  if (!response.ok) {
    const error = await response.json()
    throw error
  }

  return response.json()
}

export const api = {
  // 用户
  login: (data: { email: string; password: string }) =>
    request('/users/login', { method: 'POST', body: JSON.stringify({ user: data }) }),
  
  register: (data: { username: string; email: string; password: string }) =>
    request('/users', { method: 'POST', body: JSON.stringify({ user: data }) }),
  
  getCurrentUser: () => request('/user'),
  
  updateUser: (data: object) =>
    request('/user', { method: 'PUT', body: JSON.stringify({ user: data }) }),

  // 文章
  getArticles: (params?: object) => {
    const query = params ? '?' + new URLSearchParams(params).toString() : ''
    return request(`/articles${query}`)
  },
  
  getArticle: (slug: string) => request(`/articles/${slug}`),
  
  createArticle: (data: object) =>
    request('/articles', { method: 'POST', body: JSON.stringify({ article: data }) }),
  
  updateArticle: (slug: string, data: object) =>
    request(`/articles/${slug}`, { method: 'PUT', body: JSON.stringify({ article: data }) }),
  
  deleteArticle: (slug: string) =>
    request(`/articles/${slug}`, { method: 'DELETE' }),

  // 关注
  followUser: (username: string) =>
    request(`/profiles/${username}/follow`, { method: 'POST' }),
  
  unfollowUser: (username: string) =>
    request(`/profiles/${username}/follow`, { method: 'DELETE' }),

  // 收藏
  favorite: (slug: string) =>
    request(`/articles/${slug}/favorite`, { method: 'POST' }),
  
  unfavorite: (slug: string) =>
    request(`/articles/${slug}/favorite`, { method: 'DELETE' }),

  // 评论
  getComments: (slug: string) => request(`/articles/${slug}/comments`),
  
  addComment: (slug: string, body: string) =>
    request(`/articles/${slug}/comments`, { 
      method: 'POST', 
      body: JSON.stringify({ comment: { body } }) 
    }),
  
  deleteComment: (slug: string, id: number) =>
    request(`/articles/${slug}/comments/${id}`, { method: 'DELETE' }),

  // 标签
  getTags: () => request('/tags'),
}
```

## 关键要点

1. **自动添加 Authorization 头**（如果 token 存在）
2. **401 处理**：清除 token 并重定向到登录页
3. **统一错误处理**：解析 RealWorld 错误格式 `{ errors: { body: [] } }`
4. **请求/响应格式**：所有请求体用 `{ user: {...} }` 包装，响应用 `{ user: {...} }` 解包
