package com.xiangxun.service.impl;

import com.xiangxun.service.RedisCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Redis缓存服务实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class RedisCacheServiceImpl implements RedisCacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 缓存键前缀
    private static final String FRAGRANCE_HOT_SCORE_PREFIX = "fragrance:hot_score:";
    private static final String SCENE_HOT_SCORE_PREFIX = "scene:hot_score:";
    private static final String HOT_FRAGRANCES_KEY = "hot:fragrances";
    private static final String HOT_SCENES_KEY = "hot:scenes";

    // 缓存过期时间（小时）
    private static final long CACHE_EXPIRE_HOURS = 2;

    @Override
    public void cacheFragranceHotScore(Long fragranceId, Double hotScore) {
        String key = FRAGRANCE_HOT_SCORE_PREFIX + fragranceId;
        redisTemplate.opsForValue().set(key, hotScore, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    @Override
    public Double getFragranceHotScore(Long fragranceId) {
        String key = FRAGRANCE_HOT_SCORE_PREFIX + fragranceId;
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? Double.valueOf(value.toString()) : null;
    }

    @Override
    public Map<Long, Double> getFragranceHotScores(List<Long> fragranceIds) {
        List<String> keys = fragranceIds.stream()
                .map(id -> FRAGRANCE_HOT_SCORE_PREFIX + id)
                .collect(Collectors.toList());
        
        List<Object> values = redisTemplate.opsForValue().multiGet(keys);
        
        return fragranceIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            int index = fragranceIds.indexOf(id);
                            Object value = values.get(index);
                            return value != null ? Double.valueOf(value.toString()) : null;
                        }
                ));
    }

    @Override
    public void cacheSceneHotScore(Long sceneId, Double hotScore) {
        String key = SCENE_HOT_SCORE_PREFIX + sceneId;
        redisTemplate.opsForValue().set(key, hotScore, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    @Override
    public Double getSceneHotScore(Long sceneId) {
        String key = SCENE_HOT_SCORE_PREFIX + sceneId;
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? Double.valueOf(value.toString()) : null;
    }

    @Override
    public Map<Long, Double> getSceneHotScores(List<Long> sceneIds) {
        List<String> keys = sceneIds.stream()
                .map(id -> SCENE_HOT_SCORE_PREFIX + id)
                .collect(Collectors.toList());
        
        List<Object> values = redisTemplate.opsForValue().multiGet(keys);
        
        return sceneIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        id -> {
                            int index = sceneIds.indexOf(id);
                            Object value = values.get(index);
                            return value != null ? Double.valueOf(value.toString()) : null;
                        }
                ));
    }

    @Override
    public void cacheHotFragrances(List<Object> fragrances) {
        redisTemplate.opsForValue().set(HOT_FRAGRANCES_KEY, fragrances, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    @Override
    public List<Object> getHotFragrances() {
        return (List<Object>) redisTemplate.opsForValue().get(HOT_FRAGRANCES_KEY);
    }

    @Override
    public void cacheHotScenes(List<Object> scenes) {
        redisTemplate.opsForValue().set(HOT_SCENES_KEY, scenes, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    @Override
    public List<Object> getHotScenes() {
        return (List<Object>) redisTemplate.opsForValue().get(HOT_SCENES_KEY);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    @Override
    public void deleteByPattern(String pattern) {
        redisTemplate.delete(redisTemplate.keys(pattern));
    }
}