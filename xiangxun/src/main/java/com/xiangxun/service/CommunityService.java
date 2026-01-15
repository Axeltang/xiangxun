package com.xiangxun.service;

import com.xiangxun.entity.CommunityBanner;
import com.xiangxun.entity.CommunityPost;

import java.util.List;
import java.util.Map;

/**
 * 社区服务接口
 *
 * @author xiangxun
 * @date 2024-04-30
 */
public interface CommunityService {

    /**
     * 获取社区轮播图列表
     *
     * @return 轮播图列表
     */
    List<CommunityBanner> getBanners();

    /**
     * 获取社区帖子列表
     *
     * @return 帖子列表
     */
    List<CommunityPost> getPosts();

    /**
     * 分页获取社区帖子列表
     *
     * @param page 页码
     * @param size 每页大小
     * @return 包含帖子列表和分页信息的Map
     */
    Map<String, Object> getPosts(Integer page, Integer size);

    /**
     * 创建社区帖子
     *
     * @param postData 帖子数据
     * @return 创建的帖子
     */
    CommunityPost createPost(Map<String, Object> postData);

    /**
     * 点赞帖子
     *
     * @param postId 帖子ID
     * @return 点赞结果
     */
    boolean likePost(Long postId);
}
