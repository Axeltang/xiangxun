package com.xiangxun.ai;

import com.xiangxun.entity.UserBehaviorLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户行为分析器
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Component
public class UserBehaviorAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(UserBehaviorAnalyzer.class);

    /**
     * 将用户行为日志转换为特征向量
     *
     * @param logs 用户行为日志列表
     * @return 特征向量列表
     */
    public List<double[]> convertToFeatureVectors(List<UserBehaviorLog> logs) {
        List<double[]> featureVectors = new ArrayList<>();
        
        for (UserBehaviorLog log : logs) {
            // 创建特征向量：[小时, 星期几, 行为类型编码]
            double[] vector = new double[3];
            vector[0] = log.getHour() != null ? log.getHour().doubleValue() : 0.0;
            vector[1] = log.getWeekday() != null ? log.getWeekday().doubleValue() : 0.0;
            vector[2] = encodeBehaviorType(log.getBehaviorType());
            
            featureVectors.add(vector);
        }
        
        return featureVectors;
    }
    
    /**
     * 对行为类型进行编码
     *
     * @param behaviorType 行为类型
     * @return 编码值
     */
    private double encodeBehaviorType(String behaviorType) {
        switch (behaviorType) {
            case "power_on":
                return 0.0;
            case "power_off":
                return 1.0;
            case "set_pump1":
                return 2.0;
            case "set_pump2":
                return 3.0;
            case "set_light":
                return 4.0;
            case "use_pattern":
                return 5.0;
            default:
                return 6.0;
        }
    }
}
