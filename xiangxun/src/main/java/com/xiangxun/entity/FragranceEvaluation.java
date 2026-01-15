package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

/**
 * 香型评价实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@TableName("fragrance_evaluation")
public class FragranceEvaluation {

    /**
     * 评价ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 香型ID
     */
    @TableField("fragrance_id")
    private Long fragranceId;

    /**
     * 评分：1-5
     */
    @TableField("rating")
    private Integer rating;

    /**
     * 评论内容
     */
    @TableField("comment")
    private String comment;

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

    // Getters and Setters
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

    public Long getFragranceId() {
        return fragranceId;
    }

    public void setFragranceId(Long fragranceId) {
        this.fragranceId = fragranceId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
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