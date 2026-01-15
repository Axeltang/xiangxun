package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xiangxun.entity.CommunityBanner;
import com.xiangxun.entity.CommunityPost;
import com.xiangxun.entity.User;
import com.xiangxun.entity.Fragrance;
import com.xiangxun.mapper.CommunityMapper;
import com.xiangxun.mapper.UserMapper;
import com.xiangxun.mapper.FragranceMapper;
import com.xiangxun.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 社区服务实现类
 *
 * @author xiangxun
 * @date 2024-04-30
 */
@Service
public class CommunityServiceImpl implements CommunityService {

    @Autowired
    private CommunityMapper communityMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private FragranceMapper fragranceMapper;

    @Override
    public List<CommunityBanner> getBanners() {
        // 模拟轮播图数据
        List<CommunityBanner> banners = new ArrayList<>();
        
        CommunityBanner banner1 = new CommunityBanner();
        banner1.setId(1L);
        banner1.setTitle("春季限定香薰推荐");
        banner1.setImage("https://via.placeholder.com/750x300?text=Banner1");
        banner1.setLink("/pages/activity/activity?id=1");
        banner1.setSort(1);
        banner1.setIsActive(true);
        banner1.setCreatedAt(new Date());
        banners.add(banner1);
        
        CommunityBanner banner2 = new CommunityBanner();
        banner2.setId(2L);
        banner2.setTitle("用户分享赢好礼");
        banner2.setImage("https://via.placeholder.com/750x300?text=Banner2");
        banner2.setLink("/pages/activity/activity?id=2");
        banner2.setSort(2);
        banner2.setIsActive(true);
        banner2.setCreatedAt(new Date());
        banners.add(banner2);
        
        return banners;
    }

    @Override
    public List<CommunityPost> getPosts() {
        QueryWrapper<CommunityPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("created_at");
        return communityMapper.selectList(queryWrapper);
    }
    


    @Override
    public Map<String, Object> getPosts(Integer page, Integer size) {
        // 创建分页对象
        Page<CommunityPost> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        // 创建查询条件
        QueryWrapper<CommunityPost> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("privacy", 1) // 只查询公开的帖子（privacy=1表示公开）
                   .orderByDesc("created_at"); // 按创建时间降序
        
        // 执行分页查询
        Page<CommunityPost> resultPage = communityMapper.selectPage(pageParam, queryWrapper);
        
        // 处理查询结果，添加用户信息和香型信息
        List<CommunityPost> records = resultPage.getRecords();
        for (CommunityPost post : records) {
            // 设置用户信息（从用户表获取）
            User user = userMapper.selectById(post.getUserId());
            if (user != null) {
                // 注意：这些字段现在不存储在ugc表中，而是从用户表获取
                // 但由于实体类中已删除这些字段，我们需要通过其他方式传递给前端
                // 这里暂时跳过，因为实体类中已经没有这些字段
            }
            
            // 设置香型信息（从香型表获取）
            if (post.getFragranceId() != null) {
                Fragrance fragrance = fragranceMapper.selectById(post.getFragranceId());
                if (fragrance != null) {
                    // 同样，这些字段已从实体类中删除
                }
            }
        }
        
        // 返回分页结果，使用records作为键名以匹配前端期望
        Map<String, Object> result = new HashMap<>();
        result.put("records", records); // 修改为records以匹配前端期望
        result.put("total", resultPage.getTotal());
        result.put("page", resultPage.getCurrent());
        result.put("size", resultPage.getSize());
        result.put("pages", resultPage.getPages());
        
        return result;
    }

    @Override
    public CommunityPost createPost(Map<String, Object> postData) {
        try {
            System.out.println("开始创建帖子，接收到的数据: " + postData);
            CommunityPost post = new CommunityPost();
            
            // 设置用户信息
            post.setUserId(postData.get("userId") != null ? Long.valueOf(postData.get("userId").toString()) : 1L);
            
            // 设置内容
            post.setContent(postData.get("content") != null ? postData.get("content").toString() : "");
            
            // 处理图片
            if (postData.get("images") != null) {
                @SuppressWarnings("unchecked")
                List<String> images = (List<String>) postData.get("images");
                if (!images.isEmpty()) {
                    // 将图片列表转换为JSON字符串存储
                    StringBuilder jsonBuilder = new StringBuilder();
                    jsonBuilder.append("[");
                    for (int i = 0; i < images.size(); i++) {
                        if (i > 0) {
                            jsonBuilder.append(",");
                        }
                        jsonBuilder.append("\"").append(images.get(i)).append("\"");
                    }
                    jsonBuilder.append("]");
                    post.setImages(jsonBuilder.toString());
                }
            }
            
            // 设置香薰信息
            if (postData.get("fragranceId") != null) {
                post.setFragranceId(Long.valueOf(postData.get("fragranceId").toString()));
            }
            
            // 设置初始值
            post.setLikeCount(0);
            post.setCommentCount(0);
            post.setPrivacy(1); // 默认公开
            
            // 设置时间
            Date now = new Date();
            post.setCreatedAt(now);
            post.setUpdatedAt(now);
            
            System.out.println("准备保存的帖子数据: " + post);
            
            // 保存到数据库
            int result = communityMapper.insert(post);
            System.out.println("数据库插入结果: " + result);
            
            if (result > 0) {
                System.out.println("帖子创建成功，ID: " + post.getId());
                return post;
            } else {
                System.out.println("帖子创建失败，插入结果为0");
            }
        } catch (Exception e) {
            System.out.println("创建帖子时发生异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("返回null，表示创建失败");
        return null;
    }

    @Override
    public boolean likePost(Long postId) {
        try {
            CommunityPost post = communityMapper.selectById(postId);
            if (post != null) {
                Integer currentLikeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
                
                // 更新点赞数量（这里简化处理，实际应该根据当前用户判断是否已点赞）
                post.setLikeCount(currentLikeCount + 1);
                post.setUpdatedAt(new Date());
                
                // 更新数据库
                int result = communityMapper.updateById(post);
                return result > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
