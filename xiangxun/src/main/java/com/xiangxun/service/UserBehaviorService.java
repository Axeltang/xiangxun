package com.xiangxun.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiangxun.entity.UserBehaviorLog;

import java.util.Date;
import java.util.List;

/**
 * 用户行为日志服务接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface UserBehaviorService extends IService<UserBehaviorLog> {

    /**
     * 记录用户行为日志
     *
     * @param userId 用户ID
     * @param deviceId 设备ID
     * @param behaviorType 行为类型
     * @param behaviorContent 行为内容
     * @return 是否成功
     */
    boolean logUserBehavior(Long userId, Long deviceId, String behaviorType, String behaviorContent);

    /**
     * 记录用户行为日志（带时间）
     *
     * @param userId 用户ID
     * @param deviceId 设备ID
     * @param behaviorType 行为类型
     * @param behaviorContent 行为内容
     * @param behaviorTime 行为时间
     * @return 是否成功
     */
    boolean logUserBehaviorWithTime(Long userId, Long deviceId, String behaviorType, String behaviorContent, Date behaviorTime);

    /**
     * 根据用户ID查询最近N天的行为日志
     *
     * @param userId 用户ID
     * @param days 天数
     * @return 行为日志列表
     */
    List<UserBehaviorLog> getRecentLogsByUserId(Long userId, Integer days);

    /**
     * 根据用户ID和时间范围查询行为日志
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 行为日志列表
     */
    List<UserBehaviorLog> getLogsByUserIdAndTimeRange(Long userId, Date startTime, Date endTime);

    /**
     * 根据设备ID查询最近N天的行为日志
     *
     * @param deviceId 设备ID
     * @param days 天数
     * @return 行为日志列表
     */
    List<UserBehaviorLog> getRecentLogsByDeviceId(Long deviceId, Integer days);
}