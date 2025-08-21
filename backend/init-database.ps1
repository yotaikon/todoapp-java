# 数据库初始化脚本
Write-Host "正在初始化Todo应用数据库..." -ForegroundColor Green

# 检查MySQL是否运行
try {
    $mysqlProcess = Get-Process -Name "mysqld" -ErrorAction SilentlyContinue
    if ($mysqlProcess) {
        Write-Host "MySQL服务正在运行" -ForegroundColor Green
    } else {
        Write-Host "MySQL服务未运行，请先启动MySQL服务" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "无法检查MySQL服务状态" -ForegroundColor Yellow
}

# 创建数据库
Write-Host "正在创建数据库..." -ForegroundColor Yellow
try {
    mysql -u root -e "CREATE DATABASE IF NOT EXISTS todoapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    Write-Host "数据库创建成功" -ForegroundColor Green
} catch {
    Write-Host "数据库创建失败，请检查MySQL连接" -ForegroundColor Red
    exit 1
}

# 创建表
Write-Host "正在创建表..." -ForegroundColor Yellow
$createTableSQL = @"
USE todoapp;

CREATE TABLE IF NOT EXISTS todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL COMMENT '待办事项标题',
    description TEXT COMMENT '待办事项描述',
    completed BOOLEAN NOT NULL DEFAULT FALSE COMMENT '完成状态',
    priority INT NOT NULL DEFAULT 0 COMMENT '优先级：0-低，1-中，2-高',
    due_date DATETIME COMMENT '截止日期',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_completed (completed),
    INDEX idx_priority (priority),
    INDEX idx_created_at (created_at),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='待办事项表';
"@

try {
    $createTableSQL | mysql -u root todoapp
    Write-Host "表创建成功" -ForegroundColor Green
} catch {
    Write-Host "表创建失败" -ForegroundColor Red
    exit 1
}

# 插入示例数据
Write-Host "正在插入示例数据..." -ForegroundColor Yellow
$insertDataSQL = @"
INSERT INTO todos (title, description, completed, priority, due_date) VALUES
('学习Spring Boot', '完成Spring Boot基础教程学习', false, 2, '2024-12-31 23:59:59'),
('完成项目文档', '编写项目技术文档和API说明', false, 1, '2024-12-25 18:00:00'),
('代码审查', '对团队代码进行审查和优化建议', true, 1, '2024-12-20 17:00:00'),
('单元测试', '为现有功能编写单元测试', false, 0, '2024-12-30 20:00:00'),
('性能优化', '分析并优化系统性能瓶颈', false, 2, '2024-12-28 16:00:00');
"@

try {
    $insertDataSQL | mysql -u root todoapp
    Write-Host "示例数据插入成功" -ForegroundColor Green
} catch {
    Write-Host "示例数据插入失败" -ForegroundColor Red
}

Write-Host "数据库初始化完成！" -ForegroundColor Green
Write-Host "现在可以启动应用程序了" -ForegroundColor Cyan
Write-Host "使用命令: mvn spring-boot:run" -ForegroundColor Cyan
