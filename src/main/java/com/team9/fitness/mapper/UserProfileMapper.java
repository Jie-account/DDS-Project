package com.team9.fitness.mapper;

import com.team9.fitness.entity.UserProfile;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface UserProfileMapper {

    @Insert("INSERT INTO user_profile (user_id, height, weight, gender, birthday, created_at, updated_at) " +
            "VALUES (#{userId}, #{height}, #{weight}, #{gender}, #{birthday}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserProfile userProfile);

    @Select("SELECT * FROM user_profile WHERE user_id = #{userId}")
    UserProfile selectByUserId(Long userId);

    @Update("UPDATE user_profile SET height = #{height}, weight = #{weight}, gender = #{gender}, " +
            "birthday = #{birthday}, updated_at = #{updatedAt} WHERE user_id = #{userId}")
    int updateByUserId(UserProfile userProfile);

    @Delete("DELETE FROM user_profile WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);

    @Select("SELECT * FROM user_profile WHERE id = #{id}")
    Optional<UserProfile> selectById(Long id);
}
