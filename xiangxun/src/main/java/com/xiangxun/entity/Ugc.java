package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 用户生成内容(UGC)实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@TableName("ugc")
public class Ugc {

    /**
     * UGC ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 标题
     */
    @TableField("title")
    private String title;

    /**
     * 内容
     */
    @TableField("content")
    private String content;

    /**
     * 分类
     */
    @TableField("category")
    private String category;

    /**
     * 图片列表（JSON格式）
     */
    @TableField("images")
    private List<String> images;

    /**
     * 关联香型ID
     */
    @TableField("fragrance_id")
    private Long fragranceId;

    /**
     * 关联场景ID
     */
    @TableField("scene_id")
    private Long sceneId;

    /**
     * 点赞数
     */
    @TableField("like_count")
    private Integer likeCount;

    /**
     * 评论数
     */
    @TableField("comment_count")
    private Integer commentCount;

    /**
     * 分享数
     */
    @TableField("share_count")
    private Integer shareCount;

    /**
     * 隐私设置
     */
    @TableField("privacy")
    private Integer privacy;

    /**
     * 创建时间
     */
    @TableField(value = "created_at")
    private Date createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at")
    private Date updatedAt;

    // 非数据库字段，用于前端展示
    @TableField(exist = false)
    private Boolean isLiked;
    
    @TableField(exist = false)
    private User user;
    
    @TableField(exist = false)
    private Fragrance fragrance;
    
    @TableField(exist = false)
    private ScenePattern scenePattern;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public Long getFragranceId() {
        return fragranceId;
    }

    public void setFragranceId(Long fragranceId) {
        this.fragranceId = fragranceId;
    }

    public Long getSceneId() {
        return sceneId;
    }

    public void setSceneId(Long sceneId) {
        this.sceneId = sceneId;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getShareCount() {
        return shareCount;
    }

    public void setShareCount(Integer shareCount) {
        this.shareCount = shareCount;
    }

    public Integer getPrivacy() {
        return privacy;
    }

    public void setPrivacy(Integer privacy) {
        this.privacy = privacy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getIsLiked() {
        return isLiked;
    }

    public void setIsLiked(Boolean isLiked) {
        this.isLiked = isLiked;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Fragrance getFragrance() {
        return fragrance;
    }

    public void setFragrance(Fragrance fragrance) {
        this.fragrance = fragrance;
    }

    public ScenePattern getScenePattern() {
        return scenePattern;
    }

    public void setScenePattern(ScenePattern scenePattern) {
        this.scenePattern = scenePattern;
    }
}