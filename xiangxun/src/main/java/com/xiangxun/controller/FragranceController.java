package com.xiangxun.controller;

import com.xiangxun.entity.Device;
import com.xiangxun.entity.DeviceCommand;
import com.xiangxun.entity.Fragrance;
import com.xiangxun.entity.FragranceEvaluation;
import com.xiangxun.service.DeviceService;
import com.xiangxun.service.FragranceService;
import com.xiangxun.service.HotScoreService;
import com.xiangxun.utils.JwtUtils;
import com.alibaba.fastjson.JSON;
// import io.swagger.annotations.Api;
// import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 香型控制器
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@RestController
@RequestMapping("/fragrance")
// @Api(tags = "香型管理")
public class FragranceController {

    @Autowired
    private FragranceService fragranceService;

    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private DeviceService deviceService;
    
    @Autowired
    private HotScoreService hotScoreService;

    // 此方法已合并到带参数的getAllFragrances方法中


    @GetMapping("/{id}")
    // @ApiOperation("获取香型详情")
    public ResponseEntity<?> getFragranceById(@PathVariable Long id) {
        Fragrance fragrance = fragranceService.getFragranceById(id);
        if (fragrance == null) {
            return ResponseEntity.notFound().build();
        }
        // 返回统一响应格式
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", fragrance);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/detail/{id}")
    // @ApiOperation("获取香型详情 - 兼容前端接口")
    public ResponseEntity<?> getFragranceDetail(@PathVariable Long id) {
        Fragrance fragrance = fragranceService.getFragranceById(id);
        if (fragrance == null) {
            return ResponseEntity.notFound().build();
        }
        // 返回统一响应格式
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", fragrance);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/evaluation")
    // @ApiOperation("添加香型评价")
    public ResponseEntity<?> addEvaluation(@PathVariable Long id, @RequestBody FragranceEvaluation evaluation, HttpServletRequest request) {
        evaluation.setFragranceId(id);
        // 从JWT获取用户ID
        Long userId = jwtUtils.getUserIdFromRequest(request);
        evaluation.setUserId(userId);
        
        boolean result = fragranceService.addEvaluation(evaluation);
        if (result) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }
    
