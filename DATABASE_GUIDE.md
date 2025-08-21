## 数据库启动、使用与查看指南

本项目支持两种数据库：
- 生产/本地持久化：MySQL 8.4.x（默认端口 3306）
- 开发/测试：H2 内存库（通过 Spring Boot dev/test profile）

本文以 Windows PowerShell 为例，提供“启动、使用、查看、备份/还原、排错”全流程指引。

---

### 0. 前提准备
- 已安装 MySQL 8.4（默认路径 `C:\Program Files\MySQL\MySQL Server 8.4\bin`）
- Java 17、Maven 已安装
- 本项目已克隆到本机

可选：为中文控制台防乱码，先切换编码
```powershell
chcp 65001
```

---

### 1. 快速验证（推荐先执行）
```powershell
# 查看 MySQL 服务状态
Get-Service MySQL

# 端口监听
netstat -ano | findstr :3306

# 连接 MySQL 并查看版本、数据库
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "SELECT VERSION(); SHOW DATABASES;"
```
出现 `todoapp` 数据库即表示之前已创建成功。

---

### 2. 启动与初始化 MySQL

#### 2.1 启动/停止/重启服务
```powershell
# 启动
Start-Service MySQL
# 停止
Stop-Service MySQL -Force
# 重启
Restart-Service MySQL
# 查看状态
Get-Service MySQL
```

#### 2.2 首次初始化（仅首次、若服务无法启动）
```powershell
# 安装为服务（若未安装）
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --install

# 初始化空口令实例（仅首次）
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --initialize-insecure

# 启动服务
Start-Service MySQL
```
> 初始 root 账号无密码。建议后续设置密码（见下文 3.3）。

---

### 3. 创建与配置数据库（todoapp）

#### 3.1 创建数据库
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS todoapp;"
```

#### 3.2 查看数据库/表
```powershell
# 查看所有数据库
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "SHOW DATABASES;"

# 查看 todoapp 下的表
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "USE todoapp; SHOW TABLES;"
```
> 首次由应用启动后，Hibernate 会自动根据实体创建表 `todos`（配置为 `spring.jpa.hibernate.ddl-auto=update`）。

#### 3.3 可选：为 root 设置密码
```powershell
# 交互式登录后执行（示例将密码设为 123456）
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root
-- 进入 mysql 提示符后：
ALTER USER 'root'@'localhost' IDENTIFIED BY '123456';
FLUSH PRIVILEGES;
EXIT;
```
修改后需同步到 Spring 配置 `application.yml`/`application-dev.yml` 的 `spring.datasource.password`。

---

### 4. 启动应用并使用数据库

#### 4.1 开发环境（dev，使用 MySQL）
`backend/src/main/resources/application-dev.yml` 中已配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/todoapp?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: ""   # 如设置密码，请改为对应值
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```
启动：
```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="dev"
mvn spring-boot:run
```

#### 4.2 测试接口（写入数据以驱动建表）
```powershell
# 健康检查
Invoke-RestMethod -Uri "http://localhost:8000/health" -Method GET

# 新增一条 Todo（JSON 注意双引号）
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method POST -ContentType "application/json" -Body '{"title":"测试待办事项","description":"通过API创建","priority":1}'

# 查询列表
Invoke-RestMethod -Uri "http://localhost:8000/api/v1/todos" -Method GET
```
> 首次写入后，`todos` 表会被自动创建。

---

### 5. 在 MySQL 中查看数据

为避免中文乱码，建议附带字符集参数：
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root --default-character-set=utf8mb4 -e "USE todoapp; SELECT id,title,description,completed,priority,due_date,created_at,updated_at FROM todos ORDER BY id DESC;"
```
常用查看：
```powershell
# 表结构
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "USE todoapp; DESCRIBE todos;"

# 仅看未完成
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root --default-character-set=utf8mb4 -e "USE todoapp; SELECT id,title,completed FROM todos WHERE completed=0 ORDER BY id DESC;"

# 数量统计
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "USE todoapp; SELECT COUNT(*) total, SUM(completed=1) done, SUM(completed=0) pending FROM todos;"
```

---

### 6. H2 开发/测试数据库（可选）
- Profile：`dev`/`test` 可改用 H2 内存库（如需）
- 控制台：`http://localhost:8000/h2-console`
- 连接串：`jdbc:h2:mem:testdb`，用户名 `sa`，密码空
> 使用 H2 时需将 `application-*.yml` 的 `spring.datasource` 改为 H2 配置。

---

### 7. 备份与还原（MySQL）

#### 7.1 备份 todoapp
```powershell
# 导出为 SQL 文件（包含建表与数据）
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqldump.exe" -u root todoapp > .\todoapp_backup.sql
```

#### 7.2 还原 todoapp
```powershell
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "DROP DATABASE IF EXISTS todoapp; CREATE DATABASE todoapp;"
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root todoapp < .\todoapp_backup.sql
```

---

### 8. 常见问题排查
- 服务无法启动：尝试 `--initialize-insecure` 后再 `Start-Service MySQL`；查看事件日志。
- 3306 未监听：确认服务 Running；防火墙未拦截。
- 应用仍连 H2：确认已使用正确 profile，并检查 `application-*.yml` 的数据源配置。
- 中文乱码：命令行附 `--default-character-set=utf8mb4`，或在 Workbench 设为 `utf8mb4`。
- 权限问题：为 root 设置口令后，同步 Spring 配置的 `password`。

---

### 9. 附录：常用速查
```powershell
# 服务
Start-Service MySQL; Get-Service MySQL; netstat -ano | findstr :3306

# 创建库
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS todoapp;"

# 表/数据查看
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "USE todoapp; SHOW TABLES;"
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root --default-character-set=utf8mb4 -e "USE todoapp; SELECT * FROM todos ORDER BY id DESC;"

# 备份/还原
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqldump.exe" -u root todoapp > .\todoapp_backup.sql
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root todoapp < .\todoapp_backup.sql
```

> 如需图形化工具，推荐安装 MySQL Workbench，连接 `localhost:3306`，用户 `root`。
