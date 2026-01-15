package com.xiangxun.ai;

import com.xiangxun.entity.ScenePattern;
import com.xiangxun.entity.UserBehaviorLog;
import com.xiangxun.mapper.ScenePatternMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import com.alibaba.fastjson.JSON;

/**
 * 智能学习引擎
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class SmartLearningEngine {
    private static final Logger log = LoggerFactory.getLogger(SmartLearningEngine.class);

    @Autowired
    private UserBehaviorAnalyzer userBehaviorAnalyzer;
    
    @Autowired
    private KMeansCluster kMeansCluster;
    
    @Autowired
    private ScenePatternMapper scenePatternMapper;

    /**
     * 分析用户行为模式并生成智能推荐
     *
     * @param userId 用户ID
     * @param logs 用户行为日志
     * @return 智能场景推荐列表
     */
    public List<ScenePattern> analyzeUserBehavior(Long userId, List<UserBehaviorLog> logs) {
        if (logs == null || logs.isEmpty()) {
            log.warn("用户 {} 没有行为日志，无法生成智能推荐", userId);
            return new ArrayList<>();
        }
        
        // 将用户行为日志转换为特征向量
        List<double[]> featureVectors = userBehaviorAnalyzer.convertToFeatureVectors(logs);
        
        // 执行K-means聚类，将用户行为分为3类
        int k = 3;
        List<List<double[]>> clusters = kMeansCluster.cluster(featureVectors, k);
        
        // 分析每个聚类，生成智能场景模式
        List<ScenePattern> smartPatterns = new ArrayList<>();
        
        for (int i = 0; i < clusters.size(); i++) {
            List<double[]> cluster = clusters.get(i);
            if (cluster.isEmpty()) {
                continue;
            }
            
            // 分析聚类特征
            Map<String, Object> patternParams = analyzeClusterFeatures(cluster);
            
            // 生成智能场景模式
            ScenePattern smartPattern = generateSmartPattern(userId, i, patternParams);
            smartPatterns.add(smartPattern);
        }
        
        return smartPatterns;
    }
    
    /**
     * 分析聚类特征
     *
     * @param cluster 聚类数据
     * @return 模式参数
     */
    private Map<String, Object> analyzeClusterFeatures(List<double[]> cluster) {
        Map<String, Object> params = new HashMap<>();
        
        // 计算平均小时和星期几
        double avgHour = 0;
        double avgWeekday = 0;
        Map<String, Integer> behaviorTypeCount = new HashMap<>();
        
        for (double[] vector : cluster) {
            avgHour += vector[0];
            avgWeekday += vector[1];
            
            // 统计行为类型
            int behaviorType = (int) vector[2];
            String behaviorTypeStr = decodeBehaviorType(behaviorType);
            behaviorTypeCount.put(behaviorTypeStr, behaviorTypeCount.getOrDefault(behaviorTypeStr, 0) + 1);
        }
        
        avgHour /= cluster.size();
        avgWeekday /= cluster.size();
        
        // 根据平均小时和星期几生成模式参数
        params.put("avgHour", Math.round(avgHour));
        params.put("avgWeekday", Math.round(avgWeekday));
        params.put("behaviorTypeCount", behaviorTypeCount);
        
        // 根据时间生成推荐参数
        if (avgHour >= 6 && avgHour < 12) {
            // 早晨模式
            params.put("power", true);
            params.put("pump1Intensity", 30);
            params.put("pump2Intensity", 20);
            params.put("lightColor", "#FFD700");
            params.put("lightBrightness", 80);
        } else if (avgHour >= 12 && avgHour < 18) {
            // 下午模式
            params.put("power", true);
            params.put("pump1Intensity", 20);
            params.put("pump2Intensity", 30);
            params.put("lightColor", "#87CEEB");
            params.put("lightBrightness", 60);
        } else if (avgHour >= 18 && avgHour < 22) {
            // 晚上模式
            params.put("power", true);
            params.put("pump1Intensity", 15);
            params.put("pump2Intensity", 15);
            params.put("lightColor", "#FF69B4");
            params.put("lightBrightness", 40);
        } else {
            // 深夜模式
            params.put("power", false);
            params.put("pump1Intensity", 0);
            params.put("pump2Intensity", 0);
            params.put("lightColor", "#000000");
            params.put("lightBrightness", 0);
        }
        
        return params;
    }
    
    /**
     * 将行为类型编码转换为字符串
     *
     * @param behaviorType 行为类型编码
     * @return 行为类型字符串
     */
    private String decodeBehaviorType(int behaviorType) {
        switch (behaviorType) {
            case 0:
                return "power_on";
            case 1:
                return "power_off";
            case 2:
                return "set_pump1";
            case 3:
                return "set_pump2";
            case 4:
                return "set_light";
            case 5:
                return "use_pattern";
            default:
                return "unknown";
        }
    }
    
    /**
     * 生成智能场景模式
     *
     * @param userId 用户ID
     * @param clusterIndex 聚类索引
     * @param params 模式参数
     * @return 智能场景模式
     */
    private ScenePattern generateSmartPattern(Long userId, int clusterIndex, Map<String, Object> params) {
        ScenePattern pattern = new ScenePattern();
        
        // 生成模式名称
        int avgHour = (int) params.get("avgHour");
        String patternName = "智能模式 " + (clusterIndex + 1);
        
        if (avgHour >= 6 && avgHour < 12) {
            patternName = "早晨智能模式 " + (clusterIndex + 1);
        } else if (avgHour >= 12 && avgHour < 18) {
            patternName = "下午智能模式 " + (clusterIndex + 1);
        } else if (avgHour >= 18 && avgHour < 22) {
            patternName = "晚上智能模式 " + (clusterIndex + 1);
        } else {
            patternName = "深夜智能模式 " + (clusterIndex + 1);
        }
        
        pattern.setPatternName(patternName);
        pattern.setPatternType("smart");
        pattern.setDescription("根据您的使用习惯生成的智能推荐模式");
        pattern.setParameters(params);
        pattern.setUsageCount(0);
        pattern.setAvgRating(0.0);
        pattern.setIsActive(1);
        
        // 保存到数据库
        scenePatternMapper.insert(pattern);
        
        return pattern;
    }
}
