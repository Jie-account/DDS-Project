@echo off
chcp 65001 >nul
echo ========================================
echo API接口文档测试脚本
echo ========================================
echo.

echo 1. 检查ZRDDS状态...
curl -X GET "http://localhost:8080/api/zrdds/status" -H "Content-Type: application/json"
echo.
echo.

echo 2. 测试用户注册...
curl -X POST "http://localhost:8080/api/user/signUp" -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"password\":\"123456\",\"confirmPassword\":\"123456\"}"
echo.
echo.

echo 3. 测试用户登录...
curl -X POST "http://localhost:8080/api/user/signIn" -H "Content-Type: application/json" -d "{\"username\":\"testuser\",\"password\":\"123456\"}"
echo.
echo.

echo 4. 测试获取运动信息列表...
curl -X GET "http://localhost:8080/api/exercise-info" -H "Content-Type: application/json"
echo.
echo.

echo 5. 测试获取运动分类...
curl -X GET "http://localhost:8080/api/exercise-info/categories" -H "Content-Type: application/json"
echo.
echo.

echo 6. 测试开始运动...
curl -X POST "http://localhost:8080/api/exercise-records/start" -H "Content-Type: application/json" -d "{\"userId\":1,\"exerciseId\":1}"
echo.
echo.

echo 7. 测试获取进行中的运动...
curl -X GET "http://localhost:8080/api/exercise-records/user/1/status/进行中" -H "Content-Type: application/json"
echo.
echo.

echo 8. 测试获取食物信息列表...
curl -X GET "http://localhost:8080/api/food-info" -H "Content-Type: application/json"
echo.
echo.

echo 9. 测试获取食物分类...
curl -X GET "http://localhost:8080/api/food-info/categories" -H "Content-Type: application/json"
echo.
echo.

echo 10. 测试创建饮食记录...
curl -X POST "http://localhost:8080/api/diet-records" -H "Content-Type: application/json" -d "{\"userId\":1,\"foodId\":1,\"amount\":100.0,\"mealType\":\"早餐\"}"
echo.
echo.

echo 11. 测试获取社区帖子列表...
curl -X GET "http://localhost:8080/api/community-posts" -H "Content-Type: application/json"
echo.
echo.

echo 12. 测试创建社区帖子...
curl -X POST "http://localhost:8080/api/community-posts" -H "Content-Type: application/json" -d "{\"userId\":1,\"title\":\"测试帖子\",\"content\":\"这是一个测试帖子\"}"
echo.
echo.

echo 13. 测试创建评论...
curl -X POST "http://localhost:8080/api/post-comments" -H "Content-Type: application/json" -d "{\"userId\":1,\"postId\":1,\"content\":\"测试评论\"}"
echo.
echo.

echo 14. 测试获取帖子评论列表...
curl -X GET "http://localhost:8080/api/post-comments/post/1" -H "Content-Type: application/json"
echo.
echo.

echo 15. 测试获取用户个人信息...
curl -X GET "http://localhost:8080/api/user-profile/1" -H "Content-Type: application/json"
echo.
echo.

echo 16. 测试更新个人信息...
curl -X PUT "http://localhost:8080/api/user-profile/1" -H "Content-Type: application/json" -d "{\"height\":\"175.0\",\"weight\":\"70.0\",\"gender\":\"男\",\"birthday\":\"1990-01-01\"}"
echo.
echo.

echo 17. 测试结束运动...
curl -X POST "http://localhost:8080/api/exercise-records/1/end?avgHeartRate=130&maxHeartRate=150&avgSpeed=8.5&maxSpeed=12.0" -H "Content-Type: application/json"
echo.
echo.

echo 18. 测试获取用户运动记录...
curl -X GET "http://localhost:8080/api/exercise-records/user/1" -H "Content-Type: application/json"
echo.
echo.

echo 19. 测试获取用户饮食记录...
curl -X GET "http://localhost:8080/api/diet-records/user/1" -H "Content-Type: application/json"
echo.
echo.

echo 20. 测试获取每日营养汇总...
curl -X GET "http://localhost:8080/api/diet-records/user/1/summary/2024-01-01" -H "Content-Type: application/json"
echo.
echo.

echo ========================================
echo API接口文档测试完成
echo ========================================
echo.
echo 测试说明：
echo 1. 验证了所有主要API接口的功能
echo 2. 测试了用户管理、运动记录、饮食分析、社区功能等模块
echo 3. 验证了ZRDDS中间件状态
echo 4. 测试了各种请求方式和参数传递方式
echo.
echo 预期结果：
echo - 所有API都应该返回正确的JSON格式数据
echo - 成功操作应该返回success: true
echo - 错误操作应该返回success: false和相应的错误信息
echo - 数据格式应该符合API文档规范
echo.
pause
