package com.xiangxun.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiangxun.entity.ScenePattern;

import java.util.List;
import java.util.Map;

/**
 * 场景模式Service接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface ScenePatternService extends IService<ScenePattern> {
    
    /**
     * 获取所有场景模式列表
     *
     * @return 场景模式列表
     */
    List<ScenePattern> getAllScenePatterns();
    
    /**
     * 根据ID获取场景模式详情
     *
     * @param id 场景模式ID
     * @return 场景模式详情
     */
    ScenePattern getScenePatternById(Long id);
    
    /**
     * 根据类型获取场景模式列表
     *
     * @param patternType 模式类型：official-官方场景，smart-智能推荐
     * @return 场景模式列表
     */
    List<ScenePattern> getScenePatternsByType(String patternType);
    
    /**
     * 更新场景模式使用次数
     *
     * @param scenePatternId 场景模式ID
     * @return 更新结果
     */
    boolean updateUsageCount(Long scenePatternId);
    
    /**
     * 应用场景模式
     *
     * @param deviceId 设备ID
     * @param scenePatternId 场景模式ID
     * @return 应用结果
     */
    boolean applyScenePattern(Long deviceId, Long scenePatternId);
    
    /**
     * 应用场景模式（支持自定义参数）
     *
     * @param deviceId 设备ID
     * @param scenePatternId 场景模式ID
     * @param customParams 自定义参数
     * @return 应用结果
     */
    boolean applyScenePattern(Long deviceId, Long scenePatternId, Map<String, Object> customParams);
}