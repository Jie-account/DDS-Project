package com.team9.fitness.mapper;

import com.team9.fitness.entity.CommunityPost;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CommunityPostMapper {

    @Insert("INSERT INTO community_post (user_id, title, content, created_at, updated_at) " +
            "VALUES (#{userId}, #{title}, #{content}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CommunityPost post);

    @Select("SELECT * FROM community_post ORDER BY created_at DESC")
    List<CommunityPost> selectAllOrderByCreatedAtDesc();

    @Select("SELECT * FROM community_post WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<CommunityPost> selectByUserIdOrderByCreatedAtDesc(Long userId);

    @Select("SELECT * FROM community_post WHERE id = #{id}")
    Optional<CommunityPost> selectById(Long id);

    @Update("UPDATE community_post SET title = #{title}, content = #{content}, updated_at = #{updatedAt} WHERE id = #{id}")
    int updateById(CommunityPost post);

    @Delete("DELETE FROM community_post WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM community_post WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
