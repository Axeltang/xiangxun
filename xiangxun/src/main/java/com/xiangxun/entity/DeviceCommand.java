package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

/**
 * 设备指令实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@TableName("command")
public class DeviceCommand {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deviceId;

    private Long userId;

    private String commandType;

    private String commandContent;

    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("sent_at")
    private Date sentAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("executed_at")
    private Date executedAt;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCommandContent() {
        return commandContent;
    }

    public void setCommandContent(String commandContent) {
        this.commandContent = commandContent;
    }

    public String getCommandType() {
        return commandType;
    }

    public void setCommandType(String commandType) {
        this.commandType = commandType;
    }

    public Date getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(Date executedAt) {
        this.executedAt = executedAt;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getSentAt() {
        return sentAt;
    }

    public void setSentAt(Date sentAt) {
        this.sentAt = sentAt;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 内部类：喷头控制
     */
    public static class Pump {
        private Boolean on;
        private Integer intensity;

        public Boolean getOn() {
            return on;
        }

        public void setOn(Boolean on) {
            this.on = on;
        }

        public Integer getIntensity() {
            return intensity;
        }

        public void setIntensity(Integer intensity) {
            this.intensity = intensity;
        }
    }

    /**
     * 内部类：灯光控制
     */
    public static class Light {
        private Boolean on;
        private String color;
        private Integer brightness;

        public Boolean getOn() {
            return on;
        }

        public void setOn(Boolean on) {
            this.on = on;
        }

        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }

        public Integer getBrightness() {
            return brightness;
        }

        public void setBrightness(Integer brightness) {
            this.brightness = brightness;
        }
    }

}