# DevBlog 技术博客系统

一个前后端分离的技术博客系统，支持文章管理、分类、Markdown 渲染和评论功能。

## 技术栈

### 前端
- **Vue 3** - 渐进式前端框架
- **Vite** - 现代化构建工具
- **Vue Router** - 路由管理
- **Pinia** - 状态管理
- **Element Plus** - UI 组件库
- **Axios** - HTTP 请求
- **Marked** - Markdown 解析
- **Highlight.js** - 代码高亮
- **Gitalk** - 评论系统

### 后端
- **Spring Boot 3.2** - Java Web 框架
- **Spring Data JPA** - ORM 框架
- **Hibernate** - ORM 实现
- **SQLite** - 轻量级数据库
- **Lombok** - 代码简化

## 项目结构

```
devblog/
├── frontend/          # 前端 Vue 项目
│   ├── src/
│   │   ├── api/      # API 请求
│   │   ├── router/   # 路由配置
│   │   ├── views/    # 页面组件
│   │   └── styles/   # 样式文件
│   └── package.json
│
└── backend/           # 后端 Spring Boot 项目
    └── src/main/java/com/devblog/
        ├── config/   # 配置类
        ├── controller/  # 控制器
        ├── entity/    # 实体类
        ├── repository/  # 数据访问层
        └── service/   # 业务逻辑层
```

## 快速开始

### 后端启动
```bash
cd backend
mvn spring-boot:run
```

### 前端启动
```bash
cd frontend
npm install
npm run dev
```

## 功能特性

- [x] 文章列表与详情
- [x] 分类管理
- [x] Markdown 支持
- [x] 代码高亮
- [x] 管理后台
- [x] 评论系统（Gitalk）
- [x] 响应式设计

## 许可证

MIT