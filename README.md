# 校园二手书信息管理系统

## 项目简介

基于 Spring Boot + Vue 3 的校园二手书交易平台，支持书籍发布、浏览搜索、在线交易、留言咨询等功能。

## 技术栈

- **前端**：Vue 3 + Vite + Vue Router + Axios
- **后端**：Spring Boot 3.2 + JPA/Hibernate + MySQL 8.0 + JWT
- **数据库**：MySQL 8.0（utf8mb4）

## 目录结构

```
├── frontend/          # 前端代码（Vue 3）
├── backend-java/      # 后端代码（Spring Boot）
└── database/          # 数据库脚本
    └── create_database.sql
```

## 快速启动

### 1. 数据库

```bash
mysql -u root -p < database/create_database.sql
```

### 2. 后端

```bash
cd backend-java
mvn spring-boot:run
# 运行在 http://localhost:5000
```

### 3. 前端

```bash
cd frontend
npm install
npm run dev
# 运行在 http://localhost:3000
```

## 系统角色

- **管理员**：用户审核、书籍审核、分类管理、订单监控、数据统计
- **普通用户**：浏览搜索、发布书籍、下单购买、留言咨询

## 主要功能

- 用户注册/登录（JWT 认证）
- 书籍发布/编辑/上下架
- 关键词搜索 + 分类/价格筛选
- 订单交易流程（下单→确认→完成）
- 留言/回复系统（未读消息提醒）
- 管理员后台（审核、统计、管理）
