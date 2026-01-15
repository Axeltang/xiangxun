package com.xiangxun.service;

import java.util.List;
import java.util.Map;

/**
 * Redis缓存服务接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface RedisCacheService {

    /**
     * 缓存香型热度值
     *
     * @param fragranceId 香型ID
     * @param hotScore 热度值
     */
    void cacheFragranceHotScore(Long fragranceId, Double hotScore);

    /**
     * 获取香型热度值
     *
     * @param fragranceId 香型ID
     * @return 热度值
     */
    Double getFragranceHotScore(Long fragranceId);

    /**
     * 批量获取香型热度值
     *
     * @param fragranceIds 香型ID列表
     * @return 香型ID与热度值的映射
     */
    Map<Long, Double> getFragranceHotScores(List<Long> fragranceIds);

    /**
     * 缓存场景模式热度值
     *
     * @param sceneId 场景ID
     * @param hotScore 热度值
     */
    void cacheSceneHotScore(Long sceneId, Double hotScore);

    /**
     * 获取场景模式热度值
     *
     * @param sceneId 场景ID
     * @return 热度值
     */
    Double getSceneHotScore(Long sceneId);

    /**
     * 批量获取场景模式热度值
     *
     * @param sceneIds 场景ID列表
     * @return 场景ID与热度值的映射
     */
    Map<Long, Double> getSceneHotScores(List<Long> sceneIds);

    /**
     * 缓存热门香型列表
     *
     * @param fragrances 热门香型列表
     */
    void cacheHotFragrances(List<Object> fragrances);

    /**
     * 获取热门香型列表
     *
     * @return 热门香型列表
     */
    List<Object> getHotFragrances();

    /**
     * 缓存热门场景模式列表
     *
     * @param scenes 热门场景模式列表
     */
    void cacheHotScenes(List<Object> scenes);

    /**
     * 获取热门场景模式列表
     *
     * @return 热门场景模式列表
     */
    List<Object> getHotScenes();

    /**
     * 删除指定键的缓存
     *
     * @param key 缓存键
     */
    void delete(String key);

    /**
     * 删除匹配模式的缓存
     *
     * @param pattern 缓存键模式
     */
    void deleteByPattern(String pattern);
}