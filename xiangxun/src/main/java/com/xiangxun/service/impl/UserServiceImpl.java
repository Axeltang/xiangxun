package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiangxun.entity.User;
import com.xiangxun.mapper.UserMapper;
import com.xiangxun.service.UserService;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户Service实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;



    @Override
    public User getUserByOpenid(String openid) {
        System.out.println("getUserByOpenid called with openid: " + openid);
        try {
            // 使用自定义的Mapper方法查询用户（包含已删除的用户）
            User user = userMapper.selectByOpenidIncludeDeleted(openid);
            System.out.println("getUserByOpenid returned: " + (user != null ? "User with id: " + user.getId() : "null"));
            return user;
        } catch (Exception e) {
            System.out.println("Error in getUserByOpenid: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public User loginByWechat(String code, String openid, String nickname, String avatarUrl, Integer gender) {
        System.out.println("loginByWechat called with code: " + code + ", openid: " + openid + ", nickname: " + nickname + ", avatarUrl: " + avatarUrl + ", gender: " + gender);
        
        // 使用前端传递的openid，如果没有传递则使用默认值
        if (openid == null || openid.isEmpty()) {
            openid = "test_openid_default";
            System.out.println("Using default openid: " + openid);
        } else {
            System.out.println("Using provided openid: " + openid);
        }
        
        // 根据openid查询用户，包含已删除的用户
        System.out.println("Calling getUserByOpenid with openid: " + openid);
        User user = getUserByOpenid(openid);
        System.out.println("getUserByOpenid returned: " + (user != null ? "User with id: " + user.getId() : "null"));
        
        // 如果用户不存在，则创建新用户
        if (user == null) {
            System.out.println("Creating new user with openid: " + openid);
            user = new User();
            user.setOpenid(openid);
            user.setNickname(nickname != null && !nickname.isEmpty() ? nickname : "微信用户");
            user.setGender(gender != null ? gender : 0);
            user.setAvatarUrl(avatarUrl != null && !avatarUrl.isEmpty() ? avatarUrl : "https://via.placeholder.com/100");
            System.out.println("New user object created: " + user);
            
            try {
                System.out.println("Calling userMapper.insert with user: " + user);
                int insertResult = userMapper.insert(user);
                System.out.println("userMapper.insert result: " + insertResult);
                
                if (insertResult > 0) {
                    System.out.println("User inserted successfully, generated id: " + user.getId());
                    // 直接返回插入后的用户对象，不再重新查询
                    return user;
                } else {
                    System.out.println("Failed to insert user");
                    throw new RuntimeException("Failed to insert user");
                }
            } catch (Exception e) {
                System.out.println("Error inserting user: " + e.getMessage());
                e.printStackTrace();
                
                // 检查是否是重复键约束异常
                boolean isDuplicateKey = false;
                Throwable current = e;
                while (current != null) {
                    if (current instanceof java.sql.SQLIntegrityConstraintViolationException || 
                        current.getMessage() != null && (current.getMessage().contains("Duplicate entry") || current.getMessage().contains("for key 'user.openid'"))) {
                        isDuplicateKey = true;
                        break;
                    }
                    current = current.getCause();
                }
                
                if (isDuplicateKey) {
                    System.out.println("User already exists, re-querying...");
                    user = getUserByOpenid(openid);
                    if (user != null) {
                        System.out.println("Re-querying succeeded, returning user: " + user.getId());
                        return user;
                    }
                }
                
                throw e;
            }
        } else {
            // 检查用户是否被逻辑删除，如果被删除则恢复
            if (user.getDeletedAt() != null) {
                System.out.println("User was logically deleted, restoring user: " + user.getId());
                user.setDeletedAt(null);
                try {
                    userMapper.updateById(user);
                    System.out.println("User restored successfully");
                } catch (Exception e) {
                    System.out.println("Error restoring user: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            // 用户存在，更新用户信息（如果有提供）
            boolean needUpdate = false;
            if (nickname != null && !nickname.isEmpty() && !nickname.equals(user.getNickname())) {
                user.setNickname(nickname);
                needUpdate = true;
                System.out.println("Updating nickname to: " + nickname);
            }
            if (avatarUrl != null && !avatarUrl.isEmpty() && !avatarUrl.equals(user.getAvatarUrl())) {
                user.setAvatarUrl(avatarUrl);
                needUpdate = true;
                System.out.println("Updating avatarUrl to: " + avatarUrl);
            }
            if (gender != null && !gender.equals(user.getGender())) {
                user.setGender(gender);
                needUpdate = true;
                System.out.println("Updating gender to: " + gender);
            }
            
            // 如果需要更新，执行更新操作
            if (needUpdate) {
                System.out.println("Updating existing user: " + user.getId());
                try {
                    userMapper.updateById(user);
                    System.out.println("User updated successfully");
                } catch (Exception e) {
                    System.out.println("Error updating user: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("Returning existing user: " + user.getId());
            return user;
        }
    }

    @Override
    public User updateUserInfo(User user) {
        userMapper.updateById(user);
        return userMapper.selectById(user.getId());
    }

    @Override
    public List<User> getUserList() {
        return userMapper.selectList(null);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public List<Long> getActiveUserIds() {
        // 获取最近30天内有行为记录的用户ID
        // 这里我们使用一个简单的方法：获取所有用户，然后在SmartLearningScheduler中过滤
        // 在实际项目中，可能需要添加一个专门的查询方法
        return userMapper.selectList(null).stream()
                .map(User::getId)
                .collect(Collectors.toList());
    }

}
