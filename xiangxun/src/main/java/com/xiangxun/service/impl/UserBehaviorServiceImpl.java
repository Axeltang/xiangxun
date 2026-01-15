package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiangxun.entity.UserBehaviorLog;
import com.xiangxun.mapper.UserBehaviorLogMapper;
import com.xiangxun.service.UserBehaviorService;
import com.alibaba.fastjson.JSON;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户行为日志服务实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class UserBehaviorServiceImpl extends ServiceImpl<UserBehaviorLogMapper, UserBehaviorLog> implements UserBehaviorService {

    @Override
    public boolean logUserBehavior(Long userId, Long deviceId, String behaviorType, String behaviorContent) {
        return logUserBehaviorWithTime(userId, deviceId, behaviorType, behaviorContent, new Date());
    }

    @Override
    public boolean logUserBehaviorWithTime(Long userId, Long deviceId, String behaviorType, String behaviorContent, Date behaviorTime) {
        UserBehaviorLog log = new UserBehaviorLog();
        log.setUserId(userId);
        log.setDeviceId(deviceId);
        log.setBehaviorType(behaviorType);
        
        // 将字符串转换为Map
        Map<String, Object> contentMap = new HashMap<>();
        if (behaviorContent != null && !behaviorContent.isEmpty()) {
            try {
                contentMap = JSON.parseObject(behaviorContent, Map.class);
            } catch (Exception e) {
                // 如果解析失败，将字符串作为内容
                contentMap.put("content", behaviorContent);
            }
        }
        log.setBehaviorContent(contentMap);
        
        log.setBehaviorTime(behaviorTime);
        
        // 使用Java 8时间API避免已废弃的方法
        LocalDateTime localDateTime = behaviorTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        log.setHour(localDateTime.getHour());
        log.setWeekday(localDateTime.getDayOfWeek().getValue() % 7); // 调整为0-6，0表示周日
        
        return save(log);
    }

    @Override
    public List<UserBehaviorLog> getRecentLogsByUserId(Long userId, Integer days) {
        return baseMapper.selectRecentLogsByUserId(userId, days);
    }

    @Override
    public List<UserBehaviorLog> getLogsByUserIdAndTimeRange(Long userId, Date startTime, Date endTime) {
        return baseMapper.selectLogsByUserIdAndTimeRange(userId, startTime, endTime);
    }

    @Override
    public List<UserBehaviorLog> getRecentLogsByDeviceId(Long deviceId, Integer days) {
        return baseMapper.selectRecentLogsByDeviceId(deviceId, days);
    }
}