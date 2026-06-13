# RealWorld Conduit 前端

## 环境要求

- Node.js 18+
- npm 或 pnpm

## 快速开始

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev
# 应用运行于 http://localhost:5173
```

## 可用脚本

| 命令 | 说明 |
|------|------|
| `npm run dev` | 启动开发服务器 |
| `npm run build` | 类型检查 + 构建 |
| `npm run test:run` | 运行单元测试 |
| `npm run test:e2e` | 运行 E2E 测试 |
| `npm run lint` | ESLint 检查 |
| `npm run format` | Prettier 格式化 |

## 技术栈

- Vue 3 + Composition API
- Vite 7
- Pinia 状态管理
- Vue Router 5
- TypeScript 5
- Vitest + Vue Test Utils
- Cypress E2E
- MSW (Mock Service Worker)
