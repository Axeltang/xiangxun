package com.xiangxun.config;

import lombok.Data;

@Data
public class SceneConfig {
    private Long id;
    private String name;
    private String description;
    private Integer pump1Intensity;
    private Integer pump2Intensity;
    private String lightColor;
    private Integer lightBrightness;
}