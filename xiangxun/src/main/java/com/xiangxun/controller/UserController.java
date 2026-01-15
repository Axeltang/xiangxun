package com.xiangxun.controller;

import com.xiangxun.entity.User;
import com.xiangxun.mapper.UserMapper;
import com.xiangxun.service.UserService;
import com.xiangxun.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 用户控制器
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 微信登录
     *
     * @param request 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        System.out.println("Login request received");
        System.out.println("Code: " + request.getCode());
        System.out.println("Openid: " + request.getOpenid());
        System.out.println("Nickname: " + request.getNickname());
        System.out.println("Avatar_url: " + request.getAvatar_url());
        System.out.println("Gender: " + request.getGender());
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        
        try {
            System.out.println("Calling userService.loginByWechat with code, openid, nickname, avatarUrl, gender");
            User user = userService.loginByWechat(
                request.getCode(), 
                request.getOpenid(),
                request.getNickname(),
                request.getAvatar_url(),
                request.getGender()
            );
            
            // 添加空指针检查
            if (user == null) {
                System.out.println("Login failed: user is null");
                response.put("code", 1);
                response.put("message", "登录失败：无法创建或找到用户");
                return ResponseEntity.ok(response);
            }
            
            System.out.println("User found/created: " + user.getId());
            
            // 生成JWT令牌
            System.out.println("Generating token for user: " + user.getId());
            String token = jwtUtils.generateToken(user.getId());
            System.out.println("Token generated: " + token);
            
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(token);
            loginResponse.setUser(user);
            
            System.out.println("Login successful, returning user info with token");
            // 返回包含token和用户信息的统一响应
            response.put("code", 0);
            response.put("data", loginResponse);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Login error occurred");
            System.out.println("Error type: " + e.getClass().getName());
            System.out.println("Error message: " + e.getMessage());
            System.out.println("Stack trace:");
            
            e.printStackTrace();
            response.put("code", 1);
            response.put("message", "登录失败：" + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // 内部类，用于登录请求
    static class LoginRequest {
        private String code;
        private String openid;
        private String nickname;
        private String avatar_url;
        private Integer gender;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getOpenid() {
            return openid;
        }

        public void setOpenid(String openid) {
            this.openid = openid;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getAvatar_url() {
            return avatar_url;
        }

        public void setAvatar_url(String avatar_url) {
            this.avatar_url = avatar_url;
        }

        public Integer getGender() {
            return gender;
        }

        public void setGender(Integer gender) {
            this.gender = gender;
        }
    }

    // 内部类，用于登录响应
    static class LoginResponse {
        private String token;
        private User user;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public User getUser() {
            return user;
        }

        public void setUser(User user) {
            this.user = user;
        }
    }

    /**
     * 获取当前登录用户信息
     *
     * @param request HTTP请求
     * @return 用户信息
     */
    @GetMapping("/info")
    public ResponseEntity<?> getUserInfo(HttpServletRequest request) {
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        
        try {
            // 从请求头获取token
            String token = jwtUtils.getTokenFromRequest(request);
            
            if (token == null) {
                response.put("code", 1);
                response.put("message", "未授权");
                return ResponseEntity.ok(response);
            }
            
            // 解析token获取用户ID
            Long userId = jwtUtils.getUserIdFromToken(token);
            if (userId == null) {
                response.put("code", 1);
                response.put("message", "无效的token");
                return ResponseEntity.ok(response);
            }
            
            // 查找用户
            User existingUser = userMapper.selectById(userId);
            if (existingUser == null) {
                response.put("code", 1);
                response.put("message", "用户不存在");
                return ResponseEntity.ok(response);
            }
            
            response.put("code", 0);
            response.put("data", existingUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 处理所有可能的异常，返回适当的响应
            System.out.println("获取用户信息失败: " + e.getMessage());
            e.printStackTrace();
            response.put("code", 1);
            response.put("message", "获取用户信息失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @param request HTTP请求
     * @return 更新后的用户信息
     */
    @PostMapping("/info")
    public ResponseEntity<?> updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        // 从请求头获取token
        String token = jwtUtils.getTokenFromRequest(request);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        
        if (token == null) {
            response.put("code", 1);
            response.put("message", "未授权");
            return ResponseEntity.ok(response);
        }
        
        // 解析token获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            response.put("code", 1);
            response.put("message", "无效的token");
            return ResponseEntity.ok(response);
        }
        
        // 查找用户
        User existingUser = userMapper.selectById(userId);
        if (existingUser == null) {
            response.put("code", 1);
            response.put("message", "用户不存在");
            return ResponseEntity.ok(response);
        }
        
        // 更新用户信息
        if (user.getNickname() != null) existingUser.setNickname(user.getNickname());
        if (user.getAvatarUrl() != null) existingUser.setAvatarUrl(user.getAvatarUrl());
        if (user.getGender() != null) existingUser.setGender(user.getGender());
        
        userMapper.updateById(existingUser);
        
        response.put("code", 0);
        response.put("data", existingUser);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取用户列表
     *
     * @return 用户列表
     */
    @GetMapping
    public ResponseEntity<?> getUserList() {
        List<User> userList = userService.getUserList();
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("code", 0);
        response.put("data", userList);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID获取用户信息
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        if (user != null) {
            response.put("code", 0);
            response.put("data", user);
        } else {
            response.put("code", 1);
            response.put("message", "用户不存在");
        }
        return ResponseEntity.ok(response);
    }

}