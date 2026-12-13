# java智学 — Java 异常处理智能学习平台（前端）

基于 **Vue 3 + Vite + Element Plus + Vue Router** 构建的前端原型。

## 技术栈

| 层 | 技术 |
|---|---|
| 页面结构 | HTML（Vue 单文件组件 `<template>`） |
| 样式布局 | CSS（冷色深色主题，Element Plus 主题变量定制） |
| 交互逻辑 | JavaScript（Vue 3 Composition API `<script setup>`） |
| UI 组件库 | Element Plus（按钮/卡片/标签/表单/抽屉/弹窗/消息等） |
| 路由 | Vue Router 4（Hash 模式） |

## 目录结构

```
src/
├── main.js                 # 入口：挂载 Vue + Element Plus + Router
├── App.vue                 # 根组件：侧栏 + 顶栏 + 路由视图 + AI 抽屉 + 搜索弹层
├── router/index.js         # 路由配置
├── store/index.js          # 轻量响应式状态（错题本 + AI 上下文）
├── styles/main.css         # 全局样式与 Element Plus 深色主题定制
├── utils/highlight.js      # Java 语法高亮 + 剪贴板
├── api/
│   ├── index.js            # 后端 27 个接口的封装（认证/用户/知识/题库/记录/AI）
│   ├── kbStore.js          # 知识库响应式数据仓库（拉取知识树/题目，构建前端视图结构）
│   └── request.js          # 统一请求封装（fetch + 鉴权头 + code 拦截）
├── data/                   # 静态参考数据（DIFF 等常量，原型期数据）
│   ├── tree.js             # 知识树（4 模块 / 16 分组 / 36 叶子，56 节点）
│   ├── content.js          # 36 个叶子知识点的讲解内容
│   ├── questions.js        # 8 道种子题
│   └── index.js            # 数据索引与查询工具
├── components/
│   ├── AppSidebar.vue      # 左侧导航
│   ├── AppTopbar.vue       # 顶部导航（搜索 + AI + 头像）
│   ├── CodeBlock.vue       # Java 代码展示 + 语法高亮 + 复制
│   ├── DifficultyTag.vue   # 难度标记（简单/中等/困难）
│   ├── EmptyState.vue      # 空数据状态
│   ├── AiAssistant.vue     # 挤入式 AI 助手边栏
│   └── SearchDialog.vue    # 知识检索弹层
└── views/
    ├── HomeView.vue        # 学习首页
    ├── KnowledgeView.vue   # 知识学习（三级知识树 + 讲解）
    ├── PracticeView.vue    # 题库（三级筛选 + 空状态）
    ├── QuestionDetailView.vue  # 题目详情（按题型渲染）
    ├── RecordsView.vue     # 学习记录（掌握度 + 错题本）
    └── ProfileView.vue     # 个人中心
```

## 运行

```bash
# 安装依赖
npm install

# 启动开发服务器（默认 http://localhost:5173）
npm run dev

# 生产构建
npm run build

# 预览构建产物
npm run preview
```

## 说明

- 数据层与知识库种子包（`knowledge_points.json` / `questions.json`）严格对应，题目通过 `kp_ids` 稳定关联知识点。
- 题库 8 道题按题型分渲染器：单选 / 多选 / 判断 / 填空 / 代码阅读；未配置题目的叶子知识点显示明确空状态。
- 前端通过 `/api` 调用后端真实接口（知识树 / 题库 / 认证 / AI 问答 / 学习记录），封装见 `src/api/`；本地开发用 Vite 代理转发到 `http://localhost:8080`，生产由 Nginx 反向代理（见根目录 `deploy/nginx.conf`）。
