package com.xiangxun.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiangxun.entity.Comment;

import java.util.Map;

/**
 * 评论服务接口
 *
 * @author xiangxun
 * @date 2024-12-09
 */
public interface CommentService {
    
    /**
     * 获取评论列表
     *
     * @param postId 帖子ID
     * @param page 页码
     * @param size 每页大小
     * @return 分页评论数据
     */
    Map<String, Object> getComments(Long postId, Integer page, Integer size);
    
    /**
     * 创建评论
     *
     * @param commentData 评论数据
     * @return 创建的评论
     */
    Comment createComment(Map<String, Object> commentData);
}