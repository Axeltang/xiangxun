package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * 用户行为日志实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Data
@TableName("user_behavior_log")
public class UserBehaviorLog {

    /**
     * 日志ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 行为类型：power_on, power_off, set_pump1, set_pump2, set_light, use_pattern
     */
    @TableField("behavior_type")
    private String behaviorType;

    /**
     * 行为内容（JSON格式）
     */
    @TableField("behavior_content")
    private Map<String, Object> behaviorContent;

    /**
     * 行为时间
     */
    @TableField(value = "behavior_time", fill = FieldFill.INSERT)
    private Date behaviorTime;

    /**
     * 小时：0-23
     */
    @TableField("hour")
    private Integer hour;

    /**
     * 星期几（0-6，0表示周日）
     */
    @TableField("weekday")
    private Integer weekday;
    
    // 显式添加setter方法
    public void setId(Long id) {
        this.id = id;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }
    
    public void setBehaviorType(String behaviorType) {
        this.behaviorType = behaviorType;
    }
    
    public void setBehaviorContent(Map<String, Object> behaviorContent) {
        this.behaviorContent = behaviorContent;
    }
    
    public void setBehaviorTime(Date behaviorTime) {
        this.behaviorTime = behaviorTime;
    }
    
    public void setHour(Integer hour) {
        this.hour = hour;
    }
    
    public void setWeekday(Integer weekday) {
        this.weekday = weekday;
    }
    
    // 显式添加getter方法
    public Long getId() {
        return this.id;
    }
    
    public Long getUserId() {
        return this.userId;
    }
    
    public Long getDeviceId() {
        return this.deviceId;
    }
    
    public String getBehaviorType() {
        return this.behaviorType;
    }
    
    public Map<String, Object> getBehaviorContent() {
        return this.behaviorContent;
    }
    
    public Date getBehaviorTime() {
        return this.behaviorTime;
    }
    
    public Integer getHour() {
        return this.hour;
    }
    
    public Integer getWeekday() {
        return this.weekday;
    }
}