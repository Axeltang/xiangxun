package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiangxun.entity.Comment;
import com.xiangxun.mapper.CommentMapper;
import com.xiangxun.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评论服务实现类
 *
 * @author xiangxun
 * @date 2024-12-09
 */
@Service
public class CommentServiceImpl implements CommentService {
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Override
    public Map<String, Object> getComments(Long postId, Integer page, Integer size) {
        // 创建分页对象
        Page<Comment> pageObj = new Page<>(page, size);
        
        // 创建查询条件
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("target_id", postId);
        queryWrapper.eq("target_type", "ugc");
        queryWrapper.orderByDesc("created_at");
        
        // 执行分页查询
        Page<Comment> resultPage = commentMapper.selectPage(pageObj, queryWrapper);
        
        // 处理结果
        List<Comment> comments = resultPage.getRecords();
        
        // 为每个评论设置用户信息（这里简化处理，实际应该从用户表获取）
        for (Comment comment : comments) {
            comment.setUserName("用户" + comment.getUserId());
            comment.setUserAvatar("https://picsum.photos/seed/user" + comment.getUserId() + "/100/100.jpg");
            // 为了兼容前端，设置postId
            comment.setPostId(postId);
        }
        
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", comments);
        result.put("total", resultPage.getTotal());
        result.put("size", resultPage.getSize());
        result.put("pages", resultPage.getPages());
        result.put("page", page);
        
        return result;
    }
    
    @Override
    public Comment createComment(Map<String, Object> commentData) {
        // 创建评论对象
        Comment comment = new Comment();
        comment.setUserId(1L); // 简化处理，使用固定用户ID
        comment.setParentId(null); // 暂时不支持回复评论
        comment.setTargetId(Long.valueOf(commentData.get("postId").toString()));
        comment.setTargetType("ugc");
        comment.setContent(commentData.get("content").toString());
        comment.setLikeCount(0);
        comment.setCreatedAt(new Date());
        comment.setUpdatedAt(new Date());
        
        // 保存到数据库
        int result = commentMapper.insert(comment);
        
        if (result > 0) {
            // 设置用户信息
            comment.setUserName("用户" + comment.getUserId());
            comment.setUserAvatar("https://picsum.photos/seed/user" + comment.getUserId() + "/100/100.jpg");
            // 为了兼容前端，设置postId
            comment.setPostId(comment.getTargetId());
            return comment;
        }
        
        return null;
    }
}