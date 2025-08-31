@echo off
chcp 65001 >nul
echo ========================================
echo ZRDDS异步优化测试脚本
echo ========================================
echo.

echo 1. 检查ZRDDS状态...
curl -X GET "http://localhost:8080/api/zrdds/status" -H "Content-Type: application/json"
echo.
echo.

echo 2. 测试异步用户登录（新版本）...
echo 开始时间: %time%
curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"password\":\"123456\"}"
echo.
echo 结束时间: %time%
echo.

echo 3. 测试异步用户注册（新版本）...
echo 开始时间: %time%
curl -X POST "http://localhost:8080/api/user/signUp" -H "Content-Type: application/json" -d "{\"username\":\"newuser\",\"password\":\"123456\",\"confirmPassword\":\"123456\"}"
echo.
echo 结束时间: %time%
echo.

echo 4. 测试异步开始运动（新版本）...
echo 开始时间: %time%
curl -X POST "http://localhost:8080/api/exercise-records/start" -H "Content-Type: application/json" -d "{\"userId\":1,\"exerciseId\":1}"
echo.
echo 结束时间: %time%
echo.

echo 5. 测试异步结束运动（新版本）...
echo 开始时间: %time%
curl -X POST "http://localhost:8080/api/exercise-records/1/end?avgHeartRate=130&maxHeartRate=150&avgSpeed=8.5&maxSpeed=12.0" -H "Content-Type: application/json"
echo.
echo 结束时间: %time%
echo.

echo 6. 测试异步创建评论（新版本）...
echo 开始时间: %time%
curl -X POST "http://localhost:8080/api/post-comments" -H "Content-Type: application/json" -d "{\"userId\":1,\"postId\":1,\"content\":\"这是一条测试评论\"}"
echo.
echo 结束时间: %time%
echo.

echo 7. 并发测试（同时发送多个请求）...
echo 开始时间: %time%
echo 发送5个并发登录请求...
start /B curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"user1\",\"password\":\"123456\"}"
start /B curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"user2\",\"password\":\"123456\"}"
start /B curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"user3\",\"password\":\"123456\"}"
start /B curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"user4\",\"password\":\"123456\"}"
start /B curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"user5\",\"password\":\"123456\"}"
echo.
echo 等待3秒让并发请求完成...
timeout /t 3 /nobreak >nul
echo 结束时间: %time%
echo.

echo 8. 检查回调注册服务状态...
curl -X GET "http://localhost:8080/api/zrdds/callback-status" -H "Content-Type: application/json"
echo.
echo.

echo ========================================
echo 异步优化测试完成
echo ========================================
echo.
echo 测试说明：
echo 1. 新版本使用CompletableFuture实现真正的异步处理
echo 2. Controller线程不再阻塞等待ZRDDS处理结果
echo 3. 通过回调机制实现异步结果通知
echo 4. 支持并发请求处理，提高系统吞吐量
echo.
echo 性能对比：
echo - 旧版本：Controller线程阻塞5秒等待结果
echo - 新版本：Controller线程立即释放，异步处理
echo - 并发能力：从串行处理提升到并行处理
echo.
echo 预期结果：
echo - 请求响应时间显著减少
echo - 系统并发处理能力提升
echo - 线程资源利用率提高
echo - 用户体验改善
echo.
pause
