package com.xiangxun.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiangxun.entity.User;
import java.util.List;

/**
 * 用户Service接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface UserService extends IService<User> {

    /**
     * 根据openid查询用户
     *
     * @param openid 微信openid
     * @return 用户信息
     */
    User getUserByOpenid(String openid);

    /**
     * 微信登录
     *
     * @param code 微信登录code
     * @param openid 微信openid
     * @param nickname 用户昵称
     * @param avatarUrl 用户头像URL
     * @param gender 用户性别
     * @return 用户信息
     */
    User loginByWechat(String code, String openid, String nickname, String avatarUrl, Integer gender);

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 更新后的用户信息
     */
    User updateUserInfo(User user);

    /**
     * 获取用户列表
     *
     * @return 用户列表
     */
    List<User> getUserList();

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);
    
    /**
     * 获取所有活跃用户ID列表
     *
     * @return 活跃用户ID列表
     */
    List<Long> getActiveUserIds();

}
