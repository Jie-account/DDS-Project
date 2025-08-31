package com.team9.fitness.controller;

import com.team9.fitness.service.ZRDDSManagerService;
import com.team9.fitness.service.ZRDDSDataExchangeService;
import com.team9.fitness.service.CallbackRegistryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * ZRDDS控制器
 * 提供ZRDDS中间件相关的API接口
 */
@RestController
@RequestMapping("/api/zrdds")
public class ZRDDSController {

    private static final Logger log = LoggerFactory.getLogger(ZRDDSController.class);

    @Autowired
    private ZRDDSManagerService zrddsManagerService;

    @Autowired
    private ZRDDSDataExchangeService zrddsDataExchangeService;

    @Autowired
    private CallbackRegistryService callbackRegistryService;

    /**
     * 获取ZRDDS状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getZRDDSStatus() {
        Map<String, Object> response = new HashMap<>();

        try {
            boolean initialized = zrddsManagerService.isInitialized();
            Set<String> subscribedTopics = zrddsManagerService.getSubscribedTopics();
            int messageCount = zrddsDataExchangeService.getMessageCount();

            response.put("success", true);
            response.put("initialized", initialized);
            response.put("subscribedTopics", subscribedTopics);
            response.put("messageCount", messageCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取ZRDDS状态失败", e);
            response.put("success", false);
            response.put("message", "获取状态失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 获取回调注册服务状态
     */
    @GetMapping("/callback-status")
    public ResponseEntity<Map<String, Object>> getCallbackStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("callbackCount", callbackRegistryService.getCallbackCount());
        response.put("message", "回调注册服务状态正常");
        return ResponseEntity.ok(response);
    }

    /**
     * 清理所有回调
     */
    @PostMapping("/clear-callbacks")
    public ResponseEntity<Map<String, Object>> clearCallbacks() {
        Map<String, Object> response = new HashMap<>();
        try {
            callbackRegistryService.clearAllCallbacks();
            response.put("success", true);
            response.put("message", "所有回调已清理");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("清理回调失败", e);
            response.put("success", false);
            response.put("message", "清理回调失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 订阅主题
     */
    @PostMapping("/subscribe/{topicName}")
    public ResponseEntity<Map<String, Object>> subscribeTopic(@PathVariable String topicName) {
        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = zrddsDataExchangeService.subscribeTopic(topicName);

            response.put("success", success);
            if (success) {
                response.put("message", "成功订阅主题：" + topicName);
            } else {
                response.put("message", "订阅主题失败：" + topicName);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("订阅主题失败: {}", topicName, e);
            response.put("success", false);
            response.put("message", "订阅失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 取消订阅主题
     */
    @PostMapping("/unsubscribe/{topicName}")
    public ResponseEntity<Map<String, Object>> unsubscribeTopic(@PathVariable String topicName) {
        Map<String, Object> response = new HashMap<>();

        try {
            boolean success = zrddsDataExchangeService.unsubscribeTopic(topicName);

            response.put("success", success);
            if (success) {
                response.put("message", "成功取消订阅主题：" + topicName);
            } else {
                response.put("message", "取消订阅主题失败：" + topicName);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("取消订阅主题失败: {}", topicName, e);
            response.put("success", false);
            response.put("message", "取消订阅失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 订阅所有主题
     */
    @PostMapping("/subscribe-all")
    public ResponseEntity<Map<String, Object>> subscribeAllTopics() {
        Map<String, Object> response = new HashMap<>();

        try {
            zrddsDataExchangeService.subscribeAllTopics();

            response.put("success", true);
            response.put("message", "成功订阅所有主题");
            response.put("topics", zrddsDataExchangeService.getSubscribedTopics());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("订阅所有主题失败", e);
            response.put("success", false);
            response.put("message", "订阅所有主题失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 发布测试数据
     */
    @PostMapping("/publish-test")
    public ResponseEntity<Map<String, Object>> publishTestData(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String topicType = (String) request.get("topicType");
            String actionType = (String) request.get("actionType");
            Long userId = ((Number) request.get("userId")).longValue();
            String username = (String) request.get("username");

            boolean success = false;

            switch (topicType) {
                case "USER_ACTION":
                    success = zrddsDataExchangeService.publishUserAction(actionType, userId, username, request);
                    break;
                case "EXERCISE_DATA":
                    String exerciseType = (String) request.get("exerciseType");
                    success = zrddsDataExchangeService.publishExerciseData(actionType, userId, exerciseType, request);
                    break;
                case "DIET_RECORD":
                    String foodName = (String) request.get("foodName");
                    success = zrddsDataExchangeService.publishDietRecord(actionType, userId, foodName, request);
                    break;
                case "COMMUNITY_ACTIVITY":
                    Long postId = ((Number) request.get("postId")).longValue();
                    success = zrddsDataExchangeService.publishCommunityActivity(actionType, userId, postId, request);
                    break;
                default:
                    response.put("success", false);
                    response.put("message", "未知的主题类型：" + topicType);
                    return ResponseEntity.ok(response);
            }

            response.put("success", success);
            if (success) {
                response.put("message", "测试数据发布成功");
            } else {
                response.put("message", "测试数据发布失败");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("发布测试数据失败", e);
            response.put("success", false);
            response.put("message", "发布测试数据失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 获取主题列表
     */
    @GetMapping("/topics")
    public ResponseEntity<Map<String, Object>> getTopics() {
        Map<String, Object> response = new HashMap<>();

        try {
            Map<String, String> topics = new HashMap<>();
            topics.put("USER_ACTION", ZRDDSDataExchangeService.TOPIC_USER_ACTION);
            topics.put("EXERCISE_DATA", ZRDDSDataExchangeService.TOPIC_EXERCISE_DATA);
            topics.put("DIET_RECORD", ZRDDSDataExchangeService.TOPIC_DIET_RECORD);
            topics.put("COMMUNITY_ACTIVITY", ZRDDSDataExchangeService.TOPIC_COMMUNITY_ACTIVITY);

            response.put("success", true);
            response.put("topics", topics);
            response.put("subscribedTopics", zrddsDataExchangeService.getSubscribedTopics());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取主题列表失败", e);
            response.put("success", false);
            response.put("message", "获取主题列表失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
}
