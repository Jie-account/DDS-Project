package com.team9.fitness.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.HashMap;

/**
 * ZRDDS监听器主类
 * 用于演示真正的分布式数据交换
 * 
 * 功能：
 * 1. 作为独立进程运行
 * 2. 订阅ZRDDS主题
 * 3. 接收和处理运动数据
 * 4. 执行业务逻辑并返回结果
 */
@Configuration
@ComponentScan(basePackages = "com.team9.fitness.service")
public class ZRDDSListenerMain {

    private static final Logger log = LoggerFactory.getLogger(ZRDDSListenerMain.class);

    public static void main(String[] args) {
        try {
            log.info("========================================");
            log.info("ZRDDS监听器启动 - 数据消费者");
            log.info("========================================");
            log.info("本进程将作为独立的数据消费者运行");
            log.info("负责接收和处理来自Fitness应用的ZRDDS数据");
            log.info("");

            // 创建Spring应用上下文
            ApplicationContext context = new AnnotationConfigApplicationContext(ZRDDSListenerMain.class);

            log.info("Spring应用上下文已创建");
            log.info("正在初始化ZRDDS监听器...");

            // 获取ZRDDS管理器服务
            ZRDDSManagerService zrddsManagerService = context.getBean(ZRDDSManagerService.class);

            // 获取回调注册服务
            CallbackRegistryService callbackRegistryService = context.getBean(CallbackRegistryService.class);

            // 获取业务服务
            ExerciseRecordService exerciseRecordService = context.getBean(ExerciseRecordService.class);
            UserService userService = context.getBean(UserService.class);

            log.info("ZRDDS监听器初始化完成");
            log.info("");

            // 等待ZRDDS管理器初始化
            log.info("等待ZRDDS管理器初始化...");
            while (!zrddsManagerService.isInitialized()) {
                Thread.sleep(1000);
                log.info("等待ZRDDS初始化...");
            }
            log.info("ZRDDS管理器已初始化");

            // 创建数据监听器并设置回调
            ZRDDSDataListener dataListener = new ZRDDSDataListener();
            dataListener.setCallbackRegistryService(callbackRegistryService);
            dataListener.setExerciseRecordService(exerciseRecordService);
            dataListener.setUserService(userService);

            // 设置ZRDDS管理器的数据接收回调
            zrddsManagerService.setDataReceivedCallback(dataListener);

            // 订阅所有主题
            log.info("开始订阅ZRDDS主题...");
            zrddsManagerService.subscribeTopic("User/Action");
            zrddsManagerService.subscribeTopic("Exercise/Data");
            zrddsManagerService.subscribeTopic("Diet/Record");
            zrddsManagerService.subscribeTopic("Community/Activity");
            log.info("所有主题订阅完成");

            log.info("");
            log.info("========================================");
            log.info("ZRDDS监听器已启动并正在运行");
            log.info("========================================");
            log.info("监听的主题:");
            log.info("- User/Action: 用户行为数据");
            log.info("- Exercise/Data: 运动数据");
            log.info("- Diet/Record: 饮食记录数据");
            log.info("- Community/Activity: 社区活动数据");
            log.info("");
            log.info("现在可以在另一个进程中启动Fitness应用");
            log.info("监听器将自动接收和处理发布的数据");
            log.info("");

            // 显示当前回调数量
            log.info("当前注册的回调数量: {}", callbackRegistryService.getCallbackCount());

            // 保持进程运行
            log.info("按Ctrl+C停止监听器");
            while (true) {
                Thread.sleep(5000);
                int callbackCount = callbackRegistryService.getCallbackCount();
                if (callbackCount > 0) {
                    log.info("当前活跃回调数量: {}", callbackCount);
                }
            }

        } catch (Exception e) {
            log.error("ZRDDS监听器启动失败", e);
            System.exit(1);
        }
    }

    /**
     * 自定义ZRDDS数据监听器
     * 直接在监听器中执行业务逻辑
     */
    public static class ZRDDSDataListener implements DataReceivedCallback {

        private CallbackRegistryService callbackRegistryService;
        private ExerciseRecordService exerciseRecordService;
        private UserService userService;
        private final ObjectMapper objectMapper = new ObjectMapper();

        public void setCallbackRegistryService(CallbackRegistryService callbackRegistryService) {
            this.callbackRegistryService = callbackRegistryService;
        }

        public void setExerciseRecordService(ExerciseRecordService exerciseRecordService) {
            this.exerciseRecordService = exerciseRecordService;
        }

        public void setUserService(UserService userService) {
            this.userService = userService;
        }

