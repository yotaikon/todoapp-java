# 🚀 Todo 应用启动和测试指南

## 📋 目录
- [环境要求](#环境要求)
- [启动步骤](#启动步骤)
- [测试步骤](#测试步骤)
- [故障排除](#故障排除)
- [测试数据示例](#测试数据示例)

## 🔧 环境要求

### 必需软件
- **Java 17+**
- **Maven 3.6+**
- **PowerShell** (Windows)

### 验证环境
```powershell
# 检查 Java 版本（需要 Java 17+）
java -version

# 检查 Maven 版本
mvn -version
```

## 🚀 启动步骤

### 步骤1：进入项目目录
```powershell
cd "C:\Users\yang\Desktop\todoapp-java\backend"
```

### 步骤2：清理并编译项目
```powershell
mvn clean package -DskipTests
```

### 步骤3：启动应用程序（使用 H2 数据库）
```powershell
$env:SPRING_PROFILES_ACTIVE="dev"
mvn spring-boot:run
```

### 步骤4：验证应用程序启动
```powershell
# 等待 10-15 秒后测试健康检查
curl http://localhost:8000/health
```

## 🧪 测试步骤

### 1. 健康检查测试
```powershell
# 测试应用程序是否正常运行
Invoke-RestMethod -Uri "http://localhost:8000/health" -Method GET
```

**预期响应：**
```json
{
  "status": "UP",
  "timestamp": "2025-08-17T08:30:00.000Z"
}
```

### 2. Swagger API 文档访问
在浏览器中打开：`http://localhost:8000/swagger-ui/index.html`

### 3. API 接口测试

#### 3.1 创建待办事项
```powershell
# 方法1：使用 Invoke-RestMethod（推荐）
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method POST -ContentType "application/json" -Body '{
  "title": "学习 Spring Boot",
  "description": "完成 Todo 应用开发",
  "priority": 1,
  "dueDate": "2025-08-20"
}'

# 方法2：使用 Invoke-WebRequest
Invoke-WebRequest -Uri "http://localhost:8000/api/v1/todos" -Method POST -Headers @{"Content-Type"="application/json"} -Body '{"title": "学习 Spring Boot", "description": "完成 Todo 应用开发", "priority": 1, "dueDate": "2025-08-20"}'
```

#### 3.2 获取所有待办事项
```powershell
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method GET
```

#### 3.3 获取分页数据
```powershell
curl "http://localhost:8000/api/v1/todos?page=0&size=10"
```

#### 3.4 获取单个待办事项
```powershell
# 替换 {id} 为实际的待办事项 ID
curl http://localhost:8000/api/v1/todos/1
```

#### 3.5 更新待办事项
```powershell
curl -X PUT http://localhost:8000/api/v1/todos/1 `
  -H "Content-Type: application/json" `
  -d '{
    "title": "学习 Spring Boot - 已更新",
    "description": "完成 Todo 应用开发 - 更新描述",
    "priority": 2,
    "dueDate": "2025-08-25"
  }'
```

#### 3.6 切换完成状态
```powershell
curl -X PATCH http://localhost:8000/api/v1/todos/1/toggle
```

#### 3.7 删除待办事项
```powershell
curl -X DELETE http://localhost:8000/api/v1/todos/1
```

#### 3.8 批量删除
```powershell
curl -X DELETE http://localhost:8000/api/v1/todos/batch `
  -H "Content-Type: application/json" `
  -d '[1, 2, 3]'
```

### 4. 过滤和搜索测试

#### 4.1 按状态过滤
```powershell
curl "http://localhost:8080/api/todos?completed=true"
```

#### 4.2 按优先级过滤
```powershell
curl "http://localhost:8080/api/todos?priority=1"
```

#### 4.3 按标题搜索
```powershell
curl "http://localhost:8080/api/todos?title=学习"
```

#### 4.4 组合过滤
```powershell
curl "http://localhost:8080/api/todos?completed=false&priority=1&title=学习"
```

## 🧪 单元测试和集成测试

### 运行所有测试
```powershell
mvn test
```

### 运行特定测试类
```powershell
# 运行服务层测试
mvn test -Dtest=TodoServiceTest

# 运行控制器测试
mvn test -Dtest=TodoControllerTest

# 运行集成测试
mvn test -Dtest=TodoIntegrationTest
```

## 📊 H2 数据库控制台

### 访问 H2 控制台
在浏览器中打开：`http://localhost:8080/h2-console`

**连接信息：**
- JDBC URL: `jdbc:h2:mem:devdb`
- 用户名: `sa`
- 密码: （留空）

## 🔍 日志查看

### 查看应用程序日志
应用程序启动后，可以在控制台看到详细的日志信息，包括：
- 数据库连接信息
- API 请求日志
- SQL 查询日志
- 错误信息

## ⚠️ 故障排除

### 1. 端口被占用
```powershell
# 检查端口占用
netstat -ano | findstr :8080

# 如果端口被占用，可以修改配置文件中的端口
# 编辑 application-dev.yml，添加：
# server:
#   port: 8081
```

### 2. 应用程序启动失败
```powershell
# 查看详细错误信息
mvn spring-boot:run "-Dspring.profiles.active=dev" -X
```

### 3. 数据库连接问题
- 确保使用 `dev` profile 启动（使用 H2 数据库）
- 检查 `application-dev.yml` 配置

### 4. 常见错误及解决方案

#### 错误：`Communications link failure`
**原因：** 尝试连接不存在的 MySQL 数据库
**解决：** 确保使用 `-Dspring.profiles.active=dev` 参数启动

#### 错误：`Port already in use`
**原因：** 8080 端口被其他应用占用
**解决：** 修改 `application-dev.yml` 中的端口配置

#### 错误：`Java version not supported`
**原因：** Java 版本过低
**解决：** 升级到 Java 17 或更高版本

## 📝 测试数据示例

### 创建测试数据脚本
```powershell
# 创建多个测试待办事项
curl -X POST http://localhost:8080/api/todos -H "Content-Type: application/json" -d '{"title": "完成项目文档", "description": "编写项目 README", "priority": 1, "dueDate": "2025-08-18"}'

curl -X POST http://localhost:8080/api/todos -H "Content-Type: application/json" -d '{"title": "学习 React", "description": "学习前端框架", "priority": 2, "dueDate": "2025-08-22"}'

curl -X POST http://localhost:8080/api/todos -H "Content-Type: application/json" -d '{"title": "部署应用", "description": "部署到生产环境", "priority": 3, "dueDate": "2025-08-25"}'
```

### 批量测试脚本
```powershell
# 创建测试脚本文件 test-api.ps1
@"
# 健康检查
Write-Host "Testing health check..." -ForegroundColor Green
curl http://localhost:8080/health

# 创建待办事项
Write-Host "Creating todo items..." -ForegroundColor Green
curl -X POST http://localhost:8080/api/todos -H "Content-Type: application/json" -d '{"title": "测试任务1", "description": "这是一个测试任务", "priority": 1, "dueDate": "2025-08-20"}'
curl -X POST http://localhost:8080/api/todos -H "Content-Type: application/json" -d '{"title": "测试任务2", "description": "这是另一个测试任务", "priority": 2, "dueDate": "2025-08-25"}'

# 获取所有待办事项
Write-Host "Getting all todos..." -ForegroundColor Green
curl http://localhost:8080/api/todos

# 测试过滤
Write-Host "Testing filters..." -ForegroundColor Green
curl "http://localhost:8080/api/todos?priority=1"
"@ | Out-File -FilePath "test-api.ps1" -Encoding UTF8

# 运行测试脚本
.\test-api.ps1
```

## ✅ 成功标志

### 应用程序成功启动的标志：
1. ✅ 控制台显示 "Started TodoApplication"
2. ✅ 健康检查返回 `{"status": "UP"}`
3. ✅ Swagger UI 可以正常访问
4. ✅ H2 控制台可以正常连接

### API 测试成功的标志：
1. ✅ 创建待办事项返回 201 状态码
2. ✅ 获取待办事项返回 200 状态码和正确数据
3. ✅ 更新待办事项返回 200 状态码
4. ✅ 删除待办事项返回 204 状态码

## 📚 相关文档

- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [Spring Data JPA 文档](https://spring.io/projects/spring-data-jpa)
- [H2 数据库文档](http://www.h2database.com/html/main.html)
- [Swagger UI 文档](https://swagger.io/tools/swagger-ui/)

---

**🎉 现在您可以开始测试 Todo 应用的所有功能了！**
