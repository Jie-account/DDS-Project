package com.team9.fitness.service;

import com.team9.fitness.entity.UserProfile;
import com.team9.fitness.mapper.UserProfileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * 用户个人信息服务
 */
@Service
@Transactional
@Slf4j
public class UserProfileService {

    @Autowired
    private UserProfileMapper userProfileMapper;

    /**
     * 保存或更新用户个人信息
     */
    public UserProfile saveOrUpdateUserProfile(UserProfile userProfile) {
        log.info("保存或更新用户个人信息: userId={}", userProfile.getUserId());

        userProfile.setCreatedAtIfNull();
        userProfile.setUpdatedAtIfNull();

        UserProfile existingProfile = userProfileMapper.selectByUserId(userProfile.getUserId());

        if (existingProfile != null) {
            // 更新现有记录
            userProfile.setId(existingProfile.getId());
            userProfile.setCreatedAt(existingProfile.getCreatedAt());
            userProfileMapper.updateByUserId(userProfile);
            log.info("更新用户个人信息成功: userId={}", userProfile.getUserId());
        } else {
            // 创建新记录
            userProfileMapper.insert(userProfile);
            log.info("创建用户个人信息成功: userId={}", userProfile.getUserId());
        }

        return userProfile;
    }

    /**
     * 根据用户ID获取个人信息
     */
    public UserProfile getUserProfileByUserId(Long userId) {
        log.info("获取用户个人信息: userId={}", userId);
        return userProfileMapper.selectByUserId(userId);
    }


    /**
     * 删除用户个人信息
     */
    public void deleteUserProfileByUserId(Long userId) {
        log.info("删除用户个人信息: userId={}", userId);
        userProfileMapper.deleteByUserId(userId);
    }
}
