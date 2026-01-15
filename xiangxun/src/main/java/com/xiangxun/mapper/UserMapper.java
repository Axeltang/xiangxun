package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据openid查询用户
     *
     * @param openid 微信openid
     * @return 用户信息
     */
    User selectByOpenid(String openid);
    
    /**
     * 根据openid查询用户（包含已删除用户）
     *
     * @param openid 微信openid
     * @return 用户信息
     */
    User selectByOpenidIncludeDeleted(String openid);

}