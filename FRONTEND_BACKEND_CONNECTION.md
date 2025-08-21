# 前后端连接指南

## 当前状态

✅ **后端已启动**: 运行在 `http://localhost:8000`
✅ **前端已启动**: 运行在 `http://localhost:3000`
✅ **API代理已配置**: 前端 `/api/v1` 请求会转发到后端
✅ **数据库连接正常**: 使用H2内存数据库（开发环境）

## 前后端关联配置

### 1. 后端API配置
- **基础路径**: `/api/v1/todos`
- **端口**: 8000
- **数据库**: H2内存数据库（开发环境）

### 2. 前端配置
- **开发服务器端口**: 3000
- **API代理**: `/api/v1` → `http://localhost:8000`
- **类型定义**: 已更新为与后端实体匹配

### 3. 关键配置文件

#### 后端配置
- `backend/src/main/resources/application-dev.yml` - 开发环境配置
- `backend/src/main/java/com/todoapp/controller/TodoController.java` - API控制器

#### 前端配置
- `front/vite.config.ts` - Vite配置和代理设置
- `front/src/services/api.ts` - API服务层
- `front/src/types/todo.ts` - 类型定义

## 测试前后端连接

### 1. 直接测试后端API
```powershell
# 获取所有待办事项
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method GET

# 创建新待办事项
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method POST -ContentType "application/json" -Body '{"title": "测试任务", "description": "测试描述", "priority": 1}'
```

### 2. 通过前端代理测试
```powershell
# 通过前端代理访问后端API
Invoke-RestMethod -Uri "http://localhost:3000/api/v1/todos" -Method GET
```

### 3. 浏览器测试
- 前端应用: `http://localhost:3000`
- 后端API文档: `http://localhost:8000/swagger-ui.html`
- 健康检查: `http://localhost:8000/health`

## 启动命令

### 启动后端（开发环境）
```powershell
cd backend
mvn spring-boot:run -Dspring.profiles.active=dev
```

### 启动前端
```powershell
cd front
npm run dev
```

## 常见问题解决

### 1. 端口冲突
- 后端端口8000被占用: 修改 `application-dev.yml` 中的 `server.port`
- 前端端口3000被占用: 修改 `vite.config.ts` 中的 `server.port`

### 2. 代理不工作
- 检查 `vite.config.ts` 中的代理配置
- 确保后端在8000端口运行
- 检查防火墙设置

### 3. 类型不匹配
- 更新 `front/src/types/todo.ts` 中的类型定义
- 确保与后端实体结构一致

### 4. API路径不匹配
- 后端API路径: `/api/v1/todos`
- 前端baseURL: `/api/v1`
- 确保路径一致

## 下一步

1. **测试前端界面**: 在浏览器中访问 `http://localhost:3000`
2. **创建待办事项**: 使用前端界面创建、编辑、删除待办事项
3. **验证数据持久化**: 检查数据是否正确保存和加载
4. **测试所有功能**: 完成状态切换、批量删除等操作

## 技术栈

- **后端**: Spring Boot 3.2.0 + Spring Data JPA + H2/MySQL
- **前端**: React 18 + TypeScript + Vite + Axios
- **数据库**: H2（开发环境）、MySQL（生产环境）
- **API文档**: Swagger/OpenAPI 3
