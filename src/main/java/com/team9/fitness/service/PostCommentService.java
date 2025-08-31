package com.team9.fitness.service;

import com.team9.fitness.entity.PostComment;
import com.team9.fitness.mapper.PostCommentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 帖子评论服务
 */
@Service
@Transactional
@Slf4j
public class PostCommentService {

    @Autowired
    private PostCommentMapper postCommentMapper;

    /**
     * 创建评论
     */
    public PostComment createComment(PostComment comment) {
        log.info("创建帖子评论: postId={}, userId={}", comment.getPostId(), comment.getUserId());

        comment.setCreatedAtIfNull();

        postCommentMapper.insert(comment);
        log.info("创建帖子评论成功: id={}", comment.getId());

        return comment;
    }

    /**
     * 根据帖子ID获取评论列表
     */
    public List<PostComment> getCommentsByPostId(Long postId) {
        log.info("获取帖子评论: postId={}", postId);
        return postCommentMapper.selectByPostIdOrderByCreatedAtAsc(postId);
    }

    /**
     * 根据用户ID获取评论列表
     */
    public List<PostComment> getCommentsByUserId(Long userId) {
        log.info("获取用户评论: userId={}", userId);
        return postCommentMapper.selectByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * 根据ID获取评论
     */
    public Optional<PostComment> getCommentById(Long id) {
        log.info("根据ID获取评论: id={}", id);
        return postCommentMapper.selectById(id);
    }

    /**
     * 更新评论
     */
    public PostComment updateComment(PostComment comment) {
        log.info("更新评论: id={}", comment.getId());

        postCommentMapper.updateById(comment);
        log.info("更新评论成功: id={}", comment.getId());

        return comment;
    }

    /**
     * 删除评论
     */
    public void deleteComment(Long id) {
        log.info("删除评论: id={}", id);
        postCommentMapper.deleteById(id);
        log.info("删除评论成功: id={}", id);
    }

    /**
     * 添加评论业务逻辑（供ZRDDS调用）
     */
    public PostComment addCommentByZRDDS(Long userId, Long postId, String content) {
        try {
            log.info("添加评论: userId={}, postId={}", userId, postId);

            PostComment comment = new PostComment();
            comment.setUserId(userId);
            comment.setPostId(postId);
            comment.setContent(content);
            comment.setCreatedAtIfNull();

            postCommentMapper.insert(comment);
            log.info("添加评论成功: id={}", comment.getId());

            return comment;
        } catch (Exception e) {
            log.error("添加评论失败: userId={}, postId={}", userId, postId, e);
            return null;
        }
    }

}
