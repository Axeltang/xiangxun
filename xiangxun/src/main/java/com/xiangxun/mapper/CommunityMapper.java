package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.CommunityPost;
import org.apache.ibatis.annotations.Mapper;

/**
 * 社区帖子Mapper接口
 *
 * @author xiangxun
 * @date 2024-04-30
 */
@Mapper
public interface CommunityMapper extends BaseMapper<CommunityPost> {

}