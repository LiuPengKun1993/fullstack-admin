# Fullstack Admin 全栈管理后台

[![CI](https://github.com/LiuPengKun1993/fullstack-admin/actions/workflows/ci.yml/badge.svg)](https://github.com/LiuPengKun1993/fullstack-admin/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

一个前后端分离的全栈管理后台：**后端 Monorepo（Spring Boot 3 + MySQL + Redis + JWT）+ 前端管理后台（Vue 3 + TypeScript + Vite + Element Plus）+ Docker Compose 部署**。

系统提供登录认证、用户管理、订单管理、订单状态机、Redis 缓存、角色权限控制和容器化部署。后端使用 Maven 多模块 Monorepo 管理两个独立业务服务与共享公共库，便于统一版本、独立构建和按服务部署。

## 技术栈

| 层次 | 技术 |
|---|---|
| 后端框架 | Java 17、Spring Boot 3.5.16、Maven 多模块 |
| 持久层 | Spring Data JPA、Hibernate、MySQL 8.4 |
| 安全 | Spring Security、JWT（jjwt 0.12.6）、BCrypt 密码哈希 |
| 缓存 | Redis 7.4（订单详情 Cache-Aside） |
| 参数校验 | Jakarta Validation |
| 测试 | JUnit 5、MockMvc、H2（测试库） |
| 前端 | Vue 3、TypeScript、Vite、Vue Router、Pinia、Axios、Element Plus |
| 部署 | Docker、Docker Compose、Nginx 反向代理 |

## 整体架构

```text
浏览器 (Vue 3 管理后台，开发端口 5173 / Nginx 8080)
        │
        ├── /api/auth、/api/users  ──────► user-service  :8082 ──► MySQL user_service
        │                                      │
        │                                      └─ 签发 JWT（共享密钥）
        │
        └── /api/orders          ──────► order-service :8081 ──► MySQL order_service
                                               │
                                               ├─ 校验 JWT（无需远程调用 user-service）
                                               └─ 缓存订单详情 ──► Redis
```

核心设计：
- **两个独立业务服务**：各自独立端口、独立启动类、独立 jar、独立数据库 schema
- **共享公共库**：`common-core` 提供统一响应 / 分页 / 错误码 / 业务异常；`common-security` 提供 JWT 与统一 401 / 403 响应
- **无状态鉴权**：用户服务登录签发 JWT，订单服务用同一个 `app.jwt.secret` 本地验签，不依赖 Session
- **前后端分离**：开发环境 Vite 代理，生产环境 Nginx 按路径转发到不同后端服务
- **性能与一致性**：订单看板用单条聚合 SQL 统计；Redis 缓存在事务提交后失效；前端 Element Plus 组件与样式按需加载

## 目录结构

```text
fullstack-admin/
├── pom.xml                              # 根 POM：模块聚合 + 统一版本
├── docker-compose.yml                   # MySQL + Redis + 两个后端 + 前端 Nginx
├── .dockerignore
├── README.md
├── build.sh                             # 打包全部后端模块
├── test.sh                              # 运行全部后端测试
├── start-user.sh                        # 本地启动用户服务（8082）
├── start-order.sh                       # 本地启动订单服务（8081）
├── java_env.sh                          # 自动定位 JDK / Maven
├── deploy/
│   ├── docker/
│   │   ├── user-service.Dockerfile
│   │   └── order-service.Dockerfile
│   └── mysql/init/01-init-databases.sql # 初始化两个数据库 + app 用户
├── libs/
│   ├── common-core/                     # 统一响应、分页、错误码、业务异常
│   └── common-security/                 # JWT 生成/解析、认证过滤器、401/403 JSON
├── services/
│   ├── user-service/                    # 用户服务：登录 + 用户管理（8082）
│   └── order-service/                   # 订单服务：订单管理 + Redis 缓存（8081）
└── web-admin/                           # Vue 3 管理后台
    ├── package.json
    ├── vite.config.ts                   # 开发代理：/api/auth、/api/users、/api/orders
    ├── nginx.conf                       # 生产 Nginx 反向代理
    ├── Dockerfile
    └── src/
        ├── api/                         # Axios 封装与接口模块
        ├── stores/auth.ts               # Pinia 登录态
        ├── router/index.ts              # 路由与登录 / 管理员守卫
        ├── layouts/AdminLayout.vue      # 后台布局
        ├── views/
        │   ├── LoginView.vue            # 登录页
        │   ├── DashboardView.vue        # 工作台统计
        │   ├── OrderListView.vue        # 订单管理
        │   └── UserListView.vue         # 用户管理（仅管理员）
        ├── utils/format.ts              # 状态映射、金额/时间格式化
        └── types/index.ts               # 前端类型定义
```

## 功能清单

### 后端接口

所有接口统一返回：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

| 服务 | 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|---|
| user-service | GET | `/health` | 公开 | 健康检查 |
| user-service | POST | `/api/auth/login` | 公开 | 登录，返回 JWT + 用户信息 |
| user-service | GET | `/api/auth/me` | 登录 | 当前登录用户 |
| user-service | GET | `/api/users?keyword=&role=&page=0&size=10` | ADMIN | 用户分页搜索 |
| user-service | GET | `/api/users/{id}` | ADMIN | 用户详情 |
| user-service | POST | `/api/users` | ADMIN | 新建用户 |
| user-service | PUT | `/api/users/{id}` | ADMIN | 编辑用户（昵称/邮箱/角色/状态/可选改密） |
| user-service | DELETE | `/api/users/{id}` | ADMIN | 删除用户（不能删除自己） |
| order-service | GET | `/health` | 公开 | 健康检查 |
| order-service | GET | `/api/orders?keyword=&status=&page=0&size=10` | 登录 | 订单分页搜索 |
| order-service | GET | `/api/orders/{id}` | 登录 | 订单详情（走 Redis 缓存） |
| order-service | GET | `/api/orders/stats` | 登录 | 工作台统计 |
| order-service | POST | `/api/orders` | 登录 | 创建订单（`userId` 可选，默认当前用户） |
| order-service | PUT | `/api/orders/{id}/status` | ADMIN | 更新订单状态 |
| order-service | DELETE | `/api/orders/{id}` | ADMIN | 删除订单 |

错误码约定：

| 业务 code | HTTP 状态 | 含义 |
|---|---|---|
| `0` | 200 / 201 | 成功 |
| `40001` | 400 | 参数校验失败 / 业务规则不满足 |
| `40101` | 401 | 未登录、token 无效或过期 |
| `40301` | 403 | 已登录但权限不足 / 账号被禁用 |
| `40401` | 404 | 资源或接口不存在 |
| `40501` | 405 | 请求方法不支持 |
| `40901` | 409 | 数据冲突（如用户名已存在） |
| `50001` | 500 | 服务器内部错误 |

### 前端页面

- **登录页**：表单校验、初始账号一键填充、登录后跳转
- **工作台**：订单总数、待支付、有效订单金额、用户总数、最近订单
- **订单管理**：条件搜索、状态筛选、分页、创建订单、状态流转、删除
- **用户管理**：搜索、角色筛选、分页、新建、编辑、启用/禁用、删除
- **权限控制**：未登录跳转登录页；普通用户隐藏用户管理，订单页只读；管理员可管理用户和订单状态
- **Axios 拦截器**：自动带 `Authorization: Bearer <token>`，401 自动清理登录态并跳转登录页，统一错误提示；并发 401 只触发一次跳转
- **按需加载**：Element Plus 通过 `unplugin-vue-components` 按需引入组件和样式，Vue 页面保持路由懒加载

## 初始账号

首次启动时 `user-service` 会自动创建管理员账号和普通用户账号：

| 用户名 | 密码 | 角色 | 说明 |
|---|---|---|---|
| `admin` | `Admin@123456` | `ADMIN` | 可管理用户、订单状态、删除订单 |
| `demo` | `Demo@123456` | `USER` | 可查看和创建订单，不能进入用户管理 |

密码使用 BCrypt 加密后存储在 `users.password_hash`，数据库不保存明文。

## 快速开始

### 方式一：Docker Compose（推荐部署方式）

需要本机已安装 Docker Desktop / Docker Engine，且 8080、8081、8082、3306、6379 端口未被占用。

```bash
cd fullstack-admin
docker compose up -d --build
```

启动后访问：

- 管理后台：<http://localhost:8080>
- 用户服务健康检查：<http://localhost:8082/health>
- 订单服务健康检查：<http://localhost:8081/health>

查看容器状态和日志：

```bash
docker compose ps
docker compose logs -f user-service order-service web-admin
```

停止：

```bash
docker compose down
```

停止并清空数据库（初始数据会重新生成）：

```bash
docker compose down -v
```

> 说明：本地开发机未安装 Docker，`docker compose` 未在本机实际执行；两个后端 + MySQL + Redis + Vue 构建均已通过本地等价环境验证。

### 方式二：本地开发

#### 1. 启动 MySQL 和 Redis

本地开发需要先准备 MySQL 和 Redis，可使用 Docker 容器或本机安装的服务（例如 Homebrew）。首次使用先初始化数据库与 `app` 账号：

```bash
mysql -uroot -p < deploy/mysql/init/01-init-databases.sql
```

已安装 Homebrew 时可以直接启动本机服务：

```bash
brew services start mysql
brew services start redis
```

本地后端默认连接：

```text
MySQL: localhost:3306，数据库 user_service / order_service，用户名 app，密码 app
Redis: localhost:6379
```

如果本地数据库账号不同，使用环境变量覆盖：

```bash
export MYSQL_USER=你的用户名
export MYSQL_PASSWORD=你的密码
```

JWT 签名密钥默认取自两个服务配置里的同一个默认值（`app.jwt.secret`），生产环境必须用环境变量覆盖并保证两个服务取值一致：

```bash
export APP_JWT_SECRET=至少32字节的随机字符串
```

#### 2. 启动后端两个服务

分别开两个终端：

```bash
# 终端 1：用户服务 http://127.0.0.1:8082
cd fullstack-admin
./start-user.sh

# 终端 2：订单服务 http://127.0.0.1:8081
cd fullstack-admin
./start-order.sh
```

#### 3. 启动 Vue 前端

```bash
# 终端 3
cd fullstack-admin/web-admin
npm install
npm run dev
```

访问 <http://127.0.0.1:5173>。Vite 会把 `/api/auth`、`/api/users` 代理到 8082，把 `/api/orders` 代理到 8081，开发环境无需关心跨域。

#### 4. 前端生产构建

```bash
cd fullstack-admin/web-admin
npm run build
npm run preview
```

构建产物在 `web-admin/dist`。`npm run preview` 启动在 <http://127.0.0.1:4173>，与开发服务器共用同一套 API 代理，可直接本地预览生产构建。

## 鉴权流程

1. 前端 `POST /api/auth/login` 提交用户名和密码
2. `user-service` 查询用户，使用 BCrypt 校验密码
3. 校验通过后签发 JWT，payload 包含：
   - `sub`：用户 ID
   - `username`：用户名
   - `role`：`ADMIN` / `USER`
   - `jti`：随机 token ID
   - `iat` / `exp`：签发时间与过期时间（默认 7200 秒）
4. 前端把 token 存入 `localStorage`，之后所有请求带 `Authorization: Bearer <token>`
5. `user-service` 和 `order-service` 的 `JwtAuthenticationFilter` 使用共享密钥验签
6. Spring Security 根据 `ROLE_<role>` 做接口鉴权，方法上使用 `@PreAuthorize("hasRole('ADMIN')")`
7. 未登录或 token 失效返回统一 JSON 401；权限不足返回统一 JSON 403

为什么订单服务不调用用户服务校验 token？
- 服务端无状态、少一次远程调用、避免用户服务成为所有请求的瓶颈
- 前提是密钥安全共享；生产环境应通过密钥管理服务 / 环境变量注入，并定期轮换

## 数据库设计

两个服务使用独立数据库 schema，体现微服务数据边界：

```text
user_service.users
order_service.orders
```

主要字段：

| 表 | 字段 | 说明 |
|---|---|---|
| `users` | `id` | 主键自增 |
| | `username` | 唯一索引，登录名 |
| | `password_hash` | BCrypt 哈希 |
| | `nickname` / `email` | 昵称、邮箱 |
| | `role` | `ADMIN` / `USER` |
| | `status` | `ACTIVE` / `DISABLED` |
| | `created_at` | 创建时间 |
| `orders` | `id` | 主键自增 |
| | `order_no` | 唯一订单号，如 `ORD-000001` |
| | `user_id` | 下单用户 ID，普通索引 |
| | `product_name` | 商品名称 |
| | `amount` | `DECIMAL(12,2)` |
| | `status` | 订单状态，普通索引 |
| | `created_at` / `updated_at` | 创建 / 更新时间 |

说明：
- 当前使用 `spring.jpa.hibernate.ddl-auto=update` 自动建表，便于快速启动
- 生产项目建议使用 Flyway / Liquibase 管理数据库版本，并改为 `ddl-auto=validate`

## 订单状态机

```text
CREATED ──► PAID ──► SHIPPED ──► COMPLETED
   │           │
   └───────────┴──► CANCELLED
```

- `CREATED` → `PAID` / `CANCELLED`
- `PAID` → `SHIPPED` / `CANCELLED`
- `SHIPPED` → `COMPLETED`
- `COMPLETED`、`CANCELLED` 为终态
- 非法流转返回 400（如 `SHIPPED → CREATED`）
- 状态更新和删除仅管理员可操作

## Redis 缓存策略

`order-service` 的订单详情使用 Cache-Aside：

1. 查询 `GET /api/orders/{id}` 先读 Redis：`order:detail:{id}`
2. 命中直接返回；未命中查询 MySQL 并回填缓存，TTL 5 分钟
3. 更新订单状态或删除订单后，在事务提交后主动删除缓存，避免脏数据和回滚误删
4. 详情查询不额外开启数据库事务，缓存命中时不占用数据库连接
5. Redis 异常时记录 warn 日志并回退数据库，不阻塞主流程
6. 测试环境和本地关闭缓存可设置 `ORDER_CACHE_REDIS_ENABLED=false`

后续可扩展的缓存优化：缓存穿透（空值缓存 / 布隆过滤器）、缓存击穿（互斥重建 / 逻辑过期）、缓存雪崩（TTL 加随机值 / 多级缓存）、延迟双删。

## 构建、测试与验证

### 后端

```bash
cd fullstack-admin
./test.sh        # 运行全部测试
./build.sh       # 打包全部模块

# 也可以直接使用 Maven
mvn test
mvn clean package -DskipTests
```

当前测试覆盖：

| 模块 | 测试数 | 覆盖内容 |
|---|---|---|
| common-core | 4 | 统一响应、错误码、业务异常、分页计算 |
| common-security | 4 | JWT 生成与解析、篡改拒绝、过期拒绝、短密钥校验 |
| user-service | 8 | 登录成功/失败、未登录 401、非管理员 403、用户增删改查、重复用户名 409、参数校验、404/405 统一响应 |
| order-service | 8 | 未登录 401、创建/查询/列表/统计、参数校验、状态流转规则、普通用户 403、删除与 404、404/405 统一响应 |
| 合计 | 24 | 全部通过 |

### 前端

```bash
cd fullstack-admin/web-admin
npm run build
```

已通过 `vue-tsc --noEmit` 类型检查和 Vite 生产构建；Element Plus 按需引入后主入口 JS 约 248 KB（gzip 约 93 KB），无大 chunk 警告。

### 已实际验证的链路

已在本机使用真实 MySQL + Redis 启动两个后端，并用浏览器实际操作 Vue 页面验证：

- 管理员登录，工作台展示订单统计、最近订单和用户总数
- 订单列表条件查询、创建订单、更新状态（Redis 缓存写入并在更新后删除）
- 用户列表新建、编辑昵称、禁用用户、删除用户
- 普通用户登录：隐藏用户管理菜单、订单页只读、直接访问 `/users` 被路由守卫拦截
- 未携带 token 访问订单接口返回 401 统一 JSON

## 关键技术决策

### 整体方案

后端用 Maven 多模块 Monorepo 管理两个独立 Spring Boot 服务和一个公共库：用户服务负责登录认证和用户管理，订单服务负责订单和 Redis 缓存。两个服务各自连接独立 MySQL 数据库，通过共享密钥做 JWT 无状态鉴权。前端用 Vue 3 + TypeScript + Pinia + Element Plus，通过统一 Axios 拦截器处理 token 和 401，并在路由层做权限控制。部署层提供 Docker Compose，MySQL、Redis、两个后端和 Nginx 前端可一键启动。

### 设计说明

1. **使用 JWT 而不是 Session**
   无状态鉴权适合多实例和跨服务调用。注销和权限变更无法实时失效的问题，可通过 Redis 黑名单、短过期时间 + 刷新 token、token 版本号等方式解决。

2. **401 与 403 的职责划分**
   401 表示未认证或 token 失效，需要重新登录；403 表示已认证但权限不足，例如普通用户访问用户管理。

3. **密码存储**
   使用 BCrypt 加盐哈希，不保存明文，也不使用可逆加密；登录时通过 `matches` 比较。

4. **服务独立数据库**
   两个服务的数据边界清晰，便于独立部署和扩容。跨库场景不能依赖本地事务保证强一致，需要最终一致性、事务消息或分布式事务方案。

5. **订单状态机校验**
   在 Service 层集中校验状态流转，防止非法状态跳转，接口层只负责接收和校验参数。

6. **Redis 与数据库一致性**
   采用 Cache-Aside + 事务提交后删除缓存；进一步可结合延迟双删、binlog 订阅或消息队列实现最终一致。

7. **跨域处理**
   开发环境使用 Vite 代理，生产环境使用 Nginx 同域反向代理；后端同时配置 CORS 作为直连兜底，生产环境应限制允许来源。

8. **容器网络访问**
   Docker Compose 自定义网络内通过服务名访问，例如 `mysql:3306`、`redis:6379`、`user-service:8082`；前端 Nginx 按 `/api/auth`、`/api/users`、`/api/orders` 转发。

## 可继续扩展的方向

- Refresh Token + Redis 退出登录黑名单
- Flyway 数据库版本管理
- Springdoc OpenAPI / Swagger 接口文档
- Monorepo CI：按变更模块只构建受影响服务
- Spring Cloud Gateway 统一网关、Nacos 注册配置中心
- Micrometer + Prometheus + Grafana 监控，Zipkin/SkyWalking 链路追踪
- 订单支付、库存等跨服务场景引入消息队列与最终一致性
