package com.team9.fitness.mapper;

import com.team9.fitness.entity.SensorData;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 传感器数据Mapper
 */
@Mapper
public interface SensorDataMapper {
    
    /**
     * 插入传感器数据
     */
    @Insert("INSERT INTO sensor_data (sensor_type, value, unit, created_at) VALUES (#{sensorType}, #{value}, #{unit}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SensorData sensorData);
    
    /**
     * 根据ID查询传感器数据
     */
    @Select("SELECT * FROM sensor_data WHERE id = #{id}")
    SensorData selectById(Long id);
    
    /**
     * 根据传感器类型查找最新的数据
     */
    @Select("SELECT * FROM sensor_data WHERE sensor_type = #{sensorType} ORDER BY created_at DESC LIMIT 1")
    SensorData selectFirstBySensorTypeOrderByCreatedAtDesc(String sensorType);
    
    /**
     * 根据传感器类型查找指定时间范围内的数据
     */
    @Select("SELECT * FROM sensor_data WHERE sensor_type = #{sensorType} AND created_at BETWEEN #{startTime} AND #{endTime} ORDER BY created_at DESC")
    List<SensorData> selectBySensorTypeAndCreatedAtBetweenOrderByCreatedAtDesc(
            @Param("sensorType") String sensorType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据传感器类型查找最近10条数据
     */
    @Select("SELECT * FROM sensor_data WHERE sensor_type = #{sensorType} ORDER BY created_at DESC LIMIT 10")
    List<SensorData> selectTop10BySensorTypeOrderByCreatedAtDesc(String sensorType);
    
    /**
     * 计算指定时间范围内的平均值
     */
    @Select("SELECT AVG(value) FROM sensor_data WHERE sensor_type = #{sensorType} AND created_at BETWEEN #{startTime} AND #{endTime}")
    Double calculateAverageByTypeAndTimeRange(
            @Param("sensorType") String sensorType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    /**
     * 删除指定时间之前的数据
     */
    @Delete("DELETE FROM sensor_data WHERE created_at < #{time}")
    int deleteByCreatedAtBefore(LocalDateTime time);
    
    /**
     * 查询所有传感器数据
     */
    @Select("SELECT * FROM sensor_data ORDER BY created_at DESC")
    List<SensorData> selectAll();
    
    /**
     * 更新传感器数据
     */
    @Update("UPDATE sensor_data SET sensor_type = #{sensorType}, value = #{value}, unit = #{unit}, created_at = #{createdAt} WHERE id = #{id}")
    int update(SensorData sensorData);
    
    /**
     * 删除传感器数据
     */
    @Delete("DELETE FROM sensor_data WHERE id = #{id}")
    int deleteById(Long id);
}

