package com.xiangxun.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiangxun.entity.Fragrance;
import com.xiangxun.entity.FragranceEvaluation;

import java.util.List;

/**
 * 香型Service接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface FragranceService extends IService<Fragrance> {

    /**
     * 获取所有香型列表
     *
     * @return 香型列表
     */
    List<Fragrance> getAllFragrances();

    /**
     * 根据ID获取香型详情
     *
     * @param id 香型ID
     * @return 香型详情
     */
    Fragrance getFragranceById(Long id);

    /**
     * 添加香型评价
     *
     * @param evaluation 评价信息
     * @return 评价结果
     */
    boolean addEvaluation(FragranceEvaluation evaluation);

    /**
     * 获取香型评价列表
     *
     * @param fragranceId 香型ID
     * @return 评价列表
     */
    List<FragranceEvaluation> getEvaluationsByFragranceId(Long fragranceId);

    /**
     * 更新香型使用次数
     *
     * @param fragranceId 香型ID
     * @return 更新结果
     */
    boolean updateUsageCount(Long fragranceId);

    /**
     * 获取热门香型列表
     *
     * @param limit 限制数量
     * @return 热门香型列表
     */
    List<Fragrance> getHotFragrances(Integer limit);
    
    /**
     * 获取推荐香型列表
     *
     * @return 推荐香型列表
     */
    List<Fragrance> getRecommendFragrances();
    
    /**
     * 根据分类获取香型列表
     *
     * @param category 分类
     * @return 香型列表
     */
    List<Fragrance> getFragrancesByCategory(String category);
}
