package com.team9.fitness.mapper;

import com.team9.fitness.entity.PostComment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

/**
 * 帖子评论数据访问层接口
 * 
 * 提供帖子评论数据的CRUD操作：
 * - 评论管理：插入、更新、删除评论
 * - 查询功能：支持按帖子、用户、ID查询，支持排序
 * - 统计功能：统计评论的点赞数量
 * - 状态管理：支持用户点赞状态查询
 */
@Mapper
public interface PostCommentMapper {

    @Insert("INSERT INTO post_comment (post_id, user_id, content, like_count, created_at) " +
            "VALUES (#{postId}, #{userId}, #{content}, #{likeCount}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostComment comment);

    @Select("SELECT pc.*, " +
            "(SELECT COUNT(*) FROM comment_like cl WHERE cl.comment_id = pc.id AND cl.is_liked = TRUE) as like_count, " +
            "(SELECT cl.is_liked FROM comment_like cl WHERE cl.user_id = #{currentUserId} AND cl.comment_id = pc.id) as is_liked " +
            "FROM post_comment pc WHERE pc.post_id = #{postId} ORDER BY pc.created_at ASC")
    List<PostComment> selectByPostIdWithStatsOrderByCreatedAtAsc(Long postId, Long currentUserId);

    @Select("SELECT pc.*, " +
            "(SELECT COUNT(*) FROM comment_like cl WHERE cl.comment_id = pc.id AND cl.is_liked = TRUE) as like_count, " +
            "(SELECT cl.is_liked FROM comment_like cl WHERE cl.user_id = #{currentUserId} AND cl.comment_id = pc.id) as is_liked " +
            "FROM post_comment pc WHERE pc.user_id = #{userId} ORDER BY pc.created_at DESC")
    List<PostComment> selectByUserIdWithStatsOrderByCreatedAtDesc(Long userId, Long currentUserId);

    @Select("SELECT pc.*, " +
            "(SELECT COUNT(*) FROM comment_like cl WHERE cl.comment_id = pc.id AND cl.is_liked = TRUE) as like_count, " +
            "(SELECT cl.is_liked FROM comment_like cl WHERE cl.user_id = #{currentUserId} AND cl.comment_id = pc.id) as is_liked " +
            "FROM post_comment pc WHERE pc.id = #{id}")
    Optional<PostComment> selectByIdWithStats(Long id, Long currentUserId);

    @Update("UPDATE post_comment SET content = #{content} WHERE id = #{id}")
    int updateById(PostComment comment);

    @Update("UPDATE post_comment SET like_count = #{likeCount} WHERE id = #{id}")
    int updateLikeCount(Long id, Integer likeCount);

    @Delete("DELETE FROM post_comment WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM post_comment WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Delete("DELETE FROM post_comment WHERE user_id = #{userId}")
    int deleteByUserId(Long userId);
}
