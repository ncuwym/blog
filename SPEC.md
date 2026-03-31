# 个人技术博客项目规范

## 1. 项目概述

- **项目名称**: DevBlog
- **类型**: 全栈技术博客系统
- **核心功能**: 文章展示、分类管理、后台文章管理、GitHub 评论
- **目标用户**: 技术人员、个人开发者

## 2. 技术栈

| 层级 | 技术选型 |
|------|----------|
| 前端框架 | Vue 3 + Vite |
| UI 组件 | Element Plus |
| 路由 | Vue Router 4 |
| 状态管理 | Pinia |
| 后端 | Node.js + Express + SQLite |
| 评论系统 | Gitalk |

## 3. 页面结构

### 前台页面
- `/` - 首页（文章列表 + 分类筛选）
- `/article/:id` - 文章详情页
- `/category/:name` - 分类页
- `/about` - 关于页

### 后台页面
- `/admin` - 后台首页（文章列表）
- `/admin/article/new` - 新建文章
- `/admin/article/edit/:id` - 编辑文章
- `/admin/categories` - 分类管理

## 4. 数据库设计

### articles 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| title | TEXT | 标题 |
| content | TEXT | Markdown 内容 |
| summary | TEXT | 摘要 |
| category_id | INTEGER | 分类ID |
| tags | TEXT | 标签（JSON数组） |
| cover_image | TEXT | 封面图 |
| views | INTEGER | 阅读量 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |
| published | BOOLEAN | 是否发布 |

### categories 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | INTEGER | 主键 |
| name | TEXT | 分类名称 |
| slug | TEXT | 分类别名 |
| description | TEXT | 描述 |

## 5. UI 设计规范

### 色彩方案
- 主色: `#3B82F6` (蓝色)
- 背景色: `#F8FAFC`
- 卡片背景: `#FFFFFF`
- 文字主色: `#1E293B`
- 文字次要: `#64748B`
- 边框色: `#E2E8F0`

### 字体
- 标题: `Noto Sans SC`, sans-serif
- 正文: `Noto Sans SC`, sans-serif
- 代码: `JetBrains Mono`, monospace

### 布局
- 最大宽度: 1200px
- 侧边栏宽度: 280px
- 卡片圆角: 12px
- 间距: 24px

## 6. 功能需求

### 前台
- [x] 文章列表分页展示
- [x] 分类筛选
- [x] 标签筛选
- [x] 文章详情（Markdown 渲染）
- [x] 代码高亮
- [x] Gitalk 评论集成
- [x] 阅读量统计

### 后台
- [x] 登录验证（简单密码）
- [x] 文章 CRUD
- [x] 分类 CRUD
- [x] Markdown 编辑器
- [x] 文章发布/下架

## 7. API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/articles | 获取文章列表 |
| GET | /api/articles/:id | 获取文章详情 |
| POST | /api/articles | 创建文章 |
| PUT | /api/articles/:id | 更新文章 |
| DELETE | /api/articles/:id | 删除文章 |
| GET | /api/categories | 获取分类列表 |
| POST | /api/categories | 创建分类 |
| PUT | /api/categories/:id | 更新分类 |
| DELETE | /api/categories/:id | 删除分类 |
| POST | /api/login | 后台登录 |
