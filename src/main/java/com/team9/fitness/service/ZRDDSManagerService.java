package com.team9.fitness.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ZRDDS管理器服务
 * 负责ZRDDS中间件的初始化、连接管理和基本操作
 */
@Service
public class ZRDDSManagerService {

    private static final Logger log = LoggerFactory.getLogger(ZRDDSManagerService.class);

    @Value("${zrdds.domain-id:0}")
    private int domainId;

    @Value("${zrdds.participant-id:1}")
    private int participantId;

    @Value("${zrdds.qos-profile:ZRDDS_PROFILE_1}")
    private String qosProfile;

    private boolean initialized = false;
    private final Set<String> subscribedTopics = ConcurrentHashMap.newKeySet();

    // 使用回调接口避免循环依赖
    private DataReceivedCallback dataReceivedCallback;

    /**
     * 初始化ZRDDS
     */
    @PostConstruct
    public void initialize() {
        try {
            log.info("开始初始化ZRDDS中间件...");

            // 加载ZRDDS库
            System.loadLibrary("ZRDDS_JAVA");

            // 模拟ZRDDS初始化（实际项目中需要根据ZRDDS API进行初始化）
            initialized = true;
            log.info("ZRDDS中间件初始化成功 - DomainId: {}, ParticipantId: {}", domainId, participantId);

        } catch (Exception e) {
            log.error("ZRDDS中间件初始化失败", e);
            throw new RuntimeException("ZRDDS初始化失败", e);
        }
    }

    /**
     * 销毁ZRDDS资源
     */
    @PreDestroy
    public void destroy() {
        try {
            log.info("ZRDDS资源已清理");
        } catch (Exception e) {
            log.error("清理ZRDDS资源失败", e);
        }
    }

    /**
     * 检查是否已初始化
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * 获取已订阅的主题
     */
    public Set<String> getSubscribedTopics() {
        return new HashSet<>(subscribedTopics);
    }

    /**
     * 添加订阅主题
     */
    public void addSubscribedTopic(String topicName) {
        subscribedTopics.add(topicName);
        log.info("添加订阅主题: {}", topicName);
    }

    /**
     * 移除订阅主题
     */
    public void removeSubscribedTopic(String topicName) {
        subscribedTopics.remove(topicName);
        log.info("移除订阅主题: {}", topicName);
    }

    /**
     * 发布数据到指定主题
     */
    public boolean publishData(String topicName, String data) {
        if (!initialized) {
            log.warn("ZRDDS未初始化，无法发布数据");
            return false;
        }

        try {
            // 模拟数据发布
            log.info("发布数据到主题 {}: {}", topicName, data);

            // 实现自发自用：发布后立即传递给数据监听器处理
            if (dataReceivedCallback != null) {
                dataReceivedCallback.onDataReceived(topicName, data);
            }

            return true;
        } catch (Exception e) {
            log.error("发布数据失败: topic={}, data={}", topicName, data, e);
            return false;
        }
    }

    /**
     * 订阅主题
     */
    public boolean subscribeTopic(String topicName) {
        if (!initialized) {
            log.warn("ZRDDS未初始化，无法订阅主题");
            return false;
        }

        try {
            addSubscribedTopic(topicName);
            log.info("成功订阅主题: {}", topicName);
            return true;
        } catch (Exception e) {
            log.error("订阅主题失败: {}", topicName, e);
            return false;
        }
    }

    /**
     * 取消订阅主题
     */
    public boolean unsubscribeTopic(String topicName) {
        if (!initialized) {
            log.warn("ZRDDS未初始化，无法取消订阅主题");
            return false;
        }

        try {
            removeSubscribedTopic(topicName);
            log.info("成功取消订阅主题: {}", topicName);
            return true;
        } catch (Exception e) {
            log.error("取消订阅主题失败: {}", topicName, e);
            return false;
        }
    }

    /**
     * 设置数据接收回调
     */
    public void setDataReceivedCallback(DataReceivedCallback callback) {
        this.dataReceivedCallback = callback;
    }
}
