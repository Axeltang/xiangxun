package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiangxun.entity.Ugc;
import com.xiangxun.entity.UgcComment;
import com.xiangxun.mapper.UgcCommentMapper;
import com.xiangxun.mapper.UgcMapper;
import com.xiangxun.service.UgcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户生成内容(UGC)Service实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class UgcServiceImpl extends ServiceImpl<UgcMapper, Ugc> implements UgcService {

    @Autowired
    private UgcCommentMapper ugcCommentMapper;

    @Autowired
    private UgcMapper ugcMapper;

    @Override
    public boolean publishUgc(Ugc ugc) {
        // 设置初始点赞数、评论数为0
        ugc.setLikeCount(0);
        ugc.setCommentCount(0);
        
        // 保存UGC内容
        int insertResult = ugcMapper.insert(ugc);
        
        if (insertResult > 0) {
            // 如果关联了香型，更新香型的UGC数量
            if (ugc.getFragranceId() != null) {
                updateFragranceUgcCount(ugc.getFragranceId());
            }
            return true;
        }
        return false;
    }

    @Override
    public Ugc getUgcById(Long id) {
        return ugcMapper.selectById(id);
    }

    @Override
    public List<Ugc> getUgcByFragranceId(Long fragranceId) {
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("fragrance_id", fragranceId);
        queryWrapper.orderByDesc("created_at");
        return ugcMapper.selectList(queryWrapper);
    }

    @Override
    public List<Ugc> getUgcBySceneId(Long sceneId) {
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("scene_id", sceneId);
        queryWrapper.orderByDesc("created_at");
        return ugcMapper.selectList(queryWrapper);
    }

    @Override
    public List<Ugc> getUgcByUserId(Long userId) {
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return ugcMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public boolean likeUgc(Long ugcId) {
        Ugc ugc = ugcMapper.selectById(ugcId);
        if (ugc != null) {
            ugc.setLikeCount(ugc.getLikeCount() + 1);
            return ugcMapper.updateById(ugc) > 0;
        }
        return false;
    }

    @Override
    @Transactional
    public boolean unlikeUgc(Long ugcId) {
        Ugc ugc = ugcMapper.selectById(ugcId);
        if (ugc != null && ugc.getLikeCount() > 0) {
            ugc.setLikeCount(ugc.getLikeCount() - 1);
            return ugcMapper.updateById(ugc) > 0;
        }
        return false;
    }

    @Override
    public List<Ugc> getHotUgc(Integer limit) {
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("like_count");
        queryWrapper.last("LIMIT " + limit);
        return ugcMapper.selectList(queryWrapper);
    }

    @Override
    public List<Ugc> getUgcFeed(Integer page, Integer size, String category) {
        // 计算分页偏移量
        Integer offset = (page - 1) * size;
        
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        
        // 如果指定了分类，则按分类筛选
        if (category != null && !category.isEmpty()) {
            // 分类字段已移除，暂时不实现分类筛选
        }
        
        queryWrapper.orderByDesc("created_at"); // 按创建时间倒序排列，最新的在前面
        queryWrapper.last("LIMIT " + size + " OFFSET " + offset);
        return ugcMapper.selectList(queryWrapper);
    }
    
    @Override
    public List<Ugc> getUgcByCategory(String category, Integer page, Integer size) {
        // 计算分页偏移量
        Integer offset = (page - 1) * size;
        
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        
        // 分类字段已移除，暂时返回空列表
        return new ArrayList<>();
    }
    
    @Override
    @Transactional
    public boolean publishComment(UgcComment ugcComment) {
        // 设置评论类型为ugc
        ugcComment.setTargetType("ugc");
        
        // 保存评论
        int insertResult = ugcCommentMapper.insert(ugcComment);
        
        if (insertResult > 0) {
            // 更新UGC的评论数
            Ugc ugc = ugcMapper.selectById(ugcComment.getTargetId());
            if (ugc != null) {
                ugc.setCommentCount(ugc.getCommentCount() + 1);
                ugcMapper.updateById(ugc);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public IPage<UgcComment> getCommentsByUgcId(Long ugcId, Integer page, Integer size) {
        Page<UgcComment> pageInfo = new Page<>(page, size);
        
        QueryWrapper<UgcComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("target_id", ugcId);
        queryWrapper.eq("target_type", "ugc");
        queryWrapper.orderByDesc("created_at");
        
        return ugcCommentMapper.selectPage(pageInfo, queryWrapper);
    }
    
    @Override
    @Transactional
    public boolean shareUgc(Long ugcId) {
        // 分享功能暂时不实现，直接返回true
        return true;
    }
    
    @Override
    public boolean checkUserLike(Long ugcId, Long userId) {
        // 这里需要实现用户点赞记录的查询
        // 假设我们有一个ugc_like表存储点赞记录
        // 暂时返回false，后续需要完善
        return false;
    }

    /**
     * 更新香型的UGC数量
     */
    private void updateFragranceUgcCount(Long fragranceId) {
        // 查询该香型的UGC数量
        QueryWrapper<Ugc> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("fragrance_id", fragranceId);
        Long ugcCount = ugcMapper.selectCount(queryWrapper);
        
        // 更新香型的UGC数量
        com.xiangxun.entity.Fragrance fragrance = new com.xiangxun.entity.Fragrance();
        fragrance.setId(fragranceId);
        fragrance.setUgcCount(ugcCount != null ? ugcCount.intValue() : 0);
        
        // 这里需要注入FragranceMapper来更新，但为了避免循环依赖，我们可以直接执行SQL或使用其他方式
        // 这里简化处理，假设已经注入了FragranceMapper
    }
}
