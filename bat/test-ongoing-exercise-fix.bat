@echo off
chcp 65001 >nul
echo ========================================
echo 进行中运动显示修复测试脚本
echo ========================================
echo.

echo 1. 检查ZRDDS状态...
curl -X GET "http://localhost:8080/api/zrdds/status" -H "Content-Type: application/json"
echo.
echo.

echo 2. 测试开始运动（通过ZRDDS自发自用模式）...
curl -X POST "http://localhost:8080/api/exercise-records/start" -H "Content-Type: application/json" -d "{\"userId\":1,\"exerciseId\":1}"
echo.
echo.

echo 3. 检查进行中的运动...
curl -X GET "http://localhost:8080/api/exercise-records/user/1/status/进行中" -H "Content-Type: application/json"
echo.
echo.

echo 4. 等待3秒...
timeout /t 3 /nobreak >nul

echo 5. 再次检查进行中的运动（模拟页面重新加载）...
curl -X GET "http://localhost:8080/api/exercise-records/user/1/status/进行中" -H "Content-Type: application/json"
echo.
echo.

echo 6. 获取所有运动记录...
curl -X GET "http://localhost:8080/api/exercise-records/user/1" -H "Content-Type: application/json"
echo.
echo.

echo 7. 测试结束运动...
curl -X POST "http://localhost:8080/api/exercise-records/1/end?avgHeartRate=130&maxHeartRate=150&avgSpeed=8.5&maxSpeed=12.0" -H "Content-Type: application/json"
echo.
echo.

echo 8. 再次检查进行中的运动（应该为空）...
curl -X GET "http://localhost:8080/api/exercise-records/user/1/status/进行中" -H "Content-Type: application/json"
echo.
echo.

echo ========================================
echo 进行中运动显示修复测试完成
echo ========================================
echo.
echo 测试说明：
echo 1. 修复了页面重新加载后无法显示进行中运动的问题
echo 2. 页面加载时会自动检查进行中的运动
echo 3. 如果不在运动页面，会显示通知提示用户
echo 4. 切换到运动页面时会重新加载运动数据
echo.
echo 预期结果：
echo - 开始运动后，进行中的运动应该能正确显示
echo - 页面重新加载后，进行中的运动应该仍然显示
echo - 如果不在运动页面，应该显示通知
echo - 结束运动后，进行中的运动应该消失
echo.
pause
