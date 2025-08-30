package com.team9.fitness.mapper;

import com.team9.fitness.entity.SystemConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 系统配置Mapper
 */
@Mapper
public interface SystemConfigMapper {
    
    /**
     * 插入系统配置
     */
    @Insert("INSERT INTO system_config (config_key, config_value, description, updated_at) VALUES (#{configKey}, #{configValue}, #{description}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SystemConfig systemConfig);
    
    /**
     * 根据ID查询系统配置
     */
    @Select("SELECT * FROM system_config WHERE id = #{id}")
    SystemConfig selectById(Long id);
    
    /**
     * 根据配置键查找配置
     */
    @Select("SELECT * FROM system_config WHERE config_key = #{configKey}")
    SystemConfig selectByConfigKey(String configKey);
    
    /**
     * 检查配置键是否存在
     */
    @Select("SELECT COUNT(*) FROM system_config WHERE config_key = #{configKey}")
    int existsByConfigKey(String configKey);
    
    /**
     * 查询所有系统配置
     */
    @Select("SELECT * FROM system_config ORDER BY updated_at DESC")
    List<SystemConfig> selectAll();
    
    /**
     * 更新系统配置
     */
    @Update("UPDATE system_config SET config_value = #{configValue}, description = #{description}, updated_at = #{updatedAt} WHERE config_key = #{configKey}")
    int update(SystemConfig systemConfig);
    
    /**
     * 删除系统配置
     */
    @Delete("DELETE FROM system_config WHERE config_key = #{configKey}")
    int deleteByConfigKey(String configKey);
    
    /**
     * 根据ID删除系统配置
     */
    @Delete("DELETE FROM system_config WHERE id = #{id}")
    int deleteById(Long id);
}

