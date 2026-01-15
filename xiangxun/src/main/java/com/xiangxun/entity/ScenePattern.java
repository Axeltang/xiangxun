package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;
import java.util.Map;

/**
 * 场景模式实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@TableName("scene_pattern")
public class ScenePattern {

    /**
     * 场景ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模式名称
     */
    @TableField("pattern_name")
    private String patternName;

    /**
     * 模式类型：official-官方场景，smart-智能推荐
     */
    @TableField("pattern_type")
    private String patternType;

    /**
     * 模式描述
     */
    @TableField("description")
    private String description;

    /**
     * 背景图
     */
    @TableField("background_image")
    private String backgroundImage;

    /**
     * 模式参数（JSON格式）
     */
    @TableField(value = "parameters", typeHandler = com.xiangxun.handler.JsonTypeHandler.class)
    private Map<String, Object> parameters;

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
     * 是否激活
     */
    @TableField("is_active")
    private Integer isActive;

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

    public String getPatternName() {
        return patternName;
    }

    public void setPatternName(String patternName) {
        this.patternName = patternName;
    }

    public String getPatternType() {
        return patternType;
    }

    public void setPatternType(String patternType) {
        this.patternType = patternType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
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

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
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