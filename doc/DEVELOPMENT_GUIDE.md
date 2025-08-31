# Fitness Keep 健身社区 - 开发文档

## 1. 需求分析

### 1.1 项目概述
Fitness Keep 是一个综合性的健身社区应用，旨在为用户提供运动记录、饮食分析、社区分享和个人信息管理等功能。项目采用前后端分离架构，后端基于Spring Boot框架开发，前端采用HTML5+CSS3+JavaScript技术栈。

### 1.2 核心需求
- **用户管理**：用户注册、登录、个人信息管理
- **运动记录**：运动开始/结束、实时数据记录、运动历史查询
- **饮食分析**：食物信息管理、饮食记录、营养分析
- **社区功能**：动态发布、评论互动、社区浏览
- **数据持久化**：所有用户数据的安全存储和管理

### 1.3 技术需求
- **ZRDDS中间件集成**：实现四种主题的数据交换（用户行为、运动数据、饮食记录、社区活动）
- **自发自用模式**：通过ZRDDS实现数据的发布和订阅，确保业务逻辑的一致性
- **响应式设计**：支持多设备访问，提供良好的用户体验

## 2. 功能模块划分

### 2.1 用户管理模块
- **功能描述**：用户注册、登录、个人信息管理
- **核心组件**：
  - UserController：用户登录注册接口
  - UserProfileController：个人信息管理接口
  - User/UserProfile实体类
  - UserMapper/UserProfileMapper数据访问层

### 2.2 运动记录模块
- **功能描述**：运动开始/结束、实时数据记录、运动历史管理
- **核心组件**：
  - ExerciseRecordController：运动记录管理接口
  - ExerciseInfoController：运动信息管理接口
  - ExerciseRecord/ExerciseInfo实体类
  - ExerciseRecordMapper/ExerciseInfoMapper数据访问层

### 2.3 饮食分析模块
- **功能描述**：食物信息管理、饮食记录、营养分析
- **核心组件**：
  - DietRecordController：饮食记录管理接口
  - FoodInfoController：食物信息管理接口
  - DietRecord/FoodInfo实体类
  - DietRecordMapper/FoodInfoMapper数据访问层

### 2.4 社区功能模块
- **功能描述**：动态发布、评论互动、社区浏览
- **核心组件**：
  - CommunityPostController：社区帖子管理接口
  - PostCommentController：评论管理接口
  - CommunityPost/PostComment实体类
  - CommunityPostMapper/PostCommentMapper数据访问层

### 2.5 ZRDDS中间件模块
- **功能描述**：数据交换、消息发布订阅、业务逻辑处理
- **核心组件**：
  - ZRDDSController：ZRDDS状态管理接口
  - ZRDDSManagerService：ZRDDS管理器服务
  - ZRDDSDataExchangeService：数据交换服务
  - ZRDDSDataListener：数据监听器服务

## 3. 技术栈

### 3.1 后端技术栈
- **框架**：Spring Boot 3.x
- **ORM框架**：MyBatis 3.x
- **数据库**：MySQL 8.0
- **中间件**：ZRDDS 2.4.4
- **构建工具**：Maven
- **开发语言**：Java 17
- **工具库**：Lombok、Jackson

### 3.2 前端技术栈
- **基础技术**：HTML5、CSS3、JavaScript (ES6+)
- **样式框架**：自定义CSS框架
- **数据交互**：Fetch API
- **本地存储**：localStorage
- **响应式设计**：CSS Grid、Flexbox

### 3.3 数据库设计
- **用户表**：user、user_profile
- **运动表**：exercise_info、exercise_record
- **饮食表**：food_info、diet_record
- **社区表**：community_post、post_comment

## 4. 功能实现方式

### 4.1 ZRDDS自发自用模式实现

#### 4.1.1 架构设计
项目采用ZRDDS自发自用模式，确保业务逻辑的一致性和数据的可靠性：

```
Controller → ZRDDSDataExchangeService → ZRDDSManagerService → ZRDDSDataListener → Mapper → Database
```

#### 4.1.2 四种主题数据交换
1. **User/Action**：用户行为数据（登录、注册、个人信息更新）
2. **Exercise/Data**：运动数据（开始运动、结束运动、实时数据）
3. **Diet/Record**：饮食记录数据（添加食物、营养分析）
4. **Community/Activity**：社区活动数据（发布帖子、评论）

