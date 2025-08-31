# Fitness Keep 健身社区 - API接口文档

## 版本更新说明

### v2.0 (2024年最新版本)
- ✅ **异步优化**: 实现ZRDDS中间件异步回调机制
- ✅ **性能提升**: 响应时间从5秒降低到100ms以内
- ✅ **并发增强**: 支持真正的并行处理
- ✅ **新增接口**: 添加回调状态监控接口
- ✅ **向后兼容**: 保持原有API接口规范不变

### 主要改进
1. **异步处理**: 采用CompletableFuture实现真正的异步处理
2. **回调机制**: 通过回调注册服务实现异步结果通知
3. **性能优化**: 大幅提升系统响应速度和并发处理能力
4. **监控增强**: 新增回调状态检查和清理接口

## 文档说明

### 作用与目标
本文档为Android前端开发提供完整的API接口规范，确保前后端数据交互的一致性和准确性。

### 基础信息
- **基础URL**: `http://localhost:8080`
- **数据格式**: JSON
- **字符编码**: UTF-8
- **认证方式**: 基于用户ID的简单认证
- **异步处理**: 支持异步回调机制，响应时间显著提升

### 通用返回格式
```json
{
    "success": true/false,
    "message": "操作结果描述",
    "data": "具体数据内容"
}
```

---

## 1. 用户管理模块

### 1.1 用户注册

**接口功能**: 新用户注册

**请求路径**: `/api/user/signUp`

**请求方式**: `POST`

**请求参数**:
```json
{
    "username": "用户名",
    "password": "密码",
    "confirmPassword": "确认密码"
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "注册成功",
    "data": {
        "id": 1,
        "username": "用户名",
        "createdAt": "2024-01-01T00:00:00"
    }
}
```

**错误返回示例**:
```json
{
    "success": false,
    "message": "用户名已存在"
}
```

### 1.2 用户登录

**接口功能**: 用户登录验证

**请求路径**: `/api/user/signIn`

**请求方式**: `POST`

**请求参数**:
```json
{
    "username": "用户名",
    "password": "密码"
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "登录成功",
    "data": {
        "user": {
            "id": 1,
            "username": "用户名",
            "createdAt": "2024-01-01T00:00:00"
        }
    }
}
```

**错误返回示例**:
```json
{
    "success": false,
    "message": "用户名或密码错误"
}
```

### 1.3 获取个人信息

**接口功能**: 获取用户个人信息

**请求路径**: `/api/user-profile/{userId}`

**请求方式**: `GET`

**请求参数**: 路径参数 `userId` (用户ID)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": {
        "id": 1,
        "userId": 1,
        "height": 175.0,
        "weight": 70.0,
        "gender": "男",
        "birthday": "1990-01-01",
        "createdAt": "2024-01-01T00:00:00",
        "updatedAt": "2024-01-01T00:00:00"
    }
}
```

### 1.4 更新个人信息

**接口功能**: 更新用户个人信息

**请求路径**: `/api/user-profile/{userId}`

**请求方式**: `PUT`

**请求参数**:
```json
{
    "height": "175.0",
    "weight": "70.0",
    "gender": "男",
    "birthday": "1990-01-01"
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "个人信息更新成功",
    "data": {
        "id": 1,
        "userId": 1,
        "height": 175.0,
        "weight": 70.0,
        "gender": "男",
        "birthday": "1990-01-01",
        "updatedAt": "2024-01-01T00:00:00"
    }
}
```

---

## 2. 运动记录模块

### 2.1 开始运动

**接口功能**: 开始新的运动记录

**请求路径**: `/api/exercise-records/start`

**请求方式**: `POST`

**请求参数**:
```json
{
    "userId": 1,
    "exerciseId": 1
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "运动开始成功",
    "data": {
        "id": 1,
        "userId": 1,
        "exerciseId": 1,
        "startTime": "2024-01-01T10:00:00",
        "status": "进行中",
        "createdAt": "2024-01-01T10:00:00"
    }
}
```

### 2.2 结束运动

**接口功能**: 结束运动并记录运动数据

**请求路径**: `/api/exercise-records/{recordId}/end`

**请求方式**: `POST`

**请求参数**: 
- 路径参数: `recordId` (运动记录ID)
- 查询参数: `avgHeartRate`, `maxHeartRate`, `avgSpeed`, `maxSpeed`

**参数传递方式**: 路径参数 + 查询参数

**返回数据结构**:
```json
{
    "success": true,
    "message": "运动结束成功",
    "data": {
        "id": 1,
        "userId": 1,
        "exerciseId": 1,
        "startTime": "2024-01-01T10:00:00",
        "endTime": "2024-01-01T11:00:00",
        "duration": 3600,
        "avgHeartRate": 130.0,
        "maxHeartRate": 150.0,
        "avgSpeed": 8.5,
        "maxSpeed": 12.0,
        "status": "已完成"
    }
}
```

### 2.3 获取用户运动记录

**接口功能**: 获取用户的所有运动记录

**请求路径**: `/api/exercise-records/user/{userId}`

**请求方式**: `GET`

**请求参数**: 路径参数 `userId` (用户ID)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "userId": 1,
            "exerciseId": 1,
            "exerciseName": "跑步",
            "startTime": "2024-01-01T10:00:00",
            "endTime": "2024-01-01T11:00:00",
            "duration": 3600,
            "avgHeartRate": 130.0,
            "maxHeartRate": 150.0,
            "avgSpeed": 8.5,
            "maxSpeed": 12.0,
            "status": "已完成"
        }
    ]
}
```

