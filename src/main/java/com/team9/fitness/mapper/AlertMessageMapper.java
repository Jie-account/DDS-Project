package com.team9.fitness.mapper;

import com.team9.fitness.entity.AlertMessage;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 警报信息Mapper
 */
@Mapper
public interface AlertMessageMapper {
    
    /**
     * 插入警报信息
     */
    @Insert("INSERT INTO alert_message (level, title, content, sensor_type, trigger_value, threshold, is_read, created_at) " +
            "VALUES (#{level}, #{title}, #{content}, #{sensorType}, #{triggerValue}, #{threshold}, #{isRead}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AlertMessage alertMessage);
    
    /**
     * 根据ID查询警报信息
     */
    @Select("SELECT * FROM alert_message WHERE id = #{id}")
    AlertMessage selectById(Long id);
    
    /**
     * 查找未读的警报信息
     */
    @Select("SELECT * FROM alert_message WHERE is_read = false ORDER BY created_at DESC")
    List<AlertMessage> selectByIsReadFalseOrderByCreatedAtDesc();
    
    /**
     * 查找指定时间范围内的警报信息
     */
    @Select("SELECT * FROM alert_message WHERE created_at BETWEEN #{startTime} AND #{endTime} ORDER BY created_at DESC")
    List<AlertMessage> selectByCreatedAtBetweenOrderByCreatedAtDesc(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据级别查找警报信息
     */
    @Select("SELECT * FROM alert_message WHERE level = #{level} ORDER BY created_at DESC")
    List<AlertMessage> selectByLevelOrderByCreatedAtDesc(String level);
    
    /**
     * 标记警报为已读
     */
    @Update("UPDATE alert_message SET is_read = true WHERE id = #{id}")
    int markAsRead(Long id);
    
    /**
     * 标记所有警报为已读
     */
    @Update("UPDATE alert_message SET is_read = true WHERE is_read = false")
    int markAllAsRead();
    
    /**
     * 统计未读警报数量
     */
    @Select("SELECT COUNT(*) FROM alert_message WHERE is_read = false")
    long countByIsReadFalse();
    
    /**
     * 删除指定时间之前的警报信息
     */
    @Delete("DELETE FROM alert_message WHERE created_at < #{time}")
    int deleteByCreatedAtBefore(LocalDateTime time);
    
    /**
     * 查询所有警报信息
     */
    @Select("SELECT * FROM alert_message ORDER BY created_at DESC")
    List<AlertMessage> selectAll();
    
    /**
     * 更新警报信息
     */
    @Update("UPDATE alert_message SET level = #{level}, title = #{title}, content = #{content}, " +
            "sensor_type = #{sensorType}, trigger_value = #{triggerValue}, threshold = #{threshold}, " +
            "is_read = #{isRead}, created_at = #{createdAt} WHERE id = #{id}")
    int update(AlertMessage alertMessage);
    
    /**
     * 删除警报信息
     */
    @Delete("DELETE FROM alert_message WHERE id = #{id}")
    int deleteById(Long id);
}