        @Override
        public void onDataReceived(String topicName, String data) {
            try {
                log.info("收到ZRDDS数据: topic={}, data={}", topicName, data);

                // 解析接收到的数据
                Map<String, Object> receivedData = objectMapper.readValue(data, Map.class);
                String actionType = (String) receivedData.get("actionType");
                String messageId = (String) receivedData.get("messageId");

                if (messageId != null) {
                    // 根据主题类型处理数据
                    Map<String, Object> result = processDataByTopic(topicName, actionType, receivedData);

                    // 通过异步回调返回结果
                    if (callbackRegistryService.hasCallback(messageId)) {
                        callbackRegistryService.executeCallback(messageId, result);
                        log.info("异步回调已执行: messageId={}, result={}", messageId, result);
                    } else {
                        log.warn("回调不存在: messageId={}", messageId);
                    }
                } else {
                    log.warn("接收到的数据缺少messageId: {}", data);
                }

            } catch (Exception e) {
                log.error("处理接收到的数据失败: topic={}, data={}", topicName, data, e);
            }
        }

        /**
         * 根据主题类型处理数据
         */
        private Map<String, Object> processDataByTopic(String topicName, String actionType, Map<String, Object> data) {
            try {
                switch (topicName) {
                    case "User/Action":
                        return processUserAction(actionType, data);
                    case "Exercise/Data":
                        return processExerciseData(actionType, data);
                    case "Diet/Record":
                        return processDietRecord(actionType, data);
                    case "Community/Activity":
                        return processCommunityActivity(actionType, data);
                    default:
                        log.warn("未知主题: {}", topicName);
                        Map<String, Object> errorResult = new HashMap<>();
                        errorResult.put("success", false);
                        errorResult.put("message", "未知主题: " + topicName);
                        return errorResult;
                }
            } catch (Exception e) {
                log.error("处理主题数据失败: topic={}, actionType={}", topicName, actionType, e);
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "处理数据失败: " + e.getMessage());
                return errorResult;
            }
        }

        /**
         * 处理用户行为数据
         */
        private Map<String, Object> processUserAction(String actionType, Map<String, Object> data) {
            Map<String, Object> result = new HashMap<>();

            try {
                log.info("ZRDDSListenerMain处理用户行为: actionType={}", actionType);

                switch (actionType) {
                    case "LOGIN":
                        result.put("success", true);
                        result.put("message", "用户登录处理成功");
                        result.put("actionType", actionType);
                        result.put("processedBy", "ZRDDSListenerMain");
                        break;
                    case "REGISTER":
                        result.put("success", true);
                        result.put("message", "用户注册处理成功");
                        result.put("actionType", actionType);
                        result.put("processedBy", "ZRDDSListenerMain");
                        break;
                    default:
                        result.put("success", true);
                        result.put("message", "用户行为处理成功");
                        result.put("actionType", actionType);
                        result.put("processedBy", "ZRDDSListenerMain");
                }

                log.info("用户行为处理完成: actionType={}, result={}", actionType, result);

            } catch (Exception e) {
                log.error("处理用户行为失败: actionType={}", actionType, e);
                result.put("success", false);
                result.put("message", "处理用户行为失败: " + e.getMessage());
            }

            return result;
        }

        /**
         * 处理运动数据
         */
        private Map<String, Object> processExerciseData(String actionType, Map<String, Object> data) {
            Map<String, Object> result = new HashMap<>();

            try {
                log.info("ZRDDSListenerMain处理运动数据: actionType={}", actionType);

                switch (actionType) {
                    case "START_EXERCISE":
                        result = processStartExercise(data);
                        break;
                    case "END_EXERCISE":
                        result = processEndExercise(data);
                        break;
                    default:
                        result.put("success", true);
                        result.put("message", "运动数据处理成功");
                        result.put("actionType", actionType);
                        result.put("processedBy", "ZRDDSListenerMain");
                }

                log.info("运动数据处理完成: actionType={}, result={}", actionType, result);

            } catch (Exception e) {
                log.error("处理运动数据失败: actionType={}", actionType, e);
                result.put("success", false);
                result.put("message", "处理运动数据失败: " + e.getMessage());
            }

            return result;
        }

