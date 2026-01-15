package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;
import java.util.List;

/**
 * 社区帖子实体类
 *
 * @author xiangxun
 * @date 2024-04-30
 */
@TableName("ugc")
public class CommunityPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("title")
    private String title;

    private String content;

    @TableField("category")
    private String category;

    @TableField("images")
    private String images;

    @TableField("fragrance_id")
    private Long fragranceId;

    @TableField("scene_id")
    private Long sceneId;

    @TableField("privacy")
    private Integer privacy;

    @TableField("like_count")
    private Integer likeCount;

    @TableField("comment_count")
    private Integer commentCount;

    @TableField("share_count")
    private Integer shareCount;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 扩展字段
    @TableField(exist = false)
    private List<Fragrance> fragrances;

    // 手动添加所有必要的setter方法
    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public void setFragranceId(Long fragranceId) {
        this.fragranceId = fragranceId;
    }

    public void setSceneId(Long sceneId) {
        this.sceneId = sceneId;
    }

    public void setPrivacy(Integer privacy) {
        this.privacy = privacy;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public void setShareCount(Integer shareCount) {
        this.shareCount = shareCount;
    }

    public void setFragrances(List<Fragrance> fragrances) {
        this.fragrances = fragrances;
    }

    // 添加所有必要的getter方法，用于JSON序列化
    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getCategory() {
        return category;
    }

    public String getImages() {
        return images;
    }

    public Long getFragranceId() {
        return fragranceId;
    }

    public Long getSceneId() {
        return sceneId;
    }

    public Integer getPrivacy() {
        return privacy;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public Integer getShareCount() {
        return shareCount;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public List<Fragrance> getFragrances() {
        return fragrances;
    }
}