#### 4.1.3 实现机制
- **数据发布**：Controller调用ZRDDSDataExchangeService发布数据
- **数据接收**：ZRDDSDataListener接收并处理数据
- **结果返回**：通过processingResults机制返回处理结果
- **异步等待**：Controller等待ZRDDS处理完成并返回结果

### 4.2 用户认证与授权

#### 4.2.1 登录流程
1. 前端发送用户名密码到后端
2. 后端通过ZRDDS发布登录数据
3. ZRDDSDataListener验证用户信息
4. 返回登录结果给前端
5. 前端保存用户信息到localStorage

#### 4.2.2 状态管理
- 使用localStorage持久化用户登录状态
- 页面刷新时自动恢复用户状态
- 登出时清除本地存储的用户信息

### 4.3 运动记录功能

#### 4.3.1 运动开始流程
1. 用户选择运动类型
2. 前端发送开始运动请求
3. 后端通过ZRDDS发布开始运动数据
4. ZRDDSDataListener创建运动记录
5. 返回运动记录信息给前端

#### 4.3.2 运动结束流程
1. 用户点击结束运动
2. 前端发送结束运动请求（包含运动数据）
3. 后端通过ZRDDS发布结束运动数据
4. ZRDDSDataListener更新运动记录
5. 返回更新后的运动记录

#### 4.3.3 实时数据模拟
- 前端模拟心率、速度等实时数据
- 定时更新运动时长显示
- 健康状态实时评估

### 4.4 饮食分析功能

#### 4.4.1 食物信息管理
- 预置常见食物信息
- 支持食物搜索和分类
- 包含营养成分数据

#### 4.4.2 饮食记录流程
1. 用户选择食物和数量
2. 前端发送饮食记录请求
3. 后端通过ZRDDS发布饮食数据
4. ZRDDSDataListener创建饮食记录
5. 自动计算营养成分

#### 4.4.3 营养分析
- 按日期统计营养摄入
- 计算总热量、蛋白质、碳水化合物、脂肪
- 提供营养摄入建议

### 4.5 社区功能

#### 4.5.1 动态发布
1. 用户填写动态内容
2. 前端发送发布请求
3. 后端通过ZRDDS发布社区数据
4. ZRDDSDataListener创建帖子记录
5. 返回发布结果

#### 4.5.2 评论功能
1. 用户输入评论内容
2. 前端发送评论请求
3. 后端通过ZRDDS发布评论数据
4. ZRDDSDataListener创建评论记录
5. 返回评论结果

#### 4.5.3 社区浏览
- 分页显示社区动态
- 支持动态详情查看
- 评论列表展示

### 4.6 数据持久化

#### 4.6.1 数据库设计原则
- 使用InnoDB存储引擎
- 设置合适的字符集（utf8mb4）
- 建立必要的索引
- 使用外键约束保证数据完整性

#### 4.6.2 数据访问层
- 使用MyBatis注解方式
- 实现CRUD操作
- 支持复杂查询
- 事务管理

### 4.7 前端交互设计

#### 4.7.1 页面结构
- 响应式布局设计
- 模块化页面组织
- 统一的UI风格

#### 4.7.2 交互体验
- 异步数据加载
- 实时状态更新
- 错误处理和提示
- 加载状态指示

#### 4.7.3 数据管理
- 本地状态管理
- 数据缓存策略
- 离线数据处理

## 5. 部署与运维

### 5.1 环境要求
- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 5.2 配置管理
- 数据库连接配置
- ZRDDS中间件配置
- 日志配置
- 跨域配置

### 5.3 性能优化
- 数据库查询优化
- 缓存策略
- 连接池配置
- 静态资源优化

## 6. 测试策略

### 6.1 单元测试
- Controller层测试
- Service层测试
- Mapper层测试

### 6.2 集成测试
- API接口测试
- 数据库集成测试
- ZRDDS集成测试

### 6.3 端到端测试
- 用户流程测试
- 跨浏览器测试
- 性能测试

## 7. 安全考虑

### 7.1 数据安全
- 密码加密存储
- SQL注入防护
- XSS攻击防护

### 7.2 访问控制
- 用户身份验证
- 权限管理
- 会话管理

### 7.3 数据备份
- 定期数据备份
- 灾难恢复计划
- 数据完整性检查
