package com.xiangxun.controller;

import com.xiangxun.entity.Ugc;
import com.xiangxun.entity.UgcComment;
import com.xiangxun.service.UgcService;
import com.xiangxun.service.HotScoreService;
import com.xiangxun.utils.JwtUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
// import io.swagger.annotations.Api;
// import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户生成内容(UGC)控制器
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@RestController
@RequestMapping("/ugc")
// @Api(tags = "UGC管理")
public class UgcController {

    @Autowired
    private UgcService ugcService;

    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private HotScoreService hotScoreService;

    @PostMapping
    // @ApiOperation("发布UGC内容")
    public ResponseEntity<?> publishUgc(@RequestBody Ugc ugc, HttpServletRequest request) {
        // 从JWT获取用户ID
        Long userId = jwtUtils.getUserIdFromRequest(request);
        ugc.setUserId(userId);
        
        boolean result = ugcService.publishUgc(ugc);
        if (result) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("message", "发布成功");
            return ResponseEntity.ok(response);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("code", 1);
        response.put("message", "发布失败");
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/{id}")
    // @ApiOperation("获取UGC详情")
    public ResponseEntity<?> getUgcById(@PathVariable Long id, HttpServletRequest request) {
        Ugc ugc = ugcService.getUgcById(id);
        if (ugc == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "内容不存在");
            return ResponseEntity.ok(response);
        }
        
        // 检查当前用户是否已点赞
        Long userId = jwtUtils.getUserIdFromRequest(request);
        boolean isLiked = ugcService.checkUserLike(id, userId);
        ugc.setIsLiked(isLiked);
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", ugc);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/fragrance/{fragranceId}")
    // @ApiOperation("获取香型相关的UGC列表")
    public ResponseEntity<?> getUgcByFragranceId(@PathVariable Long fragranceId) {
        List<Ugc> ugcs = ugcService.getUgcByFragranceId(fragranceId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", ugcs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/scene/{sceneId}")
    // @ApiOperation("获取场景相关的UGC列表")
    public ResponseEntity<?> getUgcBySceneId(@PathVariable Long sceneId) {
        List<Ugc> ugcs = ugcService.getUgcBySceneId(sceneId);
        return ResponseEntity.ok(ugcs);
    }

    @GetMapping("/user")
    // @ApiOperation("获取用户发布的UGC列表")
    public ResponseEntity<?> getUgcByUserId(HttpServletRequest request) {
        // 从JWT获取用户ID
        Long userId = jwtUtils.getUserIdFromRequest(request);
        List<Ugc> ugcs = ugcService.getUgcByUserId(userId);
        return ResponseEntity.ok(ugcs);
    }

    @PostMapping("/{id}/like")
    // @ApiOperation("点赞/取消点赞UGC")
    public ResponseEntity<?> toggleLike(@PathVariable Long id, HttpServletRequest request) {
        // 这里需要实现点赞/取消点赞的逻辑
        // 暂时使用旧的likeUgc方法
        boolean result = ugcService.likeUgc(id);
        
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 0);
            response.put("message", "操作成功");
        } else {
            response.put("code", 1);
            response.put("message", "操作失败");
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping
    // @ApiOperation("获取UGC信息流，支持分页和分类筛选")
    public ResponseEntity<?> getUgcFeed(@RequestParam(defaultValue = "1") Integer page, 
                                       @RequestParam(defaultValue = "10") Integer size, 
                                       @RequestParam(required = false) String category) {
        List<Ugc> ugcs;
        if (category != null && !category.isEmpty()) {
            ugcs = ugcService.getUgcByCategory(category, page, size);
        } else {
            ugcs = ugcService.getUgcFeed(page, size, null);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", ugcs);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hot")
    // @ApiOperation("获取热门UGC列表")
    public ResponseEntity<?> getHotUgc(@RequestParam(defaultValue = "10") Integer limit) {
        List<Ugc> ugcs = ugcService.getHotUgc(limit);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", ugcs);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/comments")
    // @ApiOperation("发布评论")
    public ResponseEntity<?> publishComment(@PathVariable Long id, @RequestBody UgcComment comment, HttpServletRequest request) {
        // 从JWT获取用户ID
        Long userId = jwtUtils.getUserIdFromRequest(request);
        comment.setUserId(userId);
        comment.setTargetId(id);
        
        boolean result = ugcService.publishComment(comment);
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 0);
            response.put("message", "评论成功");
        } else {
            response.put("code", 1);
            response.put("message", "评论失败");
        }
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/comments")
    // @ApiOperation("获取UGC的评论列表")
    public ResponseEntity<?> getCommentsByUgcId(@PathVariable Long id, 
                                               @RequestParam(defaultValue = "1") Integer page, 
                                               @RequestParam(defaultValue = "20") Integer size) {
        Map<String, Object> response = new HashMap<>();
        try {
            IPage<UgcComment> commentsPage = ugcService.getCommentsByUgcId(id, page, size);
            response.put("code", 0);
            response.put("data", commentsPage);
        } catch (Exception e) {
            response.put("code", 1);
            response.put("message", "获取评论失败");
        }
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/share")
    // @ApiOperation("分享UGC")
    public ResponseEntity<?> shareUgc(@PathVariable Long id) {
        boolean result = ugcService.shareUgc(id);
        Map<String, Object> response = new HashMap<>();
        if (result) {
            response.put("code", 0);
            response.put("message", "分享成功");
        } else {
            response.put("code", 1);
            response.put("message", "分享失败");
        }
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取单个UGC的热度值
     * @param id UGC ID
     * @return 热度值
     */
    @GetMapping("/{id}/hot-score")
    // @ApiOperation("获取UGC热度值")
    public ResponseEntity<?> getUgcHotScore(@PathVariable Long id) {
        try {
            Ugc ugc = ugcService.getUgcById(id);
            if (ugc == null) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 1);
                errorResponse.put("message", "UGC内容不存在");
                return ResponseEntity.status(404).body(errorResponse);
            }
            
            // 获取热度值
            Double hotScore = hotScoreService.getUgcHotScore(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("data", Map.of(
                "id", id,
                "content", ugc.getContent().length() > 50 ? ugc.getContent().substring(0, 50) + "..." : ugc.getContent(),
                "hotScore", hotScore != null ? hotScore : 0.0
            ));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 1);
            errorResponse.put("message", "获取UGC热度值失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    /**
     * 批量获取多个UGC的热度值
     * @param ids UGC ID列表，逗号分隔
     * @return 热度值列表
     */
    @GetMapping("/hot-scores")
    // @ApiOperation("批量获取UGC热度值")
    public ResponseEntity<?> getUgcHotScores(@RequestParam String ids) {
        try {
            String[] idArray = ids.split(",");
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("data", new java.util.ArrayList<>());
            
            for (String idStr : idArray) {
                try {
                    Long id = Long.parseLong(idStr.trim());
                    Ugc ugc = ugcService.getUgcById(id);
                    if (ugc != null) {
                        Double hotScore = hotScoreService.getUgcHotScore(id);
                        Map<String, Object> ugcData = new HashMap<>();
                        ugcData.put("id", id);
                        ugcData.put("content", ugc.getContent().length() > 50 ? ugc.getContent().substring(0, 50) + "..." : ugc.getContent());
                        ugcData.put("hotScore", hotScore != null ? hotScore : 0.0);
                        ((java.util.List<Map<String, Object>>) response.get("data")).add(ugcData);
                    }
                } catch (NumberFormatException e) {
                    // 跳过无效的ID
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 1);
            errorResponse.put("message", "批量获取UGC热度值失败: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}