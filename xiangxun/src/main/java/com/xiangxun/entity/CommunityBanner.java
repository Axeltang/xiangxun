package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;


import java.util.Date;

/**
 * 社区轮播图实体类
 *
 * @author xiangxun
 * @date 2024-04-30
 */
@TableName("community_banner")
public class CommunityBanner {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String image;

    private String link;

    private Integer sort;

    private Boolean isActive;

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    private Date createdAt;

    private Date updatedAt;

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // 手动添加所有必要的setter方法
    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    // 添加所有必要的getter方法，用于JSON序列化
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImage() {
        return image;
    }

    public String getLink() {
        return link;
    }

    public Integer getSort() {
        return sort;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }
}
