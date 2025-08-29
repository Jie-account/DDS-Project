# 实时警报系统使用指南

## 📋 系统概述

实时警报系统是一个智能的传感器监控警报解决方案，提供多级别警报、频率控制、升级机制和实时推送功能。

## 🚀 核心功能

### 1. 智能警报检测
- **多级别警报**: INFO、WARNING、ERROR、CRITICAL
- **阈值检测**: 基于传感器数值与阈值的比较
- **连续警报升级**: 连续超过阈值时自动升级警报级别
- **频率控制**: 防止警报泛滥，可配置警报间隔

### 2. 实时数据推送
- **WebSocket实时推送**: 警报立即推送到前端
- **多主题订阅**: 支持传感器数据、警报、系统状态等主题
- **连接状态监控**: 实时显示WebSocket连接状态

### 3. 警报管理
- **警报持久化**: 所有警报保存到MySQL数据库
- **状态管理**: 支持已读/未读状态
- **历史查询**: 支持时间范围、级别等条件查询
- **自动清理**: 定期清理过期警报

### 4. 系统健康监控
- **定期健康检查**: 自动检查系统状态
- **未处理警报提醒**: 检测长时间未处理的严重警报
- **统计信息**: 实时统计警报数量和分布

## 🛠️ 技术架构

### 后端组件
```
RealTimeAlertService     # 核心警报服务
├── 智能警报检测
├── 频率控制
├── 升级机制
└── 统计管理

DataListenerService      # 数据监听服务
├── ZRDDS数据接收
├── 传感器数据处理
└── 警报触发

WebSocketService         # 实时推送服务
├── 警报推送
├── 传感器数据推送
└── 系统状态推送

AlertMessageService      # 警报管理服务
├── 数据库操作
├── 查询功能
└── 状态管理
```

### 前端组件
```
alert-dashboard.html     # 实时警报仪表板
├── 实时警报显示
├── 统计信息面板
├── 控制面板
└── 过滤器功能

index.html              # 主监控面板
├── 传感器数据显示
├── 警报预览
└── 导航链接
```

## 📊 警报级别说明

| 级别     | 描述 | 触发条件                   | 颜色   |
| -------- | ---- | -------------------------- | ------ |
| INFO     | 信息 | 数值超过阈值               | 蓝色   |
| WARNING  | 警告 | 数值超过阈值1.1倍或连续3次 | 黄色   |
| ERROR    | 错误 | 数值超过阈值1.3倍或连续5次 | 红色   |
| CRITICAL | 严重 | 数值超过阈值1.5倍          | 深红色 |

## ⚙️ 配置说明

### 应用配置 (application.yaml)
```yaml
# 实时警报配置
alert:
  frequency:
    limit-minutes: 5  # 警报频率限制（分钟）
  upgrade:
    threshold-count: 3  # 警报升级阈值（连续次数）
  cleanup:
    retention-days: 30  # 警报保留天数
  health-check:
    interval-minutes: 5  # 系统健康检查间隔（分钟）

# 传感器配置
sensor:
  temperature:
    threshold: 30.0  # 温度阈值
  humidity:
    threshold: 80.0  # 湿度阈值
```

## 🔌 API接口

### 实时警报API

#### 1. 创建自定义警报
```http
POST /api/realtime-alerts/custom
参数:
- title: 警报标题
- content: 警报内容
- level: 警报级别 (INFO/WARNING/ERROR/CRITICAL)
```

#### 2. 获取警报统计
```http
GET /api/realtime-alerts/statistics
返回: 各传感器类型的警报统计
```

#### 3. 重置警报统计
```http
POST /api/realtime-alerts/statistics/reset
```

#### 4. 获取警报状态
```http
GET /api/realtime-alerts/status
返回: 总警报数、状态等
```

#### 5. 测试警报功能
```http
POST /api/realtime-alerts/test?level=WARNING
```

#### 6. 触发健康检查
```http
POST /api/realtime-alerts/health-check
```

### 警报管理API

#### 1. 获取未读警报
```http
GET /api/alerts/unread
```

#### 2. 标记警报已读
```http
PUT /api/alerts/{alertId}/read
```

#### 3. 标记所有警报已读
```http
PUT /api/alerts/read-all
```

#### 4. 获取未读警报数量
```http
GET /api/alerts/unread-count
```

#### 5. 按级别获取警报
```http
GET /api/alerts/level/{level}
```

#### 6. 按时间范围获取警报
```http
GET /api/alerts/range?startTime=2024-01-01T00:00:00&endTime=2024-01-31T23:59:59
```

## 🎯 使用场景

### 1. 传感器监控
- 实时监控温度和湿度传感器数据
- 当数值超过阈值时自动创建警报
- 支持连续警报升级机制

### 2. 系统监控
- 定期健康检查
- 检测未处理的严重警报
- 系统状态实时推送

### 3. 用户通知
- 实时警报推送到前端
- 支持多级别警报显示
- 提供警报过滤和管理功能

## 🚀 快速开始

### 1. 启动系统
```bash
# 编译项目
mvn clean compile

# 启动应用
mvn spring-boot:run
```

### 2. 访问界面
- 主监控面板: http://localhost:8080
- 实时警报仪表板: http://localhost:8080/alert-dashboard.html

### 3. 测试功能
```bash
# 运行测试脚本
test-alert-system.bat
```

### 4. 生成测试数据
- 点击"生成温度数据"按钮
- 点击"生成湿度数据"按钮
- 点击"测试警报"按钮

## 📈 监控指标

### 实时统计
- 总警报数
- 未读警报数
- 严重警报数
- 今日警报数

### 系统状态
- WebSocket连接状态
- 数据库连接状态
- 服务运行状态

## 🔧 故障排除

### 常见问题

#### 1. WebSocket连接失败
- 检查应用是否正常启动
- 确认端口8080未被占用
- 查看浏览器控制台错误信息

#### 2. 警报不显示
- 检查数据库连接
- 确认传感器数据正常生成
- 查看应用日志

#### 3. 实时推送延迟
- 检查网络连接
- 确认WebSocket连接状态
- 查看服务器负载

### 日志查看
```bash
# 查看应用日志
tail -f logs/application.log

# 查看错误日志
grep ERROR logs/application.log
```

## 🔄 扩展功能

### 1. 添加新传感器
1. 在`SensorData.SensorType`中添加新类型
2. 在`RealTimeAlertService`中添加阈值配置
3. 在`DataListenerService`中添加数据处理逻辑

### 2. 自定义警报规则
1. 修改`determineAlertLevel`方法
2. 调整阈值和升级条件
3. 更新配置参数

### 3. 集成外部通知
1. 实现邮件通知服务
2. 集成短信通知
3. 添加钉钉/企业微信通知

## 📝 更新日志

### v1.0.0 (2024-01-XX)
- ✅ 实现基础实时警报功能
- ✅ 支持多级别警报
- ✅ 实现频率控制和升级机制
- ✅ 添加WebSocket实时推送
- ✅ 创建警报仪表板界面
- ✅ 实现系统健康检查
- ✅ 添加警报统计功能

## 🤝 贡献指南

1. Fork项目
2. 创建功能分支
3. 提交更改
4. 创建Pull Request

## 📄 许可证

本项目采用MIT许可证，详见LICENSE文件。
