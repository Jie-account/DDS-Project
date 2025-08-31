package com.team9.fitness.mapper;

import com.team9.fitness.entity.PostComment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface PostCommentMapper {

    @Insert("INSERT INTO post_comment (post_id, user_id, content, created_at) " +
            "VALUES (#{postId}, #{userId}, #{content}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostComment comment);

    @Select("SELECT * FROM post_comment WHERE post_id = #{postId} ORDER BY created_at ASC")
    List<PostComment> selectByPostIdOrderByCreatedAtAsc(Long postId);

    @Select("SELECT * FROM post_comment WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<PostComment> selectByUserIdOrderByCreatedAtDesc(Long userId);

    @Select("SELECT * FROM post_comment WHERE id = #{id}")
    Optional<PostComment> selectById(Long id);

    @Update("UPDATE post_comment SET content = #{content} WHERE id = #{id}")
    int updateById(PostComment comment);

    @Delete("DELETE FROM post_comment WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM post_comment WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Delete("DELETE FROM post_comment WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
