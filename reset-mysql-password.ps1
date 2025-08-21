# MySQL 密码重置脚本
Write-Host "开始重置 MySQL root 密码..." -ForegroundColor Green

# 设置 MySQL 路径
$mysqlPath = "D:\Program Files\mysql-5.7.44-winx64\bin"

# 停止所有 MySQL 进程
Write-Host "停止 MySQL 进程..." -ForegroundColor Yellow
taskkill /f /im mysqld.exe 2>$null

# 切换到 MySQL 目录
Set-Location $mysqlPath

# 以跳过权限验证模式启动 MySQL
Write-Host "以跳过权限验证模式启动 MySQL..." -ForegroundColor Yellow
Start-Process -FilePath ".\mysqld.exe" -ArgumentList "--skip-grant-tables", "--user=mysql" -WindowStyle Hidden

# 等待 MySQL 启动
Start-Sleep -Seconds 5

# 重置密码
Write-Host "重置 root 密码..." -ForegroundColor Yellow
$resetCommands = @"
FLUSH PRIVILEGES;
UPDATE mysql.user SET authentication_string='' WHERE user='root' AND host='localhost';
FLUSH PRIVILEGES;
EXIT;
"@

$resetCommands | .\mysql.exe -u root

# 停止跳过权限验证的 MySQL
Write-Host "停止 MySQL..." -ForegroundColor Yellow
taskkill /f /im mysqld.exe 2>$null

# 正常启动 MySQL
Write-Host "正常启动 MySQL..." -ForegroundColor Yellow
Start-Process -FilePath ".\mysqld.exe" -ArgumentList "--console" -WindowStyle Hidden

# 等待启动
Start-Sleep -Seconds 3

# 测试连接
Write-Host "测试无密码连接..." -ForegroundColor Yellow
$testResult = echo "SELECT 1;" | .\mysql.exe -u root 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ MySQL root 密码重置成功！现在可以无密码连接。" -ForegroundColor Green
} else {
    Write-Host "❌ 密码重置失败，请检查错误信息。" -ForegroundColor Red
    Write-Host $testResult -ForegroundColor Red
}

Write-Host "脚本执行完成。" -ForegroundColor Green
