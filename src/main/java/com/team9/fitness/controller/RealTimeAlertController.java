package com.team9.fitness.controller;

import com.team9.fitness.entity.AlertMessage;
import com.team9.fitness.service.RealTimeAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 实时警报控制器
 * 提供实时警报相关的API接口
 */
@RestController
@RequestMapping("/api/realtime-alerts")
public class RealTimeAlertController {

    private static final Logger log = LoggerFactory.getLogger(RealTimeAlertController.class);

    @Autowired
    private RealTimeAlertService realTimeAlertService;

    /**
     * 创建自定义警报
     */
    @PostMapping("/custom")
    public ResponseEntity<Map<String, Object>> createCustomAlert(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam AlertMessage.AlertLevel level) {

        Map<String, Object> response = new HashMap<>();

        try {
            AlertMessage alert = realTimeAlertService.createCustomAlert(title, content, level);

            response.put("success", true);
            response.put("message", "自定义警报创建成功");
            response.put("alert", alert);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("创建自定义警报失败", e);

            response.put("success", false);
            response.put("message", "创建自定义警报失败: " + e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取警报统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getAlertStatistics() {
        Map<String, Object> response = new HashMap<>();

        try {
            RealTimeAlertService.AlertStatistics stats = realTimeAlertService.getAlertStatistics();

            response.put("success", true);
            response.put("statistics", stats.getAllSensorAlertCounts());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取警报统计失败", e);

            response.put("success", false);
            response.put("message", "获取警报统计失败: " + e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 重置警报统计
     */
    @PostMapping("/statistics/reset")
    public ResponseEntity<Map<String, Object>> resetAlertStatistics() {
        Map<String, Object> response = new HashMap<>();

        try {
            realTimeAlertService.resetAlertStatistics();

            response.put("success", true);
            response.put("message", "警报统计已重置");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("重置警报统计失败", e);

            response.put("success", false);
            response.put("message", "重置警报统计失败: " + e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 手动触发系统健康检查
     */
    @PostMapping("/health-check")
    public ResponseEntity<Map<String, Object>> triggerHealthCheck() {
        Map<String, Object> response = new HashMap<>();

        try {
            // 手动触发健康检查
            realTimeAlertService.checkSystemHealth();

            response.put("success", true);
            response.put("message", "系统健康检查已触发");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("触发系统健康检查失败", e);

            response.put("success", false);
            response.put("message", "触发系统健康检查失败: " + e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取实时警报状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAlertStatus() {
        Map<String, Object> response = new HashMap<>();

        try {
            RealTimeAlertService.AlertStatistics stats = realTimeAlertService.getAlertStatistics();

            // 计算总警报数
            int totalAlerts = stats.getAllSensorAlertCounts().values().stream()
                    .mapToInt(Integer::intValue)
                    .sum();

            response.put("success", true);
            response.put("totalAlerts", totalAlerts);
            response.put("sensorAlerts", stats.getAllSensorAlertCounts());
            response.put("status", totalAlerts > 0 ? "active" : "normal");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("获取警报状态失败", e);

            response.put("success", false);
            response.put("message", "获取警报状态失败: " + e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 测试警报功能
     */
    @PostMapping("/test")
    public ResponseEntity<Map<String, Object>> testAlert(
            @RequestParam(defaultValue = "INFO") AlertMessage.AlertLevel level) {

        Map<String, Object> response = new HashMap<>();

        try {
            String title = "测试警报";
            String content = String.format("这是一个%s级别的测试警报，时间：%s",
                    level.getDescription(),
                    java.time.LocalDateTime.now().toString());

            AlertMessage alert = realTimeAlertService.createCustomAlert(title, content, level);

            response.put("success", true);
            response.put("message", "测试警报创建成功");
            response.put("alert", alert);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("创建测试警报失败", e);

            response.put("success", false);
            response.put("message", "创建测试警报失败: " + e.getMessage());

            return ResponseEntity.badRequest().body(response);
        }
    }
}