    @PostMapping("/evaluate")
    // @ApiOperation("添加香型评价 - 兼容前端接口")
    public ResponseEntity<?> evaluate(@RequestBody FragranceEvaluation evaluation, HttpServletRequest request) {
        // 从JWT获取用户ID
        Long userId = jwtUtils.getUserIdFromRequest(request);
        evaluation.setUserId(userId);
        
        boolean result = fragranceService.addEvaluation(evaluation);
        if (result) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/{id}/evaluations")
    // @ApiOperation("获取香型评价列表")
    public ResponseEntity<?> getEvaluationsByFragranceId(@PathVariable Long id) {
        List<FragranceEvaluation> evaluations = fragranceService.getEvaluationsByFragranceId(id);
        return ResponseEntity.ok(evaluations);
    }

    @GetMapping
    // @ApiOperation("获取香型列表，支持按分类、热度、香调过滤和排序")
    public ResponseEntity<?> getAllFragrances(@RequestParam(required = false) String sort, 
                                            @RequestParam(defaultValue = "10") Integer limit, 
                                            @RequestParam(required = false) String category) {
        // 兼容前端list接口
        return getAllFragrancesList(sort, limit, category);
    }
    
    @GetMapping("/list")
    // @ApiOperation("获取香型列表，支持按分类、热度、香调过滤和排序")
    public ResponseEntity<?> getAllFragrancesList(@RequestParam(required = false) String sort, 
                                            @RequestParam(defaultValue = "10") Integer limit, 
                                            @RequestParam(required = false) String category) {
        List<Fragrance> fragrances;
        
        // 如果提供了分类参数，优先按分类过滤
        if (category != null && !category.isEmpty()) {
            fragrances = fragranceService.getFragrancesByCategory(category);
        } else {
            // 增加排序支持
            if (sort != null && sort.equals("hot")) {
                fragrances = fragranceService.getHotFragrances(limit);
            } else if ("scent".equals(sort)) {
                // 处理香调排序（按香型名称字母顺序）
                List<Fragrance> allFragrances = fragranceService.getAllFragrances();
                // 按香型名称排序
                allFragrances.sort(Comparator.comparing(Fragrance::getFragranceName));
                // 应用limit限制
                if (limit != null && limit > 0) {
                    fragrances = allFragrances.stream().limit(limit).collect(Collectors.toList());
                } else {
                    fragrances = allFragrances;
                }
            } else {
                // 其他排序方式或默认排序
                fragrances = fragranceService.list();
                if (limit != null) {
                    fragrances = fragrances.subList(0, Math.min(limit, fragrances.size()));
                }
            }
        }
        
        // 如果按分类过滤后再需要应用limit
        if (category != null && !category.isEmpty() && limit != null && limit > 0) {
            fragrances = fragrances.stream().limit(limit).collect(Collectors.toList());
        }
        
        // 返回统一响应格式
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", fragrances);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hot")
    // @ApiOperation("获取热门香型列表")
    public ResponseEntity<?> getHotFragrances(@RequestParam(defaultValue = "10") Integer limit) {
        List<Fragrance> hotFragrances = fragranceService.getHotFragrances(limit);
        // 返回统一响应格式
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", hotFragrances);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/usage")
    // @ApiOperation("更新香型使用次数")
    public ResponseEntity<?> updateUsageCount(@PathVariable Long id) {
        boolean success = fragranceService.updateUsageCount(id);
        return success ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }
    
    @GetMapping("/recommend")
    // @ApiOperation("获取推荐香型列表")
    public ResponseEntity<?> getRecommendFragrances() {
        try {
            List<Fragrance> fragrances = fragranceService.getRecommendFragrances();
            // 返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 0);
            response.put("data", fragrances);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            // 异常情况也返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 1);
            response.put("message", "获取推荐香型失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/rank")
    // @ApiOperation("获取热门香型榜")
    public ResponseEntity<?> getFragranceRank(@RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Fragrance> fragrances = fragranceService.getHotFragrances(limit);
            
            // 转换为前端期望的格式，包含id、name、image、popularity字段
            List<java.util.Map<String, Object>> rankList = fragrances.stream().map(fragrance -> {
                java.util.Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", fragrance.getId());
                map.put("name", fragrance.getFragranceName());
                // 优先使用imageUrl，如果为空则使用backgroundImage
                String imageUrl = fragrance.getImageUrl();
                if (imageUrl == null || imageUrl.isEmpty()) {
                    imageUrl = fragrance.getBackgroundImage();
                }
                map.put("image", imageUrl);
                map.put("popularity", fragrance.getHotScore() != null ? fragrance.getHotScore() : 100);
                return map;
            }).collect(java.util.stream.Collectors.toList());
            
            // 返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 0);
            response.put("data", rankList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            // 异常情况也返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 1);
            response.put("message", "获取热门香型榜失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/featured")
    // @ApiOperation("获取精选香型列表")
    public ResponseEntity<?> getFeaturedFragrances(@RequestParam(defaultValue = "3") Integer limit,
                                                  @RequestParam(required = false) Boolean includeCommunityData) {
        try {
            // 获取热门香型作为精选香型
            List<Fragrance> fragrances = fragranceService.getHotFragrances(limit);
            
            // 转换为前端期望的格式
            List<java.util.Map<String, Object>> featuredList = fragrances.stream().map(fragrance -> {
                java.util.Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", fragrance.getId());
                map.put("name", fragrance.getFragranceName());
                map.put("description", fragrance.getDescription());
                // 优先使用imageUrl，如果为空则使用backgroundImage
                String imageUrl = fragrance.getImageUrl();
                if (imageUrl == null || imageUrl.isEmpty()) {
                    imageUrl = fragrance.getBackgroundImage();
                }
                map.put("image", imageUrl);
                map.put("popularity", fragrance.getHotScore() != null ? fragrance.getHotScore() : 100);
                
                // 如果需要包含社区数据，添加模拟的社区数据
                if (includeCommunityData != null && includeCommunityData) {
                    // 模拟社区数据
                    java.util.Map<String, Object> communityData = new java.util.HashMap<>();
                    communityData.put("communityPosts", 12 + (int)(Math.random() * 20)); // 随机帖子数
                    communityData.put("communityRating", 4.2 + Math.random() * 0.8); // 4.2-5.0的评分
                    communityData.put("topComment", "这款香型非常舒适，适合放松心情");
                    
                    // 模拟相关话题
                    List<String> topics = java.util.Arrays.asList("助眠", "放松", "减压", "舒适");
                    communityData.put("relatedTopics", topics);
                    
                    map.put("communityData", communityData);
                }
                
                return map;
            }).collect(java.util.stream.Collectors.toList());
            
            // 返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 200); // 前端期望的是200而不是0
            response.put("data", featuredList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            // 异常情况也返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 1);
            response.put("message", "获取精选香型失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/apply-all")
    // @ApiOperation("将香型应用到所有设备")
    public ResponseEntity<?> applyToAllDevices(HttpServletRequest request, @RequestBody ApplyAllRequest applyAllRequest) {
        try {
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // 解析token获取用户ID
            Long userId = jwtUtils.getUserIdFromToken(token);
            
            // 获取用户的所有设备
            List<Device> devices = deviceService.getDevicesByUserId(userId);
            
            if (devices.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("code", 1);
                response.put("message", "没有可应用的设备");
                return ResponseEntity.ok(response);
            }
            
            int successCount = 0;
            int failureCount = 0;
            
            // 为每个设备生成命令
            for (Device device : devices) {
                DeviceCommand command = new DeviceCommand();
                command.setCommandType("setFragrance");
                
                // 创建命令内容Map
                Map<String, Object> commandContent = new HashMap<>();
                commandContent.put("power", true);
                
                // 根据香型ID设置对应的泵强度
                // 这里需要根据实际业务逻辑来设置，比如根据香型ID确定使用哪个泵和强度
                commandContent.put("pump1Intensity", 50); // 默认值，需要根据实际情况调整
                commandContent.put("pump2Intensity", 0);
                
                // 将命令内容转换为JSON字符串并设置到命令中
                command.setCommandContent(JSON.toJSONString(commandContent));
                
                // 发送命令到设备
                boolean result = deviceService.sendCommand(device.getId(), command);
                if (result) {
                    successCount++;
                } else {
                    failureCount++;
                }
            }
            
            // 更新香型使用次数
            fragranceService.updateUsageCount(applyAllRequest.getFragranceId());
            
            // 根据发送结果返回不同的响应
            Map<String, Object> response = new HashMap<>();
            if (failureCount == 0) {
                // 全部成功
                response.put("code", 0);
                response.put("message", "已成功应用到所有设备");
            } else if (successCount == 0) {
                // 全部失败
                response.put("code", 1);
                response.put("message", "应用失败，MQTT服务未连接或设备离线");
            } else {
                // 部分成功
                response.put("code", 2);
                response.put("message", String.format("部分应用成功：成功%d台，失败%d台", successCount, failureCount));
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "应用到所有设备失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @PostMapping("/calculate-hot-score")
    // @ApiOperation("手动计算并更新所有香型的热度值")
    public ResponseEntity<?> calculateHotScore() {
        try {
            hotScoreService.calculateAndUpdateFragranceHotScore();
            return ResponseEntity.ok().body("热度值计算完成");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("热度值计算失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/{id}/hot-score")
    // @ApiOperation("获取香型的热度值")
    public ResponseEntity<?> getFragranceHotScore(@PathVariable Long id) {
        try {
            Double hotScore = hotScoreService.getFragranceHotScore(id);
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("data", hotScore);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "获取热度值失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    @GetMapping("/hot-scores")
    // @ApiOperation("批量获取香型的热度值")
    public ResponseEntity<?> getFragranceHotScores(@RequestParam List<Long> ids) {
        try {
            Map<Long, Double> hotScores = hotScoreService.getFragranceHotScores(ids);
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("data", hotScores);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "批量获取热度值失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    // 内部类，用于应用到所有设备请求
    static class ApplyAllRequest {
        private Long fragranceId;
        
        public Long getFragranceId() {
            return fragranceId;
        }
        
        public void setFragranceId(Long fragranceId) {
            this.fragranceId = fragranceId;
        }
    }
}