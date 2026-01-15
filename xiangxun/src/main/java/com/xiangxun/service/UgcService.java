package com.xiangxun.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xiangxun.entity.Ugc;
import com.xiangxun.entity.UgcComment;

import java.util.List;

/**
 * 用户生成内容(UGC)Service接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface UgcService extends IService<Ugc> {

    /**
     * 发布UGC内容
     *
     * @param ugc UGC内容
     * @return 发布结果
     */
    boolean publishUgc(Ugc ugc);

    /**
     * 获取UGC详情
     *
     * @param id UGC ID
     * @return UGC详情
     */
    Ugc getUgcById(Long id);

    /**
     * 获取香型相关的UGC列表
     *
     * @param fragranceId 香型ID
     * @return UGC列表
     */
    List<Ugc> getUgcByFragranceId(Long fragranceId);

    /**
     * 获取场景相关的UGC列表
     *
     * @param sceneId 场景ID
     * @return UGC列表
     */
    List<Ugc> getUgcBySceneId(Long sceneId);

    /**
     * 获取用户发布的UGC列表
     *
     * @param userId 用户ID
     * @return UGC列表
     */
    List<Ugc> getUgcByUserId(Long userId);

    /**
     * 点赞UGC
     *
     * @param ugcId UGC ID
     * @return 点赞结果
     */
    boolean likeUgc(Long ugcId);

    /**
     * 取消点赞UGC
     *
     * @param ugcId UGC ID
     * @return 取消点赞结果
     */
    boolean unlikeUgc(Long ugcId);

    /**
     * 获取热门UGC列表
     *
     * @param limit 限制数量
     * @return UGC列表
     */
    List<Ugc> getHotUgc(Integer limit);

    /**
     * 获取UGC信息流
     *
     * @param page 页码
     * @param size 每页数量
     * @param category 分类
     * @return UGC列表
     */
    List<Ugc> getUgcFeed(Integer page, Integer size, String category);
    
    /**
     * 根据分类获取UGC列表
     *
     * @param category 分类
     * @param page 页码
     * @param size 每页数量
     * @return UGC列表
     */
    List<Ugc> getUgcByCategory(String category, Integer page, Integer size);
    
    /**
     * 发布评论
     *
     * @param ugcComment 评论内容
     * @return 发布结果
     */
    boolean publishComment(UgcComment ugcComment);
    
    /**
     * 获取UGC的评论列表
     *
     * @param ugcId UGC ID
     * @param page 页码
     * @param size 每页数量
     * @return 评论列表
     */
    IPage<UgcComment> getCommentsByUgcId(Long ugcId, Integer page, Integer size);
    
    /**
     * 分享UGC
     *
     * @param ugcId UGC ID
     * @return 分享结果
     */
    boolean shareUgc(Long ugcId);
    
    /**
     * 检查用户是否已点赞
     *
     * @param ugcId UGC ID
     * @param userId 用户ID
     * @return 是否已点赞
     */
    boolean checkUserLike(Long ugcId, Long userId);
}
