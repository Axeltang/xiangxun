package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评论Mapper接口
 *
 * @author xiangxun
 * @date 2024-12-09
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}