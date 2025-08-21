# Todo应用后端

基于Spring Boot 3.0的RESTful待办事项管理API后端服务。

## 技术栈

- Java 17+
- Spring Boot 3.0
- Spring Data JPA
- MySQL 5.7+
- Lombok
- Swagger (springdoc-openapi)

## 功能特性

- 完整的CRUD操作
- 状态切换（完成/未完成）
- 批量删除已完成项目
- 分页查询和过滤
- 优先级管理
- 截止日期设置
- 健康检查
- Swagger API文档
- 跨域支持
- 统一异常处理

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 5.7+

### 数据库配置

1. 确保MySQL服务正在运行
2. 创建数据库：
   ```sql
   CREATE DATABASE todoapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
3. 执行建表SQL：
   ```bash
   mysql -u root -p todoapp < db/todoapp.sql
   ```

### 运行应用

1. 克隆项目
2. 进入backend目录
3. 运行应用：
   ```bash
   mvn spring-boot:run
   ```

应用将在 `http://localhost:8000` 启动

### API文档

- Swagger UI: `http://localhost:8000/swagger-ui.html`
- API文档: `http://localhost:8000/api-docs`

## API接口

### 基础信息
- 基础URL: `http://localhost:8000`
- API前缀: `/api/v1`
- 数据格式: JSON

### 主要接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/v1/todos` | 获取所有待办事项（支持分页和过滤） |
| GET | `/api/v1/todos/{id}` | 根据ID获取待办事项 |
| POST | `/api/v1/todos` | 创建新的待办事项 |
| PUT | `/api/v1/todos/{id}` | 更新待办事项 |
| DELETE | `/api/v1/todos/{id}` | 删除待办事项 |
| PATCH | `/api/v1/todos/{id}/toggle` | 切换完成状态 |
| DELETE | `/api/v1/todos/completed` | 批量删除已完成项目 |
| DELETE | `/api/v1/todos/all` | 清空所有待办事项 |
| GET | `/health` | 健康检查 |

## 测试

### 运行单元测试
```bash
mvn test
```

### 运行集成测试
```bash
mvn test -Dtest=*IntegrationTest
```

### 运行所有测试
```bash
mvn verify
```

## 项目结构

```
src/
├── main/
│   ├── java/com/todoapp/
│   │   ├── config/          # 配置类
│   │   ├── controller/      # 控制器
│   │   ├── dto/            # 数据传输对象
│   │   ├── entity/         # 实体类
│   │   ├── exception/      # 异常处理
│   │   ├── repository/     # 数据访问层
│   │   ├── service/        # 业务逻辑层
│   │   └── TodoApplication.java
│   └── resources/
│       └── application.yml
├── test/
│   ├── java/com/todoapp/
│   │   ├── controller/     # 控制器测试
│   │   ├── integration/    # 集成测试
│   │   └── service/        # 服务层测试
│   └── resources/
│       └── application-test.yml
└── db/
    └── todoapp.sql         # 数据库建表脚本
```

## 配置说明

### 数据库配置
- 地址: localhost:3306
- 用户名: root
- 密码: 空
- 数据库名: todoapp

### 跨域配置
- 允许所有来源
- 支持所有HTTP方法
- 允许所有请求头
- 支持凭证

## 部署

### 打包
```bash
mvn clean package
```

### 运行JAR文件
```bash
java -jar target/todoapp-backend-1.0.0.jar
```

## 开发说明

### 代码规范
- 使用Lombok减少样板代码
- 遵循Spring Boot最佳实践
- 统一的API响应格式
- 完善的异常处理机制

### 扩展功能
- 可以添加用户认证和授权
- 支持待办事项分类和标签
- 添加提醒和通知功能
- 支持文件附件

## 许可证

MIT License