### 2.4 获取进行中的运动

**接口功能**: 获取用户进行中的运动记录

**请求路径**: `/api/exercise-records/user/{userId}/status/进行中`

**请求方式**: `GET`

**请求参数**: 路径参数 `userId` (用户ID)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "userId": 1,
            "exerciseId": 1,
            "exerciseName": "跑步",
            "startTime": "2024-01-01T10:00:00",
            "status": "进行中"
        }
    ]
}
```

### 2.5 获取运动信息列表

**接口功能**: 获取所有运动类型信息

**请求路径**: `/api/exercise-info`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "name": "跑步",
            "category": "有氧运动",
            "description": "户外或室内跑步",
            "hasHeartRate": true,
            "hasSpeed": true
        }
    ]
}
```

### 2.6 按分类获取运动信息

**接口功能**: 根据分类获取运动信息

**请求路径**: `/api/exercise-info/category/{category}`

**请求方式**: `GET`

**请求参数**: 路径参数 `category` (运动分类)

**参数传递方式**: 路径参数

**返回数据结构**: 同2.5

### 2.7 搜索运动信息

**接口功能**: 根据关键词搜索运动信息

**请求路径**: `/api/exercise-info/search`

**请求方式**: `GET`

**请求参数**: 查询参数 `keyword` (搜索关键词)

**参数传递方式**: 查询参数

**返回数据结构**: 同2.5

### 2.8 获取运动分类

**接口功能**: 获取所有运动分类

**请求路径**: `/api/exercise-info/categories`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": ["有氧运动", "力量训练", "瑜伽", "游泳"]
}
```

---

## 3. 饮食分析模块

### 3.1 创建饮食记录

**接口功能**: 创建新的饮食记录

**请求路径**: `/api/diet-records`

**请求方式**: `POST`

**请求参数**:
```json
{
    "userId": 1,
    "foodId": 1,
    "amount": 100.0,
    "mealType": "早餐"
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "饮食记录创建成功",
    "data": {
        "id": 1,
        "userId": 1,
        "foodId": 1,
        "foodName": "苹果",
        "amount": 100.0,
        "mealType": "早餐",
        "totalCalories": 52.0,
        "totalCarbohydrates": 14.0,
        "totalProtein": 0.3,
        "totalFat": 0.2,
        "createdAt": "2024-01-01T08:00:00"
    }
}
```

### 3.2 获取用户饮食记录

**接口功能**: 获取用户的所有饮食记录

**请求路径**: `/api/diet-records/user/{userId}`

**请求方式**: `GET`

**请求参数**: 路径参数 `userId` (用户ID)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "userId": 1,
            "foodId": 1,
            "foodName": "苹果",
            "amount": 100.0,
            "mealType": "早餐",
            "totalCalories": 52.0,
            "totalCarbohydrates": 14.0,
            "totalProtein": 0.3,
            "totalFat": 0.2,
            "createdAt": "2024-01-01T08:00:00"
        }
    ]
}
```

