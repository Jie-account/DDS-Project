package com.team9.fitness.service;

import com.team9.fitness.entity.AlertMessage;
import com.team9.fitness.entity.SensorData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 实时警报服务
 * 提供智能警报检测、频率控制、升级机制等功能
 */
@Service
public class RealTimeAlertService {

    private static final Logger log = LoggerFactory.getLogger(RealTimeAlertService.class);

    @Autowired
    private AlertMessageService alertMessageService;

    @Autowired
    private WebSocketService webSocketService;

    @Autowired
    private SystemConfigService systemConfigService;

    // 警报频率控制：记录每个传感器类型的警报次数
    private final ConcurrentHashMap<String, AtomicInteger> alertCounters = new ConcurrentHashMap<>();

    // 警报升级记录：记录连续警报次数
    private final ConcurrentHashMap<String, AtomicInteger> consecutiveAlertCounters = new ConcurrentHashMap<>();

    // 最后警报时间：用于频率控制
    private final ConcurrentHashMap<String, LocalDateTime> lastAlertTimes = new ConcurrentHashMap<>();

    // 配置键
    private static final String TEMPERATURE_THRESHOLD_KEY = "sensor.temperature.threshold";
    private static final String HUMIDITY_THRESHOLD_KEY = "sensor.humidity.threshold";
    private static final String ALERT_FREQUENCY_LIMIT_KEY = "alert.frequency.limit.minutes";
    private static final String ALERT_UPGRADE_THRESHOLD_KEY = "alert.upgrade.threshold.count";

    /**
     * 处理传感器数据并检查是否需要创建警报
     */
    public void processSensorData(SensorData sensorData) {
        try {
            String sensorType = sensorData.getSensorType().name().toLowerCase();
            String thresholdKey = getThresholdKey(sensorType);

            // 获取阈值配置
            systemConfigService.getDoubleConfig(thresholdKey).ifPresent(threshold -> {
                if (sensorData.getValue() > threshold) {
                    // 检查警报频率限制
                    if (shouldCreateAlert(sensorType)) {
                        createAlert(sensorData, threshold);
                    } else {
                        log.debug("警报频率限制：跳过{}传感器警报", sensorType);
                    }
                } else {
                    // 数值恢复正常，重置连续警报计数器
                    resetConsecutiveAlertCounter(sensorType);
                }
            });
        } catch (Exception e) {
            log.error("处理传感器数据警报失败: {}", sensorData, e);
        }
    }

    /**
     * 创建警报
     */
    private void createAlert(SensorData sensorData, double threshold) {
        String sensorType = sensorData.getSensorType().name().toLowerCase();

        // 确定警报级别
        AlertMessage.AlertLevel level = determineAlertLevel(sensorData, threshold);

        // 创建警报消息
        AlertMessage alert = createAlertMessage(sensorData, threshold, level);

        // 保存警报
        AlertMessage savedAlert = alertMessageService.createAlert(alert);

        // 推送实时警报
        webSocketService.pushAlertData(savedAlert);

        // 更新警报统计
        updateAlertStatistics(sensorType);

        log.info("创建实时警报: 级别={}, 传感器={}, 数值={:.2f}, 阈值={:.2f}",
                level, sensorType, sensorData.getValue(), threshold);
    }

    /**
     * 确定警报级别
     */
    private AlertMessage.AlertLevel determineAlertLevel(SensorData sensorData, double threshold) {
        double ratio = sensorData.getValue() / threshold;
        int consecutiveCount = getConsecutiveAlertCount(sensorData.getSensorType().name().toLowerCase());

        if (ratio >= 1.5) {
            return AlertMessage.AlertLevel.CRITICAL;
        } else if (ratio >= 1.3 || consecutiveCount >= 5) {
            return AlertMessage.AlertLevel.ERROR;
        } else if (ratio >= 1.1 || consecutiveCount >= 3) {
            return AlertMessage.AlertLevel.WARNING;
        } else {
            return AlertMessage.AlertLevel.INFO;
        }
    }

    /**
     * 创建警报消息
     */
    private AlertMessage createAlertMessage(SensorData sensorData, double threshold, AlertMessage.AlertLevel level) {
        String sensorType = sensorData.getSensorType().name().toLowerCase();
        int consecutiveCount = getConsecutiveAlertCount(sensorType);

        String title = String.format("%s传感器%s警报",
                sensorData.getSensorType().getDescription(),
                level.getDescription());

        String content = String.format("%s传感器数值%.2f%s超过阈值%.2f%s",
                sensorData.getSensorType().getDescription(),
                sensorData.getValue(),
                sensorData.getUnit(),
                threshold,
                sensorData.getUnit());

        // 如果是连续警报，添加连续次数信息
        if (consecutiveCount > 1) {
            content += String.format("（连续%d次超过阈值）", consecutiveCount);
        }

        return AlertMessage.builder()
                .level(level)
                .title(title)
                .content(content)
                .sensorType(sensorData.getSensorType())
                .triggerValue(sensorData.getValue())
                .threshold(threshold)
                .isRead(false)
                .build();
    }

    /**
     * 检查是否应该创建警报（频率控制）
     */
    private boolean shouldCreateAlert(String sensorType) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastAlertTime = lastAlertTimes.get(sensorType);

        // 获取频率限制配置（默认2秒）
        double frequencyLimitMinutes = systemConfigService.getDoubleConfig(ALERT_FREQUENCY_LIMIT_KEY).orElse(0.033);

        if (lastAlertTime == null) {
            return true; // 第一次警报
        }

        // 检查是否超过频率限制（转换为秒）
        long frequencyLimitSeconds = Math.round(frequencyLimitMinutes * 60);
        return now.isAfter(lastAlertTime.plusSeconds(frequencyLimitSeconds));
    }

    /**
     * 更新警报统计
     */
    private void updateAlertStatistics(String sensorType) {
        // 更新警报计数器
        alertCounters.computeIfAbsent(sensorType, k -> new AtomicInteger(0)).incrementAndGet();

        // 更新连续警报计数器
        consecutiveAlertCounters.computeIfAbsent(sensorType, k -> new AtomicInteger(0)).incrementAndGet();

        // 更新最后警报时间
        lastAlertTimes.put(sensorType, LocalDateTime.now());
    }

    /**
     * 重置连续警报计数器
     */
    private void resetConsecutiveAlertCounter(String sensorType) {
        consecutiveAlertCounters.remove(sensorType);
    }

    /**
     * 获取连续警报次数
     */
    private int getConsecutiveAlertCount(String sensorType) {
        AtomicInteger counter = consecutiveAlertCounters.get(sensorType);
        return counter != null ? counter.get() : 0;
    }

    /**
     * 获取阈值配置键
     */
    private String getThresholdKey(String sensorType) {
        switch (sensorType) {
            case "temperature":
                return TEMPERATURE_THRESHOLD_KEY;
            case "humidity":
                return HUMIDITY_THRESHOLD_KEY;
            default:
                return "sensor." + sensorType + ".threshold";
        }
    }

    /**
     * 手动创建自定义警报
     */
    public AlertMessage createCustomAlert(String title, String content, AlertMessage.AlertLevel level) {
        AlertMessage alert = AlertMessage.builder()
                .level(level)
                .title(title)
                .content(content)
                .isRead(false)
                .build();

        AlertMessage savedAlert = alertMessageService.createAlert(alert);
        webSocketService.pushAlertData(savedAlert);

        log.info("创建自定义警报: 级别={}, 标题={}", level, title);
        return savedAlert;
    }

    /**
     * 批量处理警报
     */
    public void processBatchAlerts(List<SensorData> sensorDataList) {
        for (SensorData sensorData : sensorDataList) {
            processSensorData(sensorData);
        }
    }

    /**
     * 获取警报统计信息
     */
    public AlertStatistics getAlertStatistics() {
        AlertStatistics stats = new AlertStatistics();

        for (String sensorType : alertCounters.keySet()) {
            AtomicInteger counter = alertCounters.get(sensorType);
            if (counter != null) {
                stats.addSensorAlertCount(sensorType, counter.get());
            }
        }

        return stats;
    }

    /**
     * 重置警报统计
     */
    public void resetAlertStatistics() {
        alertCounters.clear();
        consecutiveAlertCounters.clear();
        lastAlertTimes.clear();
        log.info("警报统计已重置");
    }

    /**
     * 定期清理旧警报（每天凌晨2点执行）
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldAlerts() {
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusDays(30); // 保留30天的警报
            alertMessageService.cleanupOldAlerts(cutoffTime);
            log.info("已清理30天前的旧警报");
        } catch (Exception e) {
            log.error("清理旧警报失败", e);
        }
    }

    /**
     * 定期检查系统健康状态（每5分钟执行）
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void checkSystemHealth() {
        try {
            // 检查是否有长时间未处理的严重警报
            List<AlertMessage> criticalAlerts = alertMessageService.getAlertsByLevel(AlertMessage.AlertLevel.CRITICAL);
            long unreadCriticalCount = criticalAlerts.stream().filter(alert -> !alert.getIsRead()).count();

            if (unreadCriticalCount > 0) {
                log.warn("发现{}个未处理的严重警报", unreadCriticalCount);

                // 创建系统健康警报
                createCustomAlert(
                        "系统健康检查警告",
                        String.format("发现%d个未处理的严重警报，请及时处理", unreadCriticalCount),
                        AlertMessage.AlertLevel.WARNING);
            }
        } catch (Exception e) {
            log.error("系统健康检查失败", e);
        }
    }

    /**
     * 警报统计信息
     */
    public static class AlertStatistics {
        private final ConcurrentHashMap<String, Integer> sensorAlertCounts = new ConcurrentHashMap<>();

        public void addSensorAlertCount(String sensorType, int count) {
            sensorAlertCounts.put(sensorType, count);
        }

        public int getSensorAlertCount(String sensorType) {
            return sensorAlertCounts.getOrDefault(sensorType, 0);
        }

        public ConcurrentHashMap<String, Integer> getAllSensorAlertCounts() {
            return sensorAlertCounts;
        }
    }
}
