package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 指令实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Data
@TableName("command")
public class Command {

    /**
     * 指令ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 设备ID
     */
    @TableField("device_id")
    private Long deviceId;

    /**
     * 发送用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 指令类型：set, power, pump1, pump2, light
     */
    @TableField("command_type")
    private String commandType;

    /**
     * 指令内容
     */
    @TableField("command_content")
    private String commandContent;

    /**
     * 指令状态：0-待发送，1-已发送，2-已接收，3-执行成功，4-执行失败
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 发送时间
     */
    @TableField("sent_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sentAt;

    /**
     * 执行时间
     */
    @TableField("executed_at")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date executedAt;

}