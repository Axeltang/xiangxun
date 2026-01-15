package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiangxun.entity.Fragrance;
import com.xiangxun.entity.FragranceEvaluation;
import com.xiangxun.mapper.FragranceMapper;
import com.xiangxun.mapper.FragranceEvaluationMapper;
import com.xiangxun.service.FragranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 香型Service实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class FragranceServiceImpl extends ServiceImpl<FragranceMapper, Fragrance> implements FragranceService {

    @Autowired
    private FragranceMapper fragranceMapper;

    @Autowired
    private FragranceEvaluationMapper fragranceEvaluationMapper;

    @Override
    public List<Fragrance> getAllFragrances() {
        QueryWrapper<Fragrance> queryWrapper = new QueryWrapper<>();
        // 只选择数据库中实际存在的字段
        queryWrapper.select("id", "fragrance_name", "image_url", "background_image", "description", "created_at", "updated_at");
        List<Fragrance> fragrances = fragranceMapper.selectList(queryWrapper);
        // 设置默认图片链接，如果imageUrl为空则使用backgroundImage
        for (Fragrance fragrance : fragrances) {
            if (fragrance.getImageUrl() == null || fragrance.getImageUrl().isEmpty()) {
                fragrance.setImageUrl(fragrance.getBackgroundImage());
            }
            // 为不存在的字段设置默认值，使用100作为基础热度值
            if (fragrance.getHotScore() == null) {
                fragrance.setHotScore(100.0);
            }
        }
        return fragrances;
    }

    @Override
    public Fragrance getFragranceById(Long id) {
        return fragranceMapper.selectById(id);
    }

    @Override
    @Transactional
    public boolean addEvaluation(FragranceEvaluation evaluation) {
        // 保存评价
        int insertResult = fragranceEvaluationMapper.insert(evaluation);
        
        if (insertResult > 0) {
            // 更新香型的平均评分和评价数量
            updateFragranceRating(evaluation.getFragranceId());
            return true;
        }
        return false;
    }

    @Override
    public List<FragranceEvaluation> getEvaluationsByFragranceId(Long fragranceId) {
        QueryWrapper<FragranceEvaluation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("fragrance_id", fragranceId);
        queryWrapper.orderByDesc("created_at");
        return fragranceEvaluationMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public boolean updateUsageCount(Long fragranceId) {
        Fragrance fragrance = fragranceMapper.selectById(fragranceId);
        if (fragrance != null) {
            fragrance.setUsageCount(fragrance.getUsageCount() + 1);
            return fragranceMapper.updateById(fragrance) > 0;
        }
        return false;
    }

    @Override
    public List<Fragrance> getHotFragrances(Integer limit) {
        QueryWrapper<Fragrance> queryWrapper = new QueryWrapper<>();
        // 只选择数据库中实际存在的字段
        queryWrapper.select("id", "fragrance_name", "image_url", "background_image", "description", "hot_score", "created_at", "updated_at");
        // 按照hot_score字段降序排序
        queryWrapper.orderByDesc("hot_score");
        queryWrapper.last("LIMIT " + limit);
        List<Fragrance> fragrances = fragranceMapper.selectList(queryWrapper);
        // 设置默认图片链接，如果imageUrl为空则使用backgroundImage
        for (Fragrance fragrance : fragrances) {
            if (fragrance.getImageUrl() == null || fragrance.getImageUrl().isEmpty()) {
                fragrance.setImageUrl(fragrance.getBackgroundImage());
            }
            // 为不存在的字段设置默认值，使用100作为基础热度值
            if (fragrance.getHotScore() == null) {
                fragrance.setHotScore(100.0);
            }
        }
        return fragrances;
    }

    @Override
    public List<Fragrance> getRecommendFragrances() {
        // 默认返回10个热门香型作为推荐
        return getHotFragrances(10);
    }
    
    @Override
    public List<Fragrance> getFragrancesByCategory(String category) {
        QueryWrapper<Fragrance> queryWrapper = new QueryWrapper<>();
        // 只选择数据库中实际存在的字段
        queryWrapper.select("id", "fragrance_name", "fragrance_image", "description", "created_at", "updated_at");
        // 由于数据库中没有category字段，暂时不添加分类过滤条件
        // queryWrapper.eq("category", category);
        List<Fragrance> fragrances = fragranceMapper.selectList(queryWrapper);
        // 为不存在的字段设置默认值
        for (Fragrance fragrance : fragrances) {
            if (fragrance.getHotScore() == null) {
                fragrance.setHotScore(0.0);
            }
        }
        return fragrances;
    }

    /**
     * 更新香型的平均评分和评价数量
     */
    private void updateFragranceRating(Long fragranceId) {
        // 查询该香型的所有评价
        QueryWrapper<FragranceEvaluation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("fragrance_id", fragranceId);
        List<FragranceEvaluation> evaluations = fragranceEvaluationMapper.selectList(queryWrapper);
        
        if (evaluations != null && !evaluations.isEmpty()) {
            // 计算平均评分
            double totalRating = 0;
            for (FragranceEvaluation evaluation : evaluations) {
                totalRating += evaluation.getRating();
            }
            double avgRating = totalRating / evaluations.size();
            
            // 更新香型信息
            Fragrance fragrance = fragranceMapper.selectById(fragranceId);
            if (fragrance != null) {
                fragrance.setAvgRating(avgRating);
                fragrance.setUgcCount(evaluations.size());
                fragranceMapper.updateById(fragrance);
            }
        }
    }
}

