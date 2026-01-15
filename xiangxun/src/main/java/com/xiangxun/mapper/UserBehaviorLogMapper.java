package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.UserBehaviorLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * 用户行为日志Mapper接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Mapper
public interface UserBehaviorLogMapper extends BaseMapper<UserBehaviorLog> {

    /**
     * 根据用户ID查询最近N天的行为日志
     *
     * @param userId 用户ID
     * @param days 天数
     * @return 行为日志列表
     */
    @Select("SELECT * FROM user_behavior_log WHERE user_id = #{userId} " +
            "AND behavior_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "ORDER BY behavior_time DESC")
    List<UserBehaviorLog> selectRecentLogsByUserId(@Param("userId") Long userId, @Param("days") Integer days);

    /**
     * 根据用户ID和时间范围查询行为日志
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 行为日志列表
     */
    @Select("SELECT * FROM user_behavior_log WHERE user_id = #{userId} " +
            "AND behavior_time BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY behavior_time DESC")
    List<UserBehaviorLog> selectLogsByUserIdAndTimeRange(@Param("userId") Long userId, 
                                                        @Param("startTime") Date startTime, 
                                                        @Param("endTime") Date endTime);

    /**
     * 根据设备ID查询最近N天的行为日志
     *
     * @param deviceId 设备ID
     * @param days 天数
     * @return 行为日志列表
     */
    @Select("SELECT * FROM user_behavior_log WHERE device_id = #{deviceId} " +
            "AND behavior_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "ORDER BY behavior_time DESC")
    List<UserBehaviorLog> selectRecentLogsByDeviceId(@Param("deviceId") Long deviceId, @Param("days") Integer days);
    
    /**
     * 获取指定时间范围内的活跃用户ID列表
     *
     * @param startTime 开始时间
     * @return 活跃用户ID列表
     */
    @Select("SELECT DISTINCT user_id FROM user_behavior_log WHERE behavior_time >= #{startTime}")
    List<Long> selectActiveUsersSince(@Param("startTime") Date startTime);
    
    /**
     * 根据用户ID和时间范围查询行为日志（与selectLogsByUserIdAndTimeRange方法相同，但方法名不同）
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 行为日志列表
     */
    @Select("SELECT * FROM user_behavior_log WHERE user_id = #{userId} " +
            "AND behavior_time BETWEEN #{startTime} AND #{endTime} " +
            "ORDER BY behavior_time DESC")
    List<UserBehaviorLog> getLogsByUserIdAndTimeRange(@Param("userId") Long userId, 
                                                     @Param("startTime") Date startTime, 
                                                     @Param("endTime") Date endTime);
    
    /**
     * 获取指定时间范围内的活跃用户ID列表（与selectActiveUsersSince方法相同，但方法名不同）
     *
     * @param startTime 开始时间
     * @return 活跃用户ID列表
     */
    @Select("SELECT DISTINCT user_id FROM user_behavior_log WHERE behavior_time >= #{startTime}")
    List<Long> getActiveUsersSince(@Param("startTime") Date startTime);
}