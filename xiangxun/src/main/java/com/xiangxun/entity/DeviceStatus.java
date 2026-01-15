package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

/**
 * 设备状态实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@TableName("device_status")
public class DeviceStatus {

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 电源状态：0-关闭，1-开启
     */
    @TableField("power")
    private Boolean power;

    /**
     * 喷头1状态：0-关闭，1-开启
     */
    @TableField("pump1_on")
    private Boolean pump1On;

    /**
     * 喷头1浓度：0-100
     */
    @TableField("pump1_intensity")
    private Integer pump1Intensity;

    /**
     * 喷头2状态：0-关闭，1-开启
     */
    @TableField("pump2_on")
    private Boolean pump2On;

    /**
     * 喷头2浓度：0-100
     */
    @TableField("pump2_intensity")
    private Integer pump2Intensity;

    /**
     * 灯光状态：0-关闭，1-开启
     */
    @TableField("light_on")
    private Boolean lightOn;

    /**
     * 灯光颜色
     */
    @TableField("light_color")
    private String lightColor;

    /**
     * 灯光亮度：0-100
     */
    @TableField("light_brightness")
    private Integer lightBrightness;

    /**
     * 最后更新时间
     */
    @TableField(value = "last_update_time", fill = FieldFill.INSERT_UPDATE)
    private Date lastUpdateTime;

    /**
     * 定时状态：0-关闭，1-开启
     */
    @TableField("timer_on")
    private Boolean timerOn;

    /**
     * 定时时间：分钟
     */
    @TableField("timer_minutes")
    private Integer timerMinutes;

    /**
     * 模式：0-自动，1-手动
     */
    @TableField("mode")
    private Integer mode;

    /**
     * 版本号
     */
    @TableField("version")
    private String version;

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

    public Boolean getPower() {
        return power;
    }

    public void setPower(Boolean power) {
        this.power = power;
    }

    public Boolean getPump1On() {
        return pump1On;
    }

    public void setPump1On(Boolean pump1On) {
        this.pump1On = pump1On;
    }

    public Integer getPump1Intensity() {
        return pump1Intensity;
    }

    public void setPump1Intensity(Integer pump1Intensity) {
        this.pump1Intensity = pump1Intensity;
    }

    public Boolean getPump2On() {
        return pump2On;
    }

    public void setPump2On(Boolean pump2On) {
        this.pump2On = pump2On;
    }

    public Integer getPump2Intensity() {
        return pump2Intensity;
    }

    public void setPump2Intensity(Integer pump2Intensity) {
        this.pump2Intensity = pump2Intensity;
    }

    public Boolean getLightOn() {
        return lightOn;
    }

    public void setLightOn(Boolean lightOn) {
        this.lightOn = lightOn;
    }

    public String getLightColor() {
        return lightColor;
    }

    public void setLightColor(String lightColor) {
        this.lightColor = lightColor;
    }

    public Integer getLightBrightness() {
        return lightBrightness;
    }

    public void setLightBrightness(Integer lightBrightness) {
        this.lightBrightness = lightBrightness;
    }

    public Date getLastUpdateTime() {
        return lastUpdateTime;
    }

    public void setLastUpdateTime(Date lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    public Boolean getTimerOn() {
        return timerOn;
    }

    public void setTimerOn(Boolean timerOn) {
        this.timerOn = timerOn;
    }

    public Integer getTimerMinutes() {
        return timerMinutes;
    }

    public void setTimerMinutes(Integer timerMinutes) {
        this.timerMinutes = timerMinutes;
    }

    public Integer getMode() {
        return mode;
    }

    public void setMode(Integer mode) {
        this.mode = mode;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}