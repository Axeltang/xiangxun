package com.xiangxun.ai;

import com.xiangxun.entity.UserBehaviorLog;
import com.xiangxun.mapper.UserBehaviorLogMapper;
import com.xiangxun.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 智能学习引擎定时任务
 * 定期分析用户行为数据，生成智能推荐
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Component
public class SmartLearningScheduler {
    private static final Logger log = LoggerFactory.getLogger(SmartLearningScheduler.class);

    @Autowired
    private SmartLearningEngine smartLearningEngine;
    
    @Autowired
    private UserBehaviorLogMapper userBehaviorLogMapper;
    
    @Autowired
    private UserService userService;
    
    @Value("${ai.clustering.enabled:true}")
    private boolean clusteringEnabled;
    
    @Value("${ai.clustering.history-days:30}")
    private int historyDays;
    
    /**
     * 每日智能学习任务
     * 分析用户行为数据，生成智能推荐
     */
    @Scheduled(cron = "${ai.clustering.execution-time:0 0 2 * * ?}") // 默认每天凌晨2点执行
    public void dailySmartLearning() {
        if (!clusteringEnabled) {
            log.info("智能学习引擎已禁用，跳过定时任务");
            return;
        }
        
        log.info("开始执行每日智能学习任务");
        
        try {
            // 获取所有活跃用户
            List<Long> activeUserIds = userService.getActiveUserIds();
            
            if (activeUserIds.isEmpty()) {
                log.warn("没有活跃用户，跳过智能学习任务");
                return;
            }
            
            log.info("找到 {} 个活跃用户", activeUserIds.size());
            
            // 计算历史数据起始时间
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, -historyDays);
            Date startDate = calendar.getTime();
            
            // 为每个用户分析行为模式
            int successCount = 0;
            for (Long userId : activeUserIds) {
                try {
                    // 获取用户最近的行为日志
                    List<UserBehaviorLog> userLogs = userBehaviorLogMapper.getLogsByUserIdAndTimeRange(
                            userId, startDate, new Date());
                    
                    if (userLogs.isEmpty()) {
                        log.debug("用户 {} 在最近 {} 天内没有行为日志", userId, historyDays);
                        continue;
                    }
                    
                    // 调用智能学习引擎分析用户行为
                    smartLearningEngine.analyzeUserBehavior(userId, userLogs);
                    
                    successCount++;
                    log.debug("成功分析用户 {} 的行为数据，共 {} 条日志", userId, userLogs.size());
                } catch (Exception e) {
                    log.error("分析用户 {} 行为数据时发生错误: {}", userId, e.getMessage(), e);
                }
            }
            
            log.info("每日智能学习任务完成，成功分析 {}/{} 个用户", successCount, activeUserIds.size());
        } catch (Exception e) {
            log.error("执行每日智能学习任务时发生错误: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 每小时智能学习任务（可选）
     * 分析最近一小时的用户行为数据
     */
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行
    public void hourlySmartLearning() {
        if (!clusteringEnabled) {
            return;
        }
        
        log.debug("开始执行每小时智能学习任务");
        
        try {
            // 获取最近一小时的活跃用户
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.HOUR_OF_DAY, -1);
            Date oneHourAgo = calendar.getTime();
            
            List<Long> recentActiveUsers = userBehaviorLogMapper.getActiveUsersSince(oneHourAgo);
            
            if (recentActiveUsers.isEmpty()) {
                log.debug("最近一小时内没有活跃用户");
                return;
            }
            
            // 为最近活跃的用户分析行为
            for (Long userId : recentActiveUsers) {
                try {
                    // 获取用户最近一小时的行为日志
                    List<UserBehaviorLog> userLogs = userBehaviorLogMapper.getLogsByUserIdAndTimeRange(
                            userId, oneHourAgo, new Date());
                    
                    if (userLogs.size() < 5) { // 如果行为数据太少，跳过分析
                        continue;
                    }
                    
                    // 调用智能学习引擎分析用户行为
                    smartLearningEngine.analyzeUserBehavior(userId, userLogs);
                    
                    log.debug("成功分析用户 {} 最近一小时的行为数据，共 {} 条日志", userId, userLogs.size());
                } catch (Exception e) {
                    log.error("分析用户 {} 最近一小时行为数据时发生错误: {}", userId, e.getMessage(), e);
                }
            }
            
            log.debug("每小时智能学习任务完成");
        } catch (Exception e) {
            log.error("执行每小时智能学习任务时发生错误: {}", e.getMessage(), e);
        }
    }
}