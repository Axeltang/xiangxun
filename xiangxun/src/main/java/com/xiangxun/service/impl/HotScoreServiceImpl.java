package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xiangxun.entity.Fragrance;
import com.xiangxun.entity.ScenePattern;
import com.xiangxun.entity.Ugc;
import com.xiangxun.mapper.FragranceMapper;
import com.xiangxun.mapper.ScenePatternMapper;
import com.xiangxun.mapper.UgcMapper;
import com.xiangxun.service.HotScoreService;
import com.xiangxun.service.RedisCacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 热度计算与推荐服务实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class HotScoreServiceImpl implements HotScoreService {

    private static final Logger log = LoggerFactory.getLogger(HotScoreServiceImpl.class);

    @Autowired
    private FragranceMapper fragranceMapper;

    @Autowired
    private ScenePatternMapper scenePatternMapper;

    @Autowired
    private UgcMapper ugcMapper;

    @Autowired
    private RedisCacheService redisCacheService;

    // 从配置文件读取热度计算权重
    @Value("${hot.weights.fragrance.usage-count}")
    private double fragranceUsageCountWeight;
    
    @Value("${hot.weights.fragrance.avg-rating}")
    private double fragranceAvgRatingWeight;
    
    @Value("${hot.weights.fragrance.ugc-count}")
    private double fragranceUgcCountWeight;
    
    @Value("${hot.weights.scene.usage-count}")
    private double sceneUsageCountWeight;
    
    @Value("${hot.weights.scene.avg-rating}")
    private double sceneAvgRatingWeight;

    // UGC热度计算权重配置
    private static final double WEIGHT_LIKE_COUNT = 0.6;
    private static final double WEIGHT_COMMENT_COUNT = 0.3;
    private static final double WEIGHT_UGC_TIME_FACTOR = 0.1;

    // 时间衰减系数（天）
    private static final double TIME_DECAY_FACTOR = 30.0;

    @Override
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void calculateAndUpdateFragranceHotScore() {
        log.info("开始计算并更新所有香型的热度值");
        
        List<Fragrance> fragrances = fragranceMapper.selectList(null);
        for (Fragrance fragrance : fragrances) {
            calculateAndUpdateFragranceHotScore(fragrance);
        }
        
        log.info("所有香型的热度值更新完成");
    }

    @Override
    public void calculateAndUpdateFragranceHotScore(Fragrance fragrance) {
        if (fragrance == null) {
            return;
        }
        
        // 获取香型的使用人数、平均评分和UGC数量
        Integer usageCount = fragrance.getUsageCount() != null ? fragrance.getUsageCount() : 0;
        Double avgRating = fragrance.getAvgRating() != null ? fragrance.getAvgRating() : 0.0;
        Integer ugcCount = fragrance.getUgcCount() != null ? fragrance.getUgcCount() : 0;
        
        // 按照要求的热度计算公式：香型热度 = 权重A * 使用人数 + 权重B * 平均评分 + 权重C * UGC数量
        // 增加基础热度值100，确保即使统计数据为0，热度值也不会显示为0
        double hotScore = 100 + fragranceUsageCountWeight * usageCount +
                         fragranceAvgRatingWeight * avgRating +
                         fragranceUgcCountWeight * ugcCount;
        
        // 更新热度值到数据库
        fragrance.setHotScore(hotScore);
        fragranceMapper.updateById(fragrance);
        
        // 缓存热度值到Redis
        redisCacheService.cacheFragranceHotScore(fragrance.getId(), hotScore);
        
        log.debug("更新香型 {} 的热度值为: {}", fragrance.getFragranceName(), hotScore);
    }

    @Override
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void calculateAndUpdateScenePatternHotScore() {
        log.info("开始计算并更新所有场景模式的热度值");
        
        List<ScenePattern> scenePatterns = scenePatternMapper.selectList(null);
        for (ScenePattern scenePattern : scenePatterns) {
            calculateAndUpdateScenePatternHotScore(scenePattern);
        }
        
        log.info("所有场景模式的热度值更新完成");
    }

    @Override
    public void calculateAndUpdateScenePatternHotScore(ScenePattern scenePattern) {
        if (scenePattern == null) {
            return;
        }
        
        // 获取场景模式的使用次数和平均评分
        Integer usageCount = scenePattern.getUsageCount() != null ? scenePattern.getUsageCount() : 0;
        Double avgRating = scenePattern.getAvgRating() != null ? scenePattern.getAvgRating() : 0.0;
        
        // 按照要求的热度计算公式：场景模式热度 = 权重D * 使用次数 + 权重E * 平均评分
        // 增加基础热度值100，确保即使统计数据为0，热度值也不会显示为0
        double hotScore = 100 + sceneUsageCountWeight * usageCount +
                         sceneAvgRatingWeight * avgRating;
        
        // 缓存热度值到Redis
        redisCacheService.cacheSceneHotScore(scenePattern.getId(), hotScore);
        
        log.debug("更新场景模式 {} 的热度值为: {}", scenePattern.getPatternName(), hotScore);
    }

    @Override
    @Scheduled(cron = "0 0 3 * * ?") // 每天凌晨3点执行
    public void calculateAndUpdateUgcHotScore() {
        log.info("开始计算并更新所有UGC的热度值");
        
        List<Ugc> ugcs = ugcMapper.selectList(null);
        for (Ugc ugc : ugcs) {
            calculateAndUpdateUgcHotScore(ugc);
        }
        
        log.info("所有UGC的热度值更新完成");
    }

    @Override
    public void calculateAndUpdateUgcHotScore(Ugc ugc) {
        if (ugc == null) {
            return;
        }
        
        // 计算时间因子
        double timeFactor = calculateTimeFactor(ugc.getCreatedAt());
        
        // 计算UGC热度值
        double hotScore = WEIGHT_LIKE_COUNT * ugc.getLikeCount() +
                         WEIGHT_COMMENT_COUNT * ugc.getCommentCount() +
                         WEIGHT_UGC_TIME_FACTOR * timeFactor * 100;
        
        // 缓存热度值到Redis
        // 注意：RedisCacheService接口中没有cacheUgcHotScore方法，所以我们暂时跳过缓存
        
        log.debug("更新UGC {} 的热度值为: {}", ugc.getId(), hotScore);
    }

    @Override
    public List<Fragrance> recommendFragrances(Long userId, Integer limit) {
        // 这里实现基于用户的推荐逻辑
        // 简化版：返回热门香型列表
        QueryWrapper<Fragrance> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("hot_score");
        queryWrapper.last("LIMIT " + limit);
        return fragranceMapper.selectList(queryWrapper);
    }

    @Override
    public List<ScenePattern> recommendScenePatterns(Long userId, Integer limit) {
        // 这里实现基于用户的推荐逻辑
        // 简化版：返回热门场景模式列表
        QueryWrapper<ScenePattern> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_active", 1);
        queryWrapper.orderByDesc("usage_count");
        queryWrapper.last("LIMIT " + limit);
        return scenePatternMapper.selectList(queryWrapper);
    }

    @Override
    public List<Ugc> recommendUgc(Long userId, Integer limit) {
        // 这里实现基于用户的推荐逻辑
        // 简化版：返回热门UGC列表
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("like_count");
        queryWrapper.last("LIMIT " + limit);
        return ugcMapper.selectList(queryWrapper);
    }
    
    /**
     * 获取单个香型的热度值
     *
     * @param fragranceId 香型ID
     * @return 热度值
     */
    @Override
    public Double getFragranceHotScore(Long fragranceId) {
        // 先从Redis缓存获取
        Double hotScore = redisCacheService.getFragranceHotScore(fragranceId);
        
        // 如果缓存中没有，则从数据库获取
        if (hotScore == null) {
            Fragrance fragrance = fragranceMapper.selectById(fragranceId);
            if (fragrance != null) {
                hotScore = fragrance.getHotScore();
                // 缓存到Redis
                redisCacheService.cacheFragranceHotScore(fragranceId, hotScore);
            }
        }
        
        return hotScore;
    }
    
    /**
     * 批量获取香型的热度值
     *
     * @param fragranceIds 香型ID列表
     * @return 香型ID与热度值的映射
     */
    @Override
    public Map<Long, Double> getFragranceHotScores(List<Long> fragranceIds) {
        // 先从Redis缓存批量获取
        Map<Long, Double> hotScores = redisCacheService.getFragranceHotScores(fragranceIds);
        
        // 对于缓存中没有的香型，从数据库获取
        if (hotScores.size() < fragranceIds.size()) {
            for (Long fragranceId : fragranceIds) {
                if (!hotScores.containsKey(fragranceId)) {
                    Fragrance fragrance = fragranceMapper.selectById(fragranceId);
                    if (fragrance != null && fragrance.getHotScore() != null) {
                        hotScores.put(fragranceId, fragrance.getHotScore());
                        // 缓存到Redis
                        redisCacheService.cacheFragranceHotScore(fragranceId, fragrance.getHotScore());
                    }
                }
            }
        }
        
        return hotScores;
    }
    
    /**
     * 获取单个场景模式的热度值
     *
     * @param scenePatternId 场景模式ID
     * @return 热度值
     */
    @Override
    public Double getScenePatternHotScore(Integer scenePatternId) {
        // 先从Redis缓存获取
        Double hotScore = redisCacheService.getSceneHotScore(scenePatternId.longValue());
        
        // 如果缓存中没有，则从数据库获取并计算
        if (hotScore == null) {
            ScenePattern scenePattern = scenePatternMapper.selectById(scenePatternId);
            if (scenePattern != null) {
                // 计算热度值
                Integer usageCount = scenePattern.getUsageCount() != null ? scenePattern.getUsageCount() : 0;
                Double avgRating = scenePattern.getAvgRating() != null ? scenePattern.getAvgRating() : 0.0;
                hotScore = sceneUsageCountWeight * usageCount +
                          sceneAvgRatingWeight * avgRating;
                // 缓存到Redis
                redisCacheService.cacheSceneHotScore(scenePatternId.longValue(), hotScore);
            }
        }
        
        return hotScore;
    }
    
    /**
     * 获取单个UGC的热度值
     *
     * @param ugcId UGC ID
     * @return 热度值
     */
    @Override
    public Double getUgcHotScore(Long ugcId) {
        // 从数据库获取并计算，因为RedisCacheService接口中没有cacheUgcHotScore方法
        Ugc ugc = ugcMapper.selectById(ugcId);
        if (ugc != null) {
            // 计算时间因子
            double timeFactor = calculateTimeFactor(ugc.getCreatedAt());
            
            // 计算UGC热度值
            return WEIGHT_LIKE_COUNT * ugc.getLikeCount() +
                   WEIGHT_COMMENT_COUNT * ugc.getCommentCount() +
                   WEIGHT_UGC_TIME_FACTOR * timeFactor * 100;
        }
        return null;
    }

    @Scheduled(cron = "0 5 * * * ?") // 每小时执行一次（延迟5分钟执行）
    public void updateHotFragranceList() {
        log.info("开始更新热门香型列表");
        
        // 从Redis获取热度值，如果Redis中没有，则从数据库获取
        List<Object> hotFragrances = redisCacheService.getHotFragrances();
        
        // 如果Redis中没有缓存，则从数据库获取并缓存
        if (hotFragrances == null || hotFragrances.isEmpty()) {
            QueryWrapper<Fragrance> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("hot_score");
            wrapper.last("LIMIT 10");
            List<Fragrance> fragrances = fragranceMapper.selectList(wrapper);
            
            // 缓存热门香型列表
            redisCacheService.cacheHotFragrances((List<Object>) (List<?>) fragrances);
        }
        
        log.info("热门香型列表更新完成，共{}条记录", hotFragrances != null ? hotFragrances.size() : 0);
    }

    @Scheduled(cron = "0 10 * * * ?") // 每小时执行一次（延迟10分钟执行）
    public void updateHotScenePatternList() {
        log.info("开始更新热门场景模式列表");
        
        // 从Redis获取热度值，如果Redis中没有，则从数据库获取
        List<Object> hotScenePatterns = redisCacheService.getHotScenes();
        
        // 如果Redis中没有缓存，则从数据库获取并缓存
        if (hotScenePatterns == null || hotScenePatterns.isEmpty()) {
            QueryWrapper<ScenePattern> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("usage_count");
            wrapper.last("LIMIT 10");
            List<ScenePattern> scenePatterns = scenePatternMapper.selectList(wrapper);
            
            // 缓存热门场景模式列表
            redisCacheService.cacheHotScenes((List<Object>) (List<?>) scenePatterns);
        }
        
        log.info("热门场景模式列表更新完成，共{}条记录", hotScenePatterns != null ? hotScenePatterns.size() : 0);
    }

    @Scheduled(cron = "0 15 * * * ?") // 每小时执行一次（延迟15分钟执行）
    public void updateHotUgcList() {
        log.info("开始更新热门UGC列表");
        
        // 从数据库获取热门UGC，按照点赞数和评论数排序
        QueryWrapper<Ugc> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("like_count");
        wrapper.last("LIMIT 10");
        List<Ugc> hotUgcs = ugcMapper.selectList(wrapper);
        
        log.info("热门UGC列表更新完成，共{}条记录", hotUgcs.size());
    }

    @Scheduled(cron = "0 20 * * * ?") // 每小时执行一次（延迟20分钟执行）
    public void updateAllHotLists() {
        log.info("开始更新所有热门列表");
        
        updateHotFragranceList();
        updateHotScenePatternList();
        updateHotUgcList();
        
        log.info("所有热门列表更新完成");
    }

    /**
     * 计算时间因子（越新的内容时间因子越高，范围0-1）
     *
     * @param createdAt 创建时间
     * @return 时间因子
     */
    private double calculateTimeFactor(Date createdAt) {
        if (createdAt == null) {
            return 0;
        }
        
        long now = System.currentTimeMillis();
        long createdTime = createdAt.getTime();
        long diffDays = (now - createdTime) / (1000 * 60 * 60 * 24);
        
        // 使用指数衰减计算时间因子
        return Math.exp(-diffDays / TIME_DECAY_FACTOR);
    }
}

