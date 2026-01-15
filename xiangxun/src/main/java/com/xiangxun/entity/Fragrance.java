package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

/**
 * 香型实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@TableName("fragrance")
public class Fragrance {

    /**
     * 香型ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 香型名称
     */
    @TableField("fragrance_name")
    private String fragranceName;

    /**
     * 香型描述
     */
    @TableField("description")
    private String description;

    /**
     * 香型故事
     */
    @TableField("story")
    private String story;

    /**
     * 原料
     */
    @TableField("ingredients")
    private String ingredients;

    /**
     * 功效
     */
    @TableField("efficacy")
    private String efficacy;

    /**
     * 分类
     */
    @TableField("category")
    private String category;

    /**
 * 背景图
 */
@TableField("background_image")
private String backgroundImage;

/**
 * 香型专属图片链接
 */
@TableField("image_url")
private String imageUrl;

    /**
     * 使用次数
     */
    @TableField("usage_count")
    private Integer usageCount;

    /**
     * 平均评分
     */
    @TableField("avg_rating")
    private Double avgRating;

    /**
     * UGC数量
     */
    @TableField("ugc_count")
    private Integer ugcCount;

    /**
     * 热度值
     */
    @TableField("hot_score")
    private Double hotScore;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private Date createdAt;

    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFragranceName() {
        return fragranceName;
    }

    public void setFragranceName(String fragranceName) {
        this.fragranceName = fragranceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStory() {
        return story;
    }

    public void setStory(String story) {
        this.story = story;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getEfficacy() {
        return efficacy;
    }

    public void setEfficacy(String efficacy) {
        this.efficacy = efficacy;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public Double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(Double avgRating) {
        this.avgRating = avgRating;
    }

    public Integer getUgcCount() {
        return ugcCount;
    }

    public void setUgcCount(Integer ugcCount) {
        this.ugcCount = ugcCount;
    }

    public Double getHotScore() {
        return hotScore;
    }

    public void setHotScore(Double hotScore) {
        this.hotScore = hotScore;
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
}