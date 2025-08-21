# TodoApp Java (Spring Boot 3 + React + MySQL/H2)

一个包含后端 API 与前端界面的完整 Todo 应用示例。后端基于 Spring Boot 3 + Spring Data JPA，前端使用 React + Vite。支持 MySQL（生产/本地持久化）与 H2（开发/测试）两种数据库方案，内置 Swagger 文档、全局异常处理与完善的单元/集成测试。

---

## 功能特性
- Todo CRUD：创建、查询、更新、删除
- 状态切换：`PATCH /api/v1/todos/{id}/toggle`
- 批量删除：删除已完成、清空全部
- 分页/筛选：`completed`、`limit`、`offset`
- 统一响应包装：`ApiResponse{ code, message, data }`
- 全局 CORS 配置，前后端联调即用
- Swagger/OpenAPI 文档
- 单元测试（Mockito、JUnit 5）与集成测试（SpringBootTest + H2）

---

## 技术栈
- 后端：Spring Boot 3.2.0、Spring Web、Spring Data JPA、Validation、Lombok
- 数据库：MySQL 8.4.x（推荐）/ H2（测试）
- 前端：React 18、TypeScript、Vite、Axios
- 测试：JUnit 5、Mockito、Spring Boot Test、TestRestTemplate、H2
- 构建：Maven

---

## 目录结构
```
todoapp-java/
├─ backend/                         # Spring Boot 后端
│  ├─ src/main/java/com/todoapp/
│  │  ├─ controller/                # 控制器（含 /api/v1/todos, /health）
│  │  ├─ service/                   # 业务层
│  │  ├─ repository/                # JPA 仓储
│  │  ├─ dto/                       # DTO & ApiResponse
│  │  ├─ entity/                    # JPA 实体 Todo
│  │  └─ config/                    # CORS 等配置
│  ├─ src/main/resources/
│  │  ├─ application.yml            # 默认（MySQL）
│  │  ├─ application-dev.yml        # 开发（MySQL）
│  │  └─ application-prod.yml       # 生产（MySQL）
│  └─ src/test/java/com/todoapp/    # 单元/集成测试
│
├─ front/                           # React + Vite 前端
│  ├─ src/components/               # UI 组件（含描述字段、连接测试）
│  ├─ src/services/api.ts           # API 封装（baseURL: /api/v1）
│  ├─ src/types/todo.ts             # TS 类型（含 description）
│  └─ vite.config.ts                # 代理 /api/v1 → http://localhost:8000
│
├─ db/                              # SQL（可选）
│  └─ todoapp.sql
│
├─ create_database.sql              # 初始化数据库示例（可选）
├─ reset-mysql-password.ps1         # MySQL root 密码重置脚本（可选）
├─ STARTUP_AND_TEST_GUIDE.md        # 启动与测试详解
├─ DATABASE_GUIDE.md                # 数据库启动/使用/查看详解
├─ FRONTEND_BACKEND_CONNECTION.md   # 前后端联调说明
└─ README.md                        # 当前文件
```

---

## 快速开始（Windows PowerShell）

### 1) 前置依赖
- Java 17、Maven、Node.js 18+
- MySQL 8.4.x（或使用 H2 见下）

### 2) 启动数据库（MySQL）
详见《DATABASE_GUIDE.md》。最简验证：
```powershell
# 确认服务与端口
Get-Service MySQL
netstat -ano | findstr :3306

# 创建数据库（如未创建）
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS todoapp;"
```

### 3) 启动后端（默认端口 8000）
为避免 Maven 命令行属性解析问题，推荐使用环境变量方式：
```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "dev"
mvn spring-boot:run
```
或（备选）：
```powershell
mvn spring-boot:run "-Dspring.profiles.active=dev"
```
健康检查与文档：
```powershell
Invoke-RestMethod -Uri "http://localhost:8000/health" -Method GET
# Swagger 文档
# 打开浏览器访问：http://localhost:8000/swagger-ui.html
```

### 4) 启动前端（默认端口 3000）
```powershell
cd front
npm install
npm run dev
```
前端已配置代理：`/api/v1 -> http://localhost:8000`。

### 5) 验证 API（PowerShell）
```powershell
# 新增 Todo（含描述）
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method POST -ContentType "application/json" -Body '{"title":"测试待办事项","description":"通过API创建","priority":1}'

# 列表
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method GET
```

---

## 数据库使用速览
更多细节见《DATABASE_GUIDE.md》。
```powershell
# 查看 todos 表（避免中文乱码）
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root --default-character-set=utf8mb4 -e "USE todoapp; SELECT id,title,description,completed,priority,due_date,created_at,updated_at FROM todos ORDER BY id DESC;"
```

---

## API 概览
Base URL: `http://localhost:8000/api/v1`
- GET `/todos`：查询（参数：`completed`、`limit`、`offset`）
- GET `/todos/{id}`：详情
- POST `/todos`：创建（`title`、`description?`、`priority?`、`dueDate?`）
- PUT `/todos/{id}`：更新
- PATCH `/todos/{id}/toggle`：切换完成状态
- DELETE `/todos/{id}`：删除单条
- DELETE `/todos/completed`：删除已完成
- DELETE `/todos/all`：清空

统一响应：
```json
{ "code": 200, "message": "success", "data": { ... } }
```

---

## 测试
后端单元/集成测试：
```powershell
cd backend
mvn test
```
> 集成测试使用 H2 与随机端口，不依赖外部 MySQL。

---

## 前后端联调
- CORS：后端全局允许（`CorsConfig`），无需在控制器再加 `@CrossOrigin`
- 代理：前端 `vite.config.ts` 将 `/api/v1` 代理到 `http://localhost:8000`
- 连接测试组件：前端首页包含“前后端连接测试”模块，便于一键验证健康与 API

---

## 常见问题排查（FAQ）
- Maven 报错 `Unknown lifecycle phase ".profiles.active=dev"`：
  - 使用环境变量方式：`$env:SPRING_PROFILES_ACTIVE="dev"; mvn spring-boot:run`
  - 或将 `-Dspring.profiles.active=dev` 用引号包裹
- 无法连接 MySQL：
  - 确认服务 Running，`netstat -ano | findstr :3306`
  - `application-*.yml` 中 `url/username/password` 是否一致
- 中文乱码：
  - 命令增加 `--default-character-set=utf8mb4`，或 `chcp 65001`
- 端口占用：
  - 后端改 `application-*.yml` 的 `server.port`；前端改 `vite.config.ts` 的 `server.port`

---

## 参考文档
- 《STARTUP_AND_TEST_GUIDE.md》：端到端启动与测试
- 《DATABASE_GUIDE.md》：数据库启动、使用、查看、备份与排错
- 《FRONTEND_BACKEND_CONNECTION.md》：前后端代理与联调

---

## 许可
本项目示例代码可自由学习与参考，按需在你的组织内进行调整与复用。
