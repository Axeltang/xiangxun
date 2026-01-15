package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiangxun.entity.DeviceCommand;
import com.xiangxun.entity.ScenePattern;
import com.xiangxun.mapper.ScenePatternMapper;
import com.xiangxun.service.DeviceService;
import com.xiangxun.service.ScenePatternService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 场景模式Service实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class ScenePatternServiceImpl extends ServiceImpl<ScenePatternMapper, ScenePattern> implements ScenePatternService {

    private static final Logger log = LoggerFactory.getLogger(ScenePatternServiceImpl.class);
    
    @Autowired
    private DeviceService deviceService;
    
    @Autowired
    private ScenePatternMapper scenePatternMapper;
    
    @Override
    public List<ScenePattern> getAllScenePatterns() {
        QueryWrapper<ScenePattern> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_active", 1);
        queryWrapper.orderByDesc("created_at");
        
        // 查询结果
        List<ScenePattern> scenePatterns = baseMapper.selectList(queryWrapper);
        
        // 手动处理parameters字段的JSON转换
        for (ScenePattern pattern : scenePatterns) {
            if (pattern.getParameters() == null) {
                try {
                    // 从数据库直接查询原始JSON字符串
                    Map<String, Object> dbResult = scenePatternMapper.selectParametersById(pattern.getId());
                    if (dbResult != null && dbResult.containsKey("parameters")) {
                        String jsonStr = (String) dbResult.get("parameters");
                        if (jsonStr != null && !jsonStr.trim().isEmpty()) {
                            Map<String, Object> params = JSONObject.parseObject(jsonStr, Map.class);
                            pattern.setParameters(params);
                        }
                    }
                } catch (Exception e) {
                    log.error("处理场景参数JSON转换失败: scenePatternId=" + pattern.getId() + ", error=" + e.getMessage());
                }
            }
        }
        
        return scenePatterns;
    }
    
    @Override
    public ScenePattern getScenePatternById(Long id) {
        return baseMapper.selectById(id);
    }
    
    @Override
    public List<ScenePattern> getScenePatternsByType(String patternType) {
        QueryWrapper<ScenePattern> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("pattern_type", patternType);
        queryWrapper.eq("is_active", 1);
        queryWrapper.orderByDesc("created_at");
        
        // 查询结果
        List<ScenePattern> scenePatterns = baseMapper.selectList(queryWrapper);
        
        // 手动处理parameters字段的JSON转换
        for (ScenePattern pattern : scenePatterns) {
            if (pattern.getParameters() == null) {
                try {
                    // 从数据库直接查询原始JSON字符串
                    Map<String, Object> dbResult = scenePatternMapper.selectParametersById(pattern.getId());
                    if (dbResult != null && dbResult.containsKey("parameters")) {
                        String jsonStr = (String) dbResult.get("parameters");
                        if (jsonStr != null && !jsonStr.trim().isEmpty()) {
                            Map<String, Object> params = JSONObject.parseObject(jsonStr, Map.class);
                            pattern.setParameters(params);
                        }
                    }
                } catch (Exception e) {
                    log.error("处理场景参数JSON转换失败: scenePatternId=" + pattern.getId() + ", error=" + e.getMessage());
                }
            }
        }
        
        return scenePatterns;
    }
    
    @Override
    @Transactional
    public boolean updateUsageCount(Long scenePatternId) {
        ScenePattern scenePattern = baseMapper.selectById(scenePatternId);
        if (scenePattern != null) {
            scenePattern.setUsageCount(scenePattern.getUsageCount() + 1);
            return baseMapper.updateById(scenePattern) > 0;
        }
        return false;
    }
    
    @Override
    @Transactional
    public boolean applyScenePattern(Long deviceId, Long scenePatternId) {
        try {
            // 获取场景模式详情，使用场景预定义的参数
            ScenePattern scenePattern = this.getById(scenePatternId);
            if (scenePattern == null) {
                log.error("场景模式不存在: scenePatternId=" + scenePatternId);
                return false;
            }
            
            // 获取场景参数
            Map<String, Object> params = scenePattern.getParameters() != null 
                ? scenePattern.getParameters() 
                : new HashMap<>();
            
            // 调用重载方法，使用场景模式预定义的参数
            return applyScenePattern(deviceId, scenePatternId, params);
        } catch (Exception e) {
            log.error("应用场景模式时发生异常: deviceId=" + deviceId + ", scenePatternId=" + scenePatternId + ", error=" + e.getMessage());
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean applyScenePattern(Long deviceId, Long scenePatternId, Map<String, Object> customParams) {
        try {
            log.info("开始应用场景模式(自定义参数): deviceId=" + deviceId + ", scenePatternId=" + scenePatternId);
            
            // 获取场景模式详情
            ScenePattern scenePattern = this.getById(scenePatternId);
            if (scenePattern == null) {
                log.error("场景模式不存在: scenePatternId=" + scenePatternId);
                return false;
            }
            
            // 构建设备控制指令，使用自定义参数
            DeviceCommand command = new DeviceCommand();
            command.setCommandType("SET_SCENE_PATTERN");
            command.setCommandContent(JSONObject.toJSONString(customParams));
            
            // 发送设备控制指令
            boolean result = deviceService.sendCommand(deviceId, command);
            if (!result) {
                log.error("发送设备控制指令失败: deviceId=" + deviceId + ", commandType=" + command.getCommandType());
                return false;
            }
            
            // 更新场景模式使用次数
            boolean updateResult = this.updateUsageCount(scenePatternId);
            if (!updateResult) {
                log.warn("更新场景模式使用次数失败: scenePatternId=" + scenePatternId);
            }
            
            log.info("应用场景模式(自定义参数)成功: deviceId=" + deviceId + ", scenePatternId=" + scenePatternId);
            return true;
        } catch (Exception e) {
            log.error("应用场景模式(自定义参数)时发生异常: deviceId=" + deviceId + ", scenePatternId=" + scenePatternId + ", error=" + e.getMessage());
            return false;
        }
    }
}