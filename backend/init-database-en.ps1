# Database initialization script
Write-Host "Initializing Todo application database..." -ForegroundColor Green

# Check if MySQL is running
try {
    $mysqlProcess = Get-Process -Name "mysqld" -ErrorAction SilentlyContinue
    if ($mysqlProcess) {
        Write-Host "MySQL service is running" -ForegroundColor Green
    } else {
        Write-Host "MySQL service is not running, please start MySQL service first" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "Cannot check MySQL service status" -ForegroundColor Yellow
}

# Create database
Write-Host "Creating database..." -ForegroundColor Yellow
try {
    mysql -u root -e "CREATE DATABASE IF NOT EXISTS todoapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    Write-Host "Database created successfully" -ForegroundColor Green
} catch {
    Write-Host "Database creation failed, please check MySQL connection" -ForegroundColor Red
    exit 1
}

# Create table
Write-Host "Creating table..." -ForegroundColor Yellow
$createTableSQL = @"
USE todoapp;

CREATE TABLE IF NOT EXISTS todos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL COMMENT 'Todo title',
    description TEXT COMMENT 'Todo description',
    completed BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Completion status',
    priority INT NOT NULL DEFAULT 0 COMMENT 'Priority: 0-Low, 1-Medium, 2-High',
    due_date DATETIME COMMENT 'Due date',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    
    INDEX idx_completed (completed),
    INDEX idx_priority (priority),
    INDEX idx_created_at (created_at),
    INDEX idx_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Todo items table';
"@

try {
    $createTableSQL | mysql -u root todoapp
    Write-Host "Table created successfully" -ForegroundColor Green
} catch {
    Write-Host "Table creation failed" -ForegroundColor Red
    exit 1
}

# Insert sample data
Write-Host "Inserting sample data..." -ForegroundColor Yellow
$insertDataSQL = @"
INSERT INTO todos (title, description, completed, priority, due_date) VALUES
('Learn Spring Boot', 'Complete Spring Boot basic tutorial', false, 2, '2024-12-31 23:59:59'),
('Complete project documentation', 'Write project technical documentation and API description', false, 1, '2024-12-25 18:00:00'),
('Code review', 'Review team code and provide optimization suggestions', true, 1, '2024-12-20 17:00:00'),
('Unit testing', 'Write unit tests for existing functionality', false, 0, '2024-12-30 20:00:00'),
('Performance optimization', 'Analyze and optimize system performance bottlenecks', false, 2, '2024-12-28 16:00:00');
"@

try {
    $insertDataSQL | mysql -u root todoapp
    Write-Host "Sample data inserted successfully" -ForegroundColor Green
} catch {
    Write-Host "Sample data insertion failed" -ForegroundColor Red
}

Write-Host "Database initialization completed!" -ForegroundColor Green
Write-Host "Now you can start the application" -ForegroundColor Cyan
Write-Host "Use command: mvn spring-boot:run" -ForegroundColor Cyan
