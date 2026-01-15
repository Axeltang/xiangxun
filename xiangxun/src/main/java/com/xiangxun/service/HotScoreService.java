package com.xiangxun.service;

import com.xiangxun.entity.Fragrance;
import com.xiangxun.entity.ScenePattern;
import com.xiangxun.entity.Ugc;

import java.util.List;
import java.util.Map;

/**
 * 热度计算与推荐服务接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface HotScoreService {

    /**
     * 计算并更新所有香型的热度值
     */
    void calculateAndUpdateFragranceHotScore();

    /**
     * 计算并更新单个香型的热度值
     *
     * @param fragrance 香型实体
     */
    void calculateAndUpdateFragranceHotScore(Fragrance fragrance);

    /**
     * 计算并更新所有场景模式的热度值
     */
    void calculateAndUpdateScenePatternHotScore();

    /**
     * 计算并更新单个场景模式的热度值
     *
     * @param scenePattern 场景模式实体
     */
    void calculateAndUpdateScenePatternHotScore(ScenePattern scenePattern);

    /**
     * 计算并更新所有UGC的热度值
     */
    void calculateAndUpdateUgcHotScore();

    /**
     * 计算并更新单个UGC的热度值
     *
     * @param ugc UGC实体
     */
    void calculateAndUpdateUgcHotScore(Ugc ugc);

    /**
     * 推荐香型给用户
     *
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的香型列表
     */
    List<Fragrance> recommendFragrances(Long userId, Integer limit);

    /**
     * 推荐场景模式给用户
     *
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的场景模式列表
     */
    List<ScenePattern> recommendScenePatterns(Long userId, Integer limit);

    /**
     * 推荐UGC给用户
     *
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的UGC列表
     */
    List<Ugc> recommendUgc(Long userId, Integer limit);
    
    /**
     * 获取单个香型的热度值
     *
     * @param fragranceId 香型ID
     * @return 热度值
     */
    Double getFragranceHotScore(Long fragranceId);
    
    /**
     * 批量获取香型的热度值
     *
     * @param fragranceIds 香型ID列表
     * @return 香型ID与热度值的映射
     */
    Map<Long, Double> getFragranceHotScores(List<Long> fragranceIds);
    
    /**
     * 获取单个场景模式的热度值
     *
     * @param scenePatternId 场景模式ID
     * @return 热度值
     */
    Double getScenePatternHotScore(Integer scenePatternId);
    
    /**
     * 获取单个UGC的热度值
     *
     * @param ugcId UGC ID
     * @return 热度值
     */
    Double getUgcHotScore(Long ugcId);
}
