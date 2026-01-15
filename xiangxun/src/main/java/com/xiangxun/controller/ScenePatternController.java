package com.xiangxun.controller;

import com.xiangxun.ai.SmartLearningEngine;
import com.xiangxun.entity.ScenePattern;
import com.xiangxun.entity.UserBehaviorLog;
import com.xiangxun.service.ScenePatternService;
import com.xiangxun.service.UserBehaviorService;
import com.xiangxun.service.HotScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 场景模式控制器
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@RestController
@RequestMapping("/scene")
public class ScenePatternController {

    @Autowired
    private ScenePatternService scenePatternService;
    
    @Autowired
    private SmartLearningEngine smartLearningEngine;
    
    @Autowired
    private UserBehaviorService userBehaviorService;
    
    @Autowired
    private HotScoreService hotScoreService;

    @GetMapping("/list")
    // @ApiOperation("获取场景模式列表")
    public ResponseEntity<?> getScenePatterns(@RequestParam(required = false) String type) {
        List<ScenePattern> scenePatterns;
        if (type != null && (type.equals("official") || type.equals("smart"))) {
            scenePatterns = scenePatternService.getScenePatternsByType(type);
        } else {
            scenePatterns = scenePatternService.getAllScenePatterns();
        }
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", scenePatterns);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    // @ApiOperation("获取场景模式详情")
    public ResponseEntity<?> getScenePatternById(@PathVariable Long id) {
        ScenePattern scenePattern = scenePatternService.getScenePatternById(id);
        Map<String, Object> response = new HashMap<>();
        if (scenePattern == null) {
            response.put("code", 404);
            response.put("message", "场景模式不存在");
            return ResponseEntity.ok(response);
        }
        response.put("code", 0);
        response.put("data", scenePattern);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/apply")
    // @ApiOperation("应用场景模式")
    public ResponseEntity<?> applyScenePattern(@RequestBody Map<String, Object> requestBody) {
        Long deviceId = Long.valueOf(requestBody.get("deviceId").toString());
        Long scenePatternId = Long.valueOf(requestBody.get("sceneId").toString());
        
        // 获取前端发送的参数
        Map<String, Object> params = (Map<String, Object>) requestBody.getOrDefault("params", new HashMap<>());
        
        boolean result = scenePatternService.applyScenePattern(deviceId, scenePatternId, params);
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 0);
            response.put("message", "应用成功");
            // 返回实际应用的参数（可能是前端自定义的参数）
            response.put("data", params);
        } else {
            response.put("code", 500);
            response.put("message", "应用失败");
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/official")
    // @ApiOperation("获取官方场景模式列表")
    public ResponseEntity<?> getOfficialScenePatterns() {
        List<ScenePattern> scenePatterns = scenePatternService.getScenePatternsByType("official");
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", scenePatterns);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/smart")
    // @ApiOperation("获取智能推荐场景模式列表")
    public ResponseEntity<?> getSmartScenePatterns() {
        List<ScenePattern> scenePatterns = scenePatternService.getScenePatternsByType("smart");
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", scenePatterns);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/custom")
    // @ApiOperation("获取自定义场景模式列表")
    public ResponseEntity<?> getCustomScenePatterns() {
        List<ScenePattern> scenePatterns = scenePatternService.getScenePatternsByType("custom");
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", scenePatterns);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/smart/generate")
    // @ApiOperation("生成智能推荐场景模式")
    public ResponseEntity<?> generateSmartScenePatterns(@RequestBody Map<String, Object> requestBody) {
        Long userId = Long.valueOf(requestBody.get("userId").toString());
        
        // 获取用户行为日志
        List<UserBehaviorLog> userBehaviorLogs = userBehaviorService.getRecentLogsByUserId(userId, 30);
        
        // 生成智能推荐场景
        List<ScenePattern> smartPatterns = smartLearningEngine.analyzeUserBehavior(userId, userBehaviorLogs);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", smartPatterns);
        response.put("message", "智能推荐场景生成成功");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/rank")
    // @ApiOperation("获取热门场景榜")
    public ResponseEntity<?> getSceneRank(@RequestParam(defaultValue = "10") Integer limit) {
        List<ScenePattern> scenePatterns = scenePatternService.getAllScenePatterns();
        
        // 按使用次数排序，取前limit个
        scenePatterns.sort((a, b) -> {
            Integer usageCountA = a.getUsageCount() != null ? a.getUsageCount() : 0;
            Integer usageCountB = b.getUsageCount() != null ? b.getUsageCount() : 0;
            return usageCountB.compareTo(usageCountA);
        });
        
        if (scenePatterns.size() > limit) {
            scenePatterns = scenePatterns.subList(0, limit);
        }
        
        // 转换为前端期望的格式，包含id、name、image、popularity字段
        List<Map<String, Object>> rankList = scenePatterns.stream().map(scene -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", scene.getId());
            map.put("name", scene.getPatternName());
            map.put("image", scene.getBackgroundImage());
            map.put("popularity", scene.getUsageCount() != null ? scene.getUsageCount() : 0);
            return map;
        }).collect(java.util.stream.Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", rankList);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取单个场景模式的热度值
     * @param id 场景模式ID
     * @return 热度值
     */
    @GetMapping("/{id}/hot-score")
    public ResponseEntity<?> getScenePatternHotScore(@PathVariable Integer id) {
        try {
            ScenePattern scenePattern = scenePatternService.getById(id);
            if (scenePattern == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", "场景模式不存在");
                return ResponseEntity.status(404).body(errorResponse);
            }
            
            // 获取热度值
            Double hotScore = hotScoreService.getScenePatternHotScore(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", Map.of(
                "id", id,
                "patternName", scenePattern.getPatternName(),
                "hotScore", hotScore != null ? hotScore : 0.0
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "获取场景模式热度值失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    /**
     * 批量获取多个场景模式的热度值
     * @param ids 场景模式ID列表，逗号分隔
     * @return 热度值列表
     */
    @GetMapping("/hot-scores")
    public ResponseEntity<?> getScenePatternHotScores(@RequestParam String ids) {
        try {
            String[] idArray = ids.split(",");
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", new java.util.ArrayList<>());
            
            for (String idStr : idArray) {
                try {
                    Integer id = Integer.parseInt(idStr.trim());
                    ScenePattern scenePattern = scenePatternService.getById(id);
                    if (scenePattern != null) {
                        Double hotScore = hotScoreService.getScenePatternHotScore(id);
                        Map<String, Object> sceneData = new HashMap<>();
                        sceneData.put("id", id);
                        sceneData.put("patternName", scenePattern.getPatternName());
                        sceneData.put("hotScore", hotScore != null ? hotScore : 0.0);
                        ((java.util.List<Map<String, Object>>) response.get("data")).add(sceneData);
                    }
                } catch (NumberFormatException e) {
                    // 跳过无效的ID
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "批量获取场景模式热度值失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