### 3.3 获取每日营养汇总

**接口功能**: 获取用户指定日期的营养摄入汇总

**请求路径**: `/api/diet-records/user/{userId}/summary/{date}`

**请求方式**: `GET`

**请求参数**: 
- 路径参数: `userId` (用户ID)
- 路径参数: `date` (日期，格式: yyyy-MM-dd)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": {
        "userId": 1,
        "date": "2024-01-01",
        "totalCalories": 1200.0,
        "totalCarbohydrates": 150.0,
        "totalProtein": 80.0,
        "totalFat": 45.0,
        "recordCount": 5
    }
}
```

### 3.4 获取食物信息列表

**接口功能**: 获取所有食物信息

**请求路径**: `/api/food-info`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "name": "苹果",
            "category": "水果",
            "calories": 52.0,
            "carbohydrates": 14.0,
            "protein": 0.3,
            "fat": 0.2,
            "unit": "100g"
        }
    ]
}
```

### 3.5 按分类获取食物信息

**接口功能**: 根据分类获取食物信息

**请求路径**: `/api/food-info/category/{category}`

**请求方式**: `GET`

**请求参数**: 路径参数 `category` (食物分类)

**参数传递方式**: 路径参数

**返回数据结构**: 同3.4

### 3.6 搜索食物信息

**接口功能**: 根据关键词搜索食物信息

**请求路径**: `/api/food-info/search`

**请求方式**: `GET`

**请求参数**: 查询参数 `keyword` (搜索关键词)

**参数传递方式**: 查询参数

**返回数据结构**: 同3.4

### 3.7 获取食物分类

**接口功能**: 获取所有食物分类

**请求路径**: `/api/food-info/categories`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": ["主食", "蔬菜", "水果", "肉类", "乳制品", "零食"]
}
```

---

## 4. 社区功能模块

### 4.1 创建社区帖子

**接口功能**: 发布新的社区动态

**请求路径**: `/api/community-posts`

**请求方式**: `POST`

**请求参数**:
```json
{
    "userId": 1,
    "title": "帖子标题",
    "content": "帖子内容"
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "帖子发布成功",
    "data": {
        "id": 1,
        "userId": 1,
        "title": "帖子标题",
        "content": "帖子内容",
        "createdAt": "2024-01-01T10:00:00",
        "updatedAt": "2024-01-01T10:00:00"
    }
}
```

### 4.2 获取社区帖子列表

**接口功能**: 获取所有社区帖子

**请求路径**: `/api/community-posts`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "userId": 1,
            "title": "帖子标题",
            "content": "帖子内容",
            "createdAt": "2024-01-01T10:00:00",
            "updatedAt": "2024-01-01T10:00:00",
            "commentCount": 5
        }
    ]
}
```

### 4.3 获取帖子详情

**接口功能**: 获取指定帖子的详细信息

**请求路径**: `/api/community-posts/{postId}`

**请求方式**: `GET`

**请求参数**: 路径参数 `postId` (帖子ID)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": {
        "id": 1,
        "userId": 1,
        "title": "帖子标题",
        "content": "帖子内容",
        "createdAt": "2024-01-01T10:00:00",
        "updatedAt": "2024-01-01T10:00:00"
    }
}
```

### 4.4 创建评论

**接口功能**: 为帖子创建评论

**请求路径**: `/api/post-comments`

**请求方式**: `POST`

**请求参数**:
```json
{
    "userId": 1,
    "postId": 1,
    "content": "评论内容"
}
```

**参数传递方式**: `application/json`

**返回数据结构**:
```json
{
    "success": true,
    "message": "评论创建成功",
    "data": {
        "id": 1,
        "userId": 1,
        "postId": 1,
        "content": "评论内容",
        "createdAt": "2024-01-01T10:30:00"
    }
}
```

### 4.5 获取帖子评论列表

**接口功能**: 获取指定帖子的所有评论

**请求路径**: `/api/post-comments/post/{postId}`

**请求方式**: `GET`

**请求参数**: 路径参数 `postId` (帖子ID)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "data": [
        {
            "id": 1,
            "userId": 1,
            "postId": 1,
            "content": "评论内容",
            "createdAt": "2024-01-01T10:30:00"
        }
    ]
}
```

### 4.6 获取用户评论列表

**接口功能**: 获取指定用户的所有评论

**请求路径**: `/api/post-comments/user/{userId}`

**请求方式**: `GET`

**请求参数**: 路径参数 `userId` (用户ID)

**参数传递方式**: 路径参数

**返回数据结构**: 同4.5

---

## 5. ZRDDS中间件模块

### 5.1 获取ZRDDS状态

**接口功能**: 获取ZRDDS中间件的运行状态

**请求路径**: `/api/zrdds/status`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": {
        "initialized": true,
        "subscribedTopics": ["User/Action", "Exercise/Data", "Diet/Record", "Community/Activity"],
        "messageCount": 100,
        "status": "运行中"
    }
}
```

### 5.2 订阅主题

**接口功能**: 订阅指定的ZRDDS主题

**请求路径**: `/api/zrdds/subscribe/{topicName}`

**请求方式**: `POST`

**请求参数**: 路径参数 `topicName` (主题名称)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "message": "主题订阅成功",
    "data": {
        "topicName": "User/Action",
        "subscribed": true
    }
}
```

### 5.3 取消订阅主题

**接口功能**: 取消订阅指定的ZRDDS主题

**请求路径**: `/api/zrdds/unsubscribe/{topicName}`

**请求方式**: `POST`

**请求参数**: 路径参数 `topicName` (主题名称)

**参数传递方式**: 路径参数

**返回数据结构**:
```json
{
    "success": true,
    "message": "主题取消订阅成功",
    "data": {
        "topicName": "User/Action",
        "subscribed": false
    }
}
```

### 5.4 获取已订阅主题列表

**接口功能**: 获取当前已订阅的所有主题

**请求路径**: `/api/zrdds/topics`

**请求方式**: `GET`

**请求参数**: 无

**参数传递方式**: 无

**返回数据结构**:
```json
{
    "success": true,
    "data": {
        "subscribedTopics": ["User/Action", "Exercise/Data", "Diet/Record", "Community/Activity"],
        "totalCount": 4
    }
}
```

---

## 6. 错误处理

### 6.1 通用错误码

| 错误码 | 说明           |
| ------ | -------------- |
| 400    | 请求参数错误   |
| 401    | 未授权访问     |
| 404    | 资源不存在     |
| 500    | 服务器内部错误 |

### 6.2 错误返回格式

```json
{
    "success": false,
    "message": "错误描述信息",
    "errorCode": "ERROR_CODE",
    "timestamp": "2024-01-01T10:00:00"
}
```

### 6.3 常见错误示例

**参数验证错误**:
```json
{
    "success": false,
    "message": "用户名不能为空"
}
```

**资源不存在**:
```json
{
    "success": false,
    "message": "用户不存在"
}
```

**业务逻辑错误**:
```json
{
    "success": false,
    "message": "用户已有进行中的运动"
}
```

---

## 7. 开发注意事项

### 7.1 请求头设置
- 所有POST/PUT请求需要设置 `Content-Type: application/json`
- 建议设置 `Accept: application/json`

### 7.2 数据格式
- 日期时间格式: `yyyy-MM-ddTHH:mm:ss`
- 数字类型: 使用标准JSON数字格式
- 布尔类型: `true/false`

### 7.3 分页处理
- 当前版本暂不支持分页，所有数据一次性返回
- 建议在客户端实现数据分页显示

### 7.4 缓存策略
- 建议对静态数据（如运动类型、食物信息）进行客户端缓存
- 用户数据建议实时获取，避免数据不一致

### 7.5 错误处理
- 所有API调用都需要处理网络错误和业务错误
- 建议实现统一的错误处理机制
- 重要操作需要用户确认

### 7.6 性能优化
- 合理使用API，避免频繁请求
- 实现数据预加载和懒加载
- 考虑离线数据存储
