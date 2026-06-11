---
name: realworld-setup
description: 初始化 RealWorld 前端项目。使用当需要创建符合 RealWorld 规范的 Vue 3 + TypeScript 项目结构时。
license: MIT
compatibility: opencode
metadata:
  audience: developers
  workflow: frontend-development
---

# RealWorld 项目初始化

## 技术栈

- **框架**: Vue 3 (Composition API + `<script setup>`)
- **语言**: TypeScript
- **构建工具**: Vite
- **路由**: Vue Router 5
- **状态管理**: Pinia
- **HTTP 客户端**: Fetch API (原生或 axios)
- **API Base URL**: `https://api.realworld.show/api`

## 项目结构

```
src/
├── api/                 # API 请求封装
│   └── index.ts
├── components/          # 通用组件
├── router/
│   └── index.ts        # 路由配置
├── stores/              # Pinia stores
│   ├── auth.ts
│   ├── articles.ts
│   └── comments.ts
├── views/               # 页面组件
│   ├── Home.vue
│   ├── Login.vue
│   ├── Register.vue
│   ├── Settings.vue
│   ├── Editor.vue
│   ├── Article.vue
│   └── Profile.vue
├── App.vue
└── main.ts
```

## 初始化命令

```bash
npm create vite@latest realworld-frontend -- --template vue-ts
cd realworld-frontend
npm install vue-router pinia
```

## 依赖安装

```bash
npm install marked   # Markdown 渲染
```
