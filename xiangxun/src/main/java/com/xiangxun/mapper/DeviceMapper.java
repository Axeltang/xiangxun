package com.xiangxun.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xiangxun.entity.Device;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
/**
 * 设备Mapper接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device> {

    /**
     * 根据设备序列号查询设备
     *
     * @param deviceSn 设备序列号
     * @return 设备信息
     */
    Device selectByDeviceSn(String deviceSn);

    /**
     * 根据用户ID查询设备列表
     * @param userId 用户ID
     * @return 设备列表
     */
    @Select("SELECT d.* FROM device d JOIN user_device ud ON d.id = ud.device_id WHERE ud.user_id = #{userId} AND d.deleted_at IS NULL")
    List<Device> selectDevicesByUserId(@Param("userId") Long userId);

}