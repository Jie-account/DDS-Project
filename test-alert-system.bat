@echo off
echo 测试警报系统功能...
echo.

echo 1. 测试创建自定义警报...
curl -X POST "http://localhost:8080/api/realtime-alerts/test?level=WARNING" -H "Content-Type: application/json"
echo.
echo.

echo 2. 测试获取警报统计...
curl -X GET "http://localhost:8080/api/realtime-alerts/statistics" -H "Content-Type: application/json"
echo.
echo.

echo 3. 测试获取未读警报...
curl -X GET "http://localhost:8080/api/alerts/unread" -H "Content-Type: application/json"
echo.
echo.

echo 4. 测试手动生成超过阈值的温度数据...
curl -X POST "http://localhost:8080/api/sensors/temperature/manual" -H "Content-Type: application/json" -d "{\"value\": 35.0}"
echo.
echo.

echo 5. 测试手动生成超过阈值的湿度数据...
curl -X POST "http://localhost:8080/api/sensors/humidity/manual" -H "Content-Type: application/json" -d "{\"value\": 85.0}"
echo.
echo.

echo 测试完成！
pause