        /**
         * 处理开始运动业务逻辑
         */
        private Map<String, Object> processStartExercise(Map<String, Object> data) {
            Map<String, Object> result = new HashMap<>();

            try {
                Long userId = Long.valueOf(data.get("userId").toString());
                Long exerciseId = Long.valueOf(data.get("exerciseId").toString());

                log.info("ZRDDSListenerMain开始处理开始运动业务: userId={}, exerciseId={}", userId, exerciseId);

                // 调用运动记录服务开始运动
                com.team9.fitness.entity.ExerciseRecord exerciseRecord = exerciseRecordService
                        .startExerciseByZRDDS(userId, exerciseId);

                if (exerciseRecord != null) {
                    result.put("success", true);
                    result.put("message", "运动开始成功");
                    result.put("recordId", exerciseRecord.getId());
                    result.put("startTime", exerciseRecord.getStartTime());
                    result.put("status", exerciseRecord.getStatus());
                    result.put("processedBy", "ZRDDSListenerMain");
                    log.info("ZRDDSListenerMain开始运动成功: recordId={}", exerciseRecord.getId());
                } else {
                    result.put("success", false);
                    result.put("message", "运动开始失败，请检查运动信息或当前运动状态");
                    result.put("processedBy", "ZRDDSListenerMain");
                    log.warn("ZRDDSListenerMain开始运动失败: userId={}, exerciseId={}", userId, exerciseId);
                }
            } catch (Exception e) {
                log.error("ZRDDSListenerMain处理开始运动业务失败", e);
                result.put("success", false);
                result.put("message", "开始运动处理失败: " + e.getMessage());
                result.put("processedBy", "ZRDDSListenerMain");
            }

            return result;
        }

        /**
         * 处理结束运动业务逻辑
         */
        private Map<String, Object> processEndExercise(Map<String, Object> data) {
            Map<String, Object> result = new HashMap<>();

            try {
                Long recordId = Long.valueOf(data.get("recordId").toString());
                Double avgHeartRate = data.get("avgHeartRate") != null
                        ? Double.valueOf(data.get("avgHeartRate").toString())
                        : null;
                Double maxHeartRate = data.get("maxHeartRate") != null
                        ? Double.valueOf(data.get("maxHeartRate").toString())
                        : null;
                Double avgSpeed = data.get("avgSpeed") != null ? Double.valueOf(data.get("avgSpeed").toString()) : null;
                Double maxSpeed = data.get("maxSpeed") != null ? Double.valueOf(data.get("maxSpeed").toString()) : null;

                log.info("ZRDDSListenerMain开始处理结束运动业务: recordId={}", recordId);

                // 调用运动记录服务结束运动
                com.team9.fitness.entity.ExerciseRecord exerciseRecord = exerciseRecordService.endExerciseByZRDDS(
                        recordId, avgHeartRate, maxHeartRate, avgSpeed, maxSpeed);

                if (exerciseRecord != null) {
                    result.put("success", true);
                    result.put("message", "运动结束成功");
                    result.put("recordId", exerciseRecord.getId());
                    result.put("endTime", exerciseRecord.getEndTime());
                    result.put("duration", exerciseRecord.getDuration());
                    result.put("status", exerciseRecord.getStatus());
                    result.put("processedBy", "ZRDDSListenerMain");
                    log.info("ZRDDSListenerMain结束运动成功: recordId={}", recordId);
                } else {
                    result.put("success", false);
                    result.put("message", "运动结束失败，请检查运动记录状态");
                    result.put("processedBy", "ZRDDSListenerMain");
                    log.warn("ZRDDSListenerMain结束运动失败: recordId={}", recordId);
                }
            } catch (Exception e) {
                log.error("ZRDDSListenerMain处理结束运动业务失败", e);
                result.put("success", false);
                result.put("message", "结束运动处理失败: " + e.getMessage());
                result.put("processedBy", "ZRDDSListenerMain");
            }

            return result;
        }

        /**
         * 处理饮食记录数据
         */
        private Map<String, Object> processDietRecord(String actionType, Map<String, Object> data) {
            Map<String, Object> result = new HashMap<>();

            try {
                result.put("success", true);
                result.put("message", "饮食记录处理成功");
                result.put("actionType", actionType);
                result.put("processedBy", "ZRDDSListenerMain");
            } catch (Exception e) {
                log.error("处理饮食记录失败: actionType={}", actionType, e);
                result.put("success", false);
                result.put("message", "处理饮食记录失败: " + e.getMessage());
            }

            return result;
        }

        /**
         * 处理社区活动数据
         */
        private Map<String, Object> processCommunityActivity(String actionType, Map<String, Object> data) {
            Map<String, Object> result = new HashMap<>();

            try {
                result.put("success", true);
                result.put("message", "社区活动处理成功");
                result.put("actionType", actionType);
                result.put("processedBy", "ZRDDSListenerMain");
            } catch (Exception e) {
                log.error("处理社区活动失败: actionType={}", actionType, e);
                result.put("success", false);
                result.put("message", "处理社区活动失败: " + e.getMessage());
            }

            return result;
        }
    }
}
