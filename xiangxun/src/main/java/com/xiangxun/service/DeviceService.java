package com.xiangxun.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xiangxun.entity.Device;
import com.xiangxun.entity.DeviceCommand;
import com.xiangxun.entity.DeviceStatus;

/**
 * 设备Service接口
 *
 * @author xiangxun
 * @date 2025-12-2
 */
public interface DeviceService extends IService<Device> {

    /**
     * 根据设备序列号查询设备
     *
     * @param deviceSn 设备序列号
     * @return 设备信息
     */
    Device getDeviceByDeviceSn(String deviceSn);

    /**
     * 绑定设备
     *
     * @param userId 用户ID
     * @param deviceSn 设备序列号
     * @return 设备信息
     */
    Device bindDevice(Long userId, String deviceSn);

    /**
     * 解绑设备
     *
     * @param userId 用户ID
     * @param deviceId 设备ID
     * @return 是否成功
     */
    boolean unbindDevice(Long userId, Long deviceId);

    /**
     * 更新设备状态
     *
     * @param deviceId 设备ID
     * @param status 设备状态
     * @return 是否成功
     */
    boolean updateDeviceStatus(Long deviceId, Integer status);

    /**
     * 获取设备状态
     *
     * @param deviceId 设备ID
     * @return 设备状态
     */
    DeviceStatus getDeviceStatus(Long deviceId);

    /**
     * 发送指令到设备
     *
     * @param deviceId 设备ID
     * @param command 指令内容
     * @return 是否成功
     */
    boolean sendCommand(Long deviceId, DeviceCommand command);

    /**
     * 保存设备状态
     *
     * @param deviceStatus 设备状态
     * @return 是否成功
     */
    boolean saveDeviceStatus(DeviceStatus deviceStatus);
    
    /**
     * 获取用户的设备列表
     *
     * @param userId 用户ID
     * @return 设备列表
     */
    List<Device> getDevicesByUserId(Long userId);
}