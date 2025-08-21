@echo off
echo 测试Todo应用API...
echo.

echo 1. 测试健康检查...
curl -X GET http://localhost:8000/health
echo.
echo.

echo 2. 测试获取所有待办事项...
curl -X GET http://localhost:8000/api/v1/todos
echo.
echo.

echo 3. 测试创建待办事项...
curl -X POST http://localhost:8000/api/v1/todos ^
  -H "Content-Type: application/json" ^
  -d "{\"title\":\"测试待办事项\",\"description\":\"这是一个测试\",\"priority\":1}"
echo.
echo.

echo 4. 测试获取Swagger文档...
curl -X GET http://localhost:8000/swagger-ui.html
echo.
echo.

echo API测试完成！
pause
