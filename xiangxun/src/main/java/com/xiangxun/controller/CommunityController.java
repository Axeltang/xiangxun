package com.xiangxun.controller;

import com.xiangxun.entity.Comment;
import com.xiangxun.entity.CommunityBanner;
import com.xiangxun.entity.CommunityPost;
import com.xiangxun.service.CommentService;
import com.xiangxun.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 社区控制器
 *
 * @author xiangxun
 * @date 2024-04-30
 */
@RestController
@RequestMapping("/community")
public class CommunityController {

    @Autowired
    private CommunityService communityService;
    
    @Autowired
    private CommentService commentService;

    @GetMapping("/banners")
    public ResponseEntity<?> getCommunityBanners() {
        List<CommunityBanner> banners = communityService.getBanners();
        // 返回统一响应格式
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", banners);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/posts")
    public ResponseEntity<?> getCommunityPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = communityService.getPosts(page, size);
        // 返回统一响应格式
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/posts")
    public ResponseEntity<?> createCommunityPost(@RequestBody Map<String, Object> postData) {
        CommunityPost post = communityService.createPost(postData);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        if (post != null) {
            response.put("code", 0);
            response.put("data", post);
            return ResponseEntity.ok(response);
        }
        response.put("code", 1);
        response.put("message", "发布失败");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/post/{postId}/like")
    public ResponseEntity<?> likePost(@PathVariable Long postId) {
        // 获取当前帖子
        List<CommunityPost> posts = communityService.getPosts();
        CommunityPost post = posts.stream()
                .filter(p -> p.getId().equals(postId))
                .findFirst()
                .orElse(null);
                
        if (post != null) {
            // 执行点赞操作
            boolean success = communityService.likePost(postId);
            
            if (success) {
                // 更新点赞数（简化处理，实际应该根据当前用户判断是否已点赞）
                Integer currentLikeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
                post.setLikeCount(currentLikeCount + 1);
                
                // 返回更新后的帖子数据
                java.util.Map<String, Object> response = new java.util.HashMap<>();
                response.put("code", 0);
                response.put("message", "操作成功");
                response.put("data", post);
                return ResponseEntity.ok(response);
            }
        }
        
        // 操作失败
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 1);
        response.put("message", "操作失败");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/posts/{postId}")
    public ResponseEntity<?> getPostById(@PathVariable Long postId) {
        // 暂时模拟返回数据，实际需要实现根据ID获取帖子的逻辑
        List<CommunityPost> posts = communityService.getPosts();
        CommunityPost post = posts.stream()
                .filter(p -> p.getId().equals(postId))
                .findFirst()
                .orElse(null);
                
        if (post != null) {
            // 返回统一响应格式
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("code", 0);
            response.put("data", post);
            return ResponseEntity.ok(response);
        }
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 1);
        response.put("message", "帖子不存在");
        return ResponseEntity.ok(response);
    }
    
    // 获取评论列表
    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<?> getComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Map<String, Object> result = commentService.getComments(postId, page, size);
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }
    
    // 发表评论
    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<?> createComment(
            @PathVariable Long postId,
            @RequestBody Map<String, Object> commentData) {
        // 设置帖子ID
        commentData.put("postId", postId);
        
        Comment comment = commentService.createComment(commentData);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        
        if (comment != null) {
            response.put("code", 0);
            response.put("data", comment);
            response.put("message", "评论成功");
            return ResponseEntity.ok(response);
        }
        
        response.put("code", 1);
        response.put("message", "评论失败");
        return ResponseEntity.ok(response);
    }
}
