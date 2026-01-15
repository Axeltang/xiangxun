package com.xiangxun.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * 用户自定义模式实体类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Data
@TableName("user_pattern")
public class UserPattern {

    /**
     * 模式ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 模式名称
     */
    @TableField("pattern_name")
    private String patternName;

    /**
     * 模式参数（JSON格式）
     */
    @TableField("parameters")
    private Map<String, Object> parameters;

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

}