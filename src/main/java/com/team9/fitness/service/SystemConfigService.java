package com.team9.fitness.service;

import com.team9.fitness.entity.SystemConfig;
import com.team9.fitness.mapper.SystemConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 系统配置服务
 */
@Service
@Transactional
public class SystemConfigService {

    private static final Logger log = LoggerFactory.getLogger(SystemConfigService.class);

    @Autowired
    private SystemConfigMapper systemConfigMapper;

    /**
     * 保存或更新配置
     */
    public SystemConfig saveConfig(String configKey, String configValue, String description) {
        SystemConfig existingConfig = systemConfigMapper.selectByConfigKey(configKey);

        if (existingConfig != null) {
            existingConfig.setConfigValue(configValue);
            if (description != null) {
                existingConfig.setDescription(description);
            }
            existingConfig.setUpdatedAtIfNull();
            systemConfigMapper.update(existingConfig);
            log.info("更新配置: key={}, value={}", configKey, configValue);
            return existingConfig;
        } else {
            SystemConfig newConfig = SystemConfig.builder()
                    .configKey(configKey)
                    .configValue(configValue)
                    .description(description)
                    .build();
            newConfig.setUpdatedAtIfNull();
            systemConfigMapper.insert(newConfig);
            log.info("创建配置: key={}, value={}", configKey, configValue);
            return newConfig;
        }
    }

    /**
     * 获取配置值
     */
    @Transactional(readOnly = true)
    public Optional<String> getConfigValue(String configKey) {
        SystemConfig config = systemConfigMapper.selectByConfigKey(configKey);
        return config != null ? Optional.of(config.getConfigValue()) : Optional.empty();
    }

    /**
     * 获取配置对象
     */
    @Transactional(readOnly = true)
    public Optional<SystemConfig> getConfig(String configKey) {
        SystemConfig config = systemConfigMapper.selectByConfigKey(configKey);
        return Optional.ofNullable(config);
    }

    /**
     * 获取数值配置
     */
    @Transactional(readOnly = true)
    public Optional<Double> getDoubleConfig(String configKey) {
        return getConfigValue(configKey)
                .map(value -> {
                    try {
                        return Double.parseDouble(value);
                    } catch (NumberFormatException e) {
                        log.warn("配置值不是有效的数字: key={}, value={}", configKey, value);
                        return null;
                    }
                });
    }

    /**
     * 获取整数配置
     */
    @Transactional(readOnly = true)
    public Optional<Integer> getIntegerConfig(String configKey) {
        return getConfigValue(configKey)
                .map(value -> {
                    try {
                        return Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        log.warn("配置值不是有效的整数: key={}, value={}", configKey, value);
                        return null;
                    }
                });
    }

    /**
     * 检查配置是否存在
     */
    @Transactional(readOnly = true)
    public boolean configExists(String configKey) {
        return systemConfigMapper.existsByConfigKey(configKey) > 0;
    }

    /**
     * 删除配置
     */
    public void deleteConfig(String configKey) {
        SystemConfig config = systemConfigMapper.selectByConfigKey(configKey);
        if (config != null) {
            systemConfigMapper.deleteByConfigKey(configKey);
            log.info("删除配置: key={}", configKey);
        }
    }
}
