---
name: realworld-stores
description: 实现 RealWorld Pinia 状态管理。使用当需要创建 auth、articles、comments 等状态管理 stores 时。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: frontend-development
---

# RealWorld Pinia Stores

## 1. Auth Store

```typescript
// src/stores/auth.ts
import { defineStore } from 'pinia'
import { api } from '@/api'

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
    async login(email: string, password: string) {
      const { user } = await api.login({ email, password })
      this.user = user
      this.token = user.token
      localStorage.setItem('token', user.token)
      localStorage.setItem('user', JSON.stringify(user))
    },
    async register(username: string, email: string, password: string) {
      const { user } = await api.register({ username, email, password })
      this.user = user
      this.token = user.token
      localStorage.setItem('token', user.token)
      localStorage.setItem('user', JSON.stringify(user))
    },
    logout() {
      this.user = null
      this.token = ''
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
    async updateUser(data: Partial<User>) {
      const { user } = await api.updateUser(data)
      this.user = user
      localStorage.setItem('user', JSON.stringify(user))
    },
  },
})
```

## 2. Articles Store

```typescript
// src/stores/articles.ts
import { defineStore } from 'pinia'
import { api } from '@/api'

interface Article {
  slug: string
  title: string
  description: string
  body: string
  tagList: string[]
  author: { username: string; following: boolean; image: string }
  favorited: boolean
  favoritesCount: number
}

export const useArticlesStore = defineStore('articles', {
  state: () => ({
    articles: [] as Article[],
    currentArticle: null as Article | null,
    articlesCount: 0,
    feed: [] as Article[],
  }),
  actions: {
    async fetchArticles(params?: { tag?: string; author?: string; favorited?: string; limit?: number; offset?: number }) {
      const { articles, articlesCount } = await api.getArticles(params)
      this.articles = articles
      this.articlesCount = articlesCount
    },
    async fetchFeed() {
      const { articles } = await api.getArticles({})
      this.feed = articles
    },
    async fetchArticle(slug: string) {
      const { article } = await api.getArticle(slug)
      this.currentArticle = article
    },
    async createArticle(data: { title: string; description: string; body: string; tagList?: string[] }) {
      const { article } = await api.createArticle(data)
      return article
    },
    async updateArticle(slug: string, data: Partial<Article>) {
      const { article } = await api.updateArticle(slug, data)
      this.currentArticle = article
      return article
    },
    async deleteArticle(slug: string) {
      await api.deleteArticle(slug)
    },
    async favorite(slug: string) {
      const { article } = await api.favorite(slug)
      return article
    },
    async unfavorite(slug: string) {
      const { article } = await api.unfavorite(slug)
      return article
    },
  },
})
```

## 3. Comments Store

```typescript
// src/stores/comments.ts
import { defineStore } from 'pinia'
import { api, type Comment } from '@/api'

export const useCommentsStore = defineStore('comments', {
  state: () => ({
    comments: [] as Comment[],
    loading: false,
  }),
  actions: {
    async fetchComments(slug: string) {
      this.loading = true
      try {
        const { comments } = await api.getComments(slug)
        this.comments = comments
      } finally {
        this.loading = false
      }
    },
    async addComment(slug: string, body: string) {
      const { comment } = await api.addComment(slug, body)
      this.comments.unshift(comment)
      return comment
    },
    async deleteComment(slug: string, id: number) {
      await api.deleteComment(slug, id)
      this.comments = this.comments.filter(c => c.id !== id)
    },
    clearComments() {
      this.comments = []
    },
  },
})
```

## 4. Tags Store

```typescript
// src/stores/tags.ts
import { defineStore } from 'pinia'
import { api } from '@/api'

export const useTagsStore = defineStore('tags', {
  state: () => ({
    tags: [] as string[],
    loading: false,
  }),

  actions: {
    async fetchTags() {
      this.loading = true
      try {
        const { tags } = await api.getTags()
        this.tags = tags
      } finally {
        this.loading = false
      }
    },
  },
})
```
