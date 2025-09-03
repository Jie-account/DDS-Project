package com.team9.fitness.mapper;

import com.team9.fitness.entity.CommentLike;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 评论点赞数据访问层接口
 * 
 * 提供评论点赞数据的CRUD操作：
 * - 点赞管理：添加、更新、删除点赞记录
 * - 查询功能：支持按用户、评论、状态查询
 * - 统计功能：统计评论的点赞数量
 * - 状态管理：支持点赞、取消点赞状态切换
 */
@Mapper
public interface CommentLikeMapper {

    @Insert("INSERT INTO comment_like (user_id, comment_id, is_liked, created_at) " +
            "VALUES (#{userId}, #{commentId}, #{isLiked}, NOW()) " +
            "ON DUPLICATE KEY UPDATE is_liked = #{isLiked}, created_at = NOW()")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertOrUpdate(CommentLike commentLike);

    @Select("SELECT * FROM comment_like WHERE id = #{id}")
    CommentLike selectById(Long id);

    @Select("SELECT * FROM comment_like WHERE user_id = #{userId} AND comment_id = #{commentId}")
    CommentLike selectByUserIdAndCommentId(Long userId, Long commentId);

    @Select("SELECT * FROM comment_like WHERE comment_id = #{commentId} AND is_liked = TRUE")
    List<CommentLike> selectLikedByCommentId(Long commentId);

    @Select("SELECT * FROM comment_like WHERE user_id = #{userId} AND is_liked = TRUE")
    List<CommentLike> selectLikedByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM comment_like WHERE comment_id = #{commentId} AND is_liked = TRUE")
    int countLikesByCommentId(Long commentId);

    @Select("SELECT COUNT(*) FROM comment_like WHERE user_id = #{userId} AND is_liked = TRUE")
    int countLikesByUserId(Long userId);

    @Update("UPDATE comment_like SET is_liked = #{isLiked}, created_at = NOW() " +
            "WHERE user_id = #{userId} AND comment_id = #{commentId}")
    int updateLikeStatus(Long userId, Long commentId, Boolean isLiked);

    @Delete("DELETE FROM comment_like WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM comment_like WHERE user_id = #{userId} AND comment_id = #{commentId}")
    int deleteByUserIdAndCommentId(Long userId, Long commentId);

    @Delete("DELETE FROM comment_like WHERE comment_id = #{commentId}")
    int deleteByCommentId(Long commentId);
}
