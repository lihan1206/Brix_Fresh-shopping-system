# 生鲜电商平台 (Fresh Produce E-commerce Platform)

这是一个基于 Spring Boot 和 Vue.js 构建的高级生鲜电商平台，支持多角色（用户、商家、管理员）管理、商品搜索、订单追踪及实时客服功能。

## 技术栈

- **后端**: Java 8, Spring Boot 2.7.x, Mybatis-Plus, MySQL 8.0, Redis, JWT
- **前端**: Vue 3 (Vite), Element Plus, Axios, Pinia
- **部署**: Docker, Docker Compose

## 快速开始

### 环境依赖

- Docker 20.10+
- Docker Compose 2.0+

### 部署步骤

1. **克隆项目**:
   ```bash
   git clone <repository_url>
   cd label-3466
   ```

2. **启动服务**:
   使用一键部署脚本：
   ```bash
   docker compose up -d
   ```
   该命令将自动构建后端与前端镜像，并启动 MySQL、Redis 及业务服务。

3. **访问系统**:
   - **前端界面**: [http://localhost:3466](http://localhost:3466)
   - **API 文档 (Swagger)**: [http://localhost:8466/doc.html](http://localhost:8466/doc.html)

### 默认账户

- **管理员**: `admin` / `admin123`
- **默认商家**: `merchant1` / `123456`
- **默认用户**: `user1` / `123456`

## 项目特性

- **极致兼容**: 通过原生 Java 重构彻底解决了 Lombok 在 Docker 环境下的编译兼容性问题。
- **现代化 UI**: 采用 Element Plus 打造的高端、动态响应式界面，支持暗黑模式。
- **全流程覆盖**: 实现从商品上架、智能推荐到订单履约、售后客服的闭环业务流程。

## 维护与开发

- **查看日志**: `docker compose logs -f backend`
- **修复更新**: 修改代码后运行 `docker compose build` 重新构建即可。
