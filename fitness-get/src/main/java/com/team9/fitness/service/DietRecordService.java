package com.team9.fitness.service;

import com.team9.fitness.entity.DietRecord;

import java.util.List;
import java.util.Map;

/**
 * 饮食记录服务接口
 */
public interface DietRecordService {

    /**
     * 创建饮食记录
     */
    DietRecord createDietRecord(DietRecord dietRecord);

    /**
     * 根据用户ID和日期获取饮食记录
     */
    List<DietRecord> getDietRecordsByUserAndDate(Long userId, String date);

    /**
     * 获取用户的营养汇总
     */
    Map<String, Object> getNutritionSummaryByUserAndDate(Long userId, String date);

    /**
     * 根据用户ID获取所有饮食记录
     */
    List<DietRecord> getDietRecordsByUser(Long userId);

    /**
     * 删除饮食记录
     */
    void deleteDietRecord(Long id);
}
