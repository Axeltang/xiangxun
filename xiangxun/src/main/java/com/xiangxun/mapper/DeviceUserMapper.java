package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.DeviceUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 设备用户关联表Mapper
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Mapper
public interface DeviceUserMapper extends BaseMapper<DeviceUser> {
    
    /**
     * 根据用户ID查询设备关联记录
     * @param userId 用户ID
     * @return 设备关联记录列表
     */
    List<DeviceUser> selectByUserId(@Param("userId") Long userId);
}
