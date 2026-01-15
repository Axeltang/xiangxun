package com.xiangxun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xiangxun.config.MqttConfig;
import com.xiangxun.entity.Device;
import com.xiangxun.entity.DeviceCommand;
import com.xiangxun.entity.DeviceStatus;
import com.xiangxun.entity.DeviceUser;
import com.xiangxun.mapper.DeviceCommandMapper;
import com.xiangxun.mapper.DeviceMapper;
import com.xiangxun.mapper.DeviceStatusMapper;
import com.xiangxun.mapper.DeviceUserMapper;
import com.xiangxun.mqtt.MqttAclService;
import com.xiangxun.mqtt.MqttClientService;
import com.xiangxun.service.DeviceService;
import com.xiangxun.service.UserBehaviorService;
import com.xiangxun.websocket.DeviceStatusWebSocketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 设备Service实现类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    private static final Logger log = LoggerFactory.getLogger(DeviceServiceImpl.class);

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private DeviceUserMapper deviceUserMapper;

    @Autowired
    private DeviceStatusMapper deviceStatusMapper;
    
    @Autowired
    private MqttClientService mqttClientService;
    
    @Autowired
    private MqttConfig mqttConfig;
    


    @Autowired
    private DeviceCommandMapper deviceCommandMapper;
    
    @Autowired
    private UserBehaviorService userBehaviorService;
    
    @Autowired
    private DeviceStatusWebSocketService webSocketService;

    @Override
    public Device getDeviceByDeviceSn(String deviceSn) {
        return deviceMapper.selectByDeviceSn(deviceSn);
    }

    @Override
    @Transactional
    public Device bindDevice(Long userId, String deviceSn) {
        // 根据设备序列号查询设备
        Device device = getDeviceByDeviceSn(deviceSn);
        
        // 如果设备不存在，则创建新设备
        if (device == null) {
            device = new Device();
            device.setDeviceSn(deviceSn);
            device.setStatus(0); // 默认离线状态
            deviceMapper.insert(device);
        }
        
        // 检查设备是否已被当前用户绑定
        QueryWrapper<DeviceUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("device_id", device.getId());
        
        DeviceUser existingDeviceUser = deviceUserMapper.selectOne(queryWrapper);
        if (existingDeviceUser != null) {
            // 设备已被当前用户绑定，直接返回设备信息
            return device;
        }
        
        // 创建设备用户关联
        DeviceUser deviceUser = new DeviceUser();
        deviceUser.setUserId(userId);
        deviceUser.setDeviceId(device.getId());
        deviceUserMapper.insert(deviceUser);
        
        return device;
    }

    @Override
    @Transactional
    public boolean unbindDevice(Long userId, Long deviceId) {
        // 查询设备用户关联记录
        QueryWrapper<DeviceUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("device_id", deviceId);
        
        // 删除设备用户关联
        int result = deviceUserMapper.delete(queryWrapper);
        
        return result > 0;
    }

    @Override
    public boolean updateDeviceStatus(Long deviceId, Integer status) {
        Device device = new Device();
        device.setId(deviceId);
        device.setStatus(status);
        return deviceMapper.updateById(device) > 0;
    }

    /**
     * 保存设备状态并通过WebSocket推送更新
     *
     * @param deviceStatus 设备状态
     * @return 是否成功
     */
    @Override
    public boolean saveDeviceStatus(DeviceStatus deviceStatus) {
        // 保存设备状态到数据库
        boolean result = deviceStatusMapper.insert(deviceStatus) > 0;
        
        if (result) {
            // 通过WebSocket推送状态更新
            try {
                webSocketService.sendDeviceStatusUpdate(deviceStatus.getDeviceId(), deviceStatus);
            } catch (Exception e) {
                // 如果WebSocket推送失败，忽略该错误
                e.printStackTrace();
            }
        }
        
        return result;
    }

    @Override
    public List<Device> getDevicesByUserId(Long userId) {
        try {
            log.info("开始查询用户 {} 的设备列表", userId);
            
            // 使用自定义的SQL查询用户的设备列表
            List<Device> devices = deviceMapper.selectDevicesByUserId(userId);
            log.info("查询到设备列表数量: {}", devices != null ? devices.size() : 0);
            
            return devices != null ? devices : new ArrayList<>();
        } catch (Exception e) {
            log.error("查询用户设备列表时发生异常: {}", e.getMessage(), e);
            
            // 返回空列表而不是抛出异常
            return new ArrayList<>();
        }
    }

    @Override
    public DeviceStatus getDeviceStatus(Long deviceId) {
        // 根据设备ID查询最新的设备状态
        QueryWrapper<DeviceStatus> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("device_id", deviceId)
                   .orderByDesc("last_update_time")
                   .last("LIMIT 1");
        return deviceStatusMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional
    public boolean sendCommand(Long deviceId, DeviceCommand command) {
        try {
            // 设置设备ID和创建时间
            command.setDeviceId(deviceId);
            command.setCreatedAt(new Date());
            command.setStatus(0); // 0: 待发送
            
            // 保存指令到数据库
            int result = deviceCommandMapper.insert(command);
            if (result <= 0) {
                log.error("保存设备指令失败: deviceId={}, commandType={}", deviceId, command.getCommandType());
                return false;
            }
            
            // 将指令转换为JSON格式
            String commandJson = JSON.toJSONString(command);
            
            // 通过MQTT发送指令到设备的专属主题
            boolean publishResult = mqttClientService.publishToDevice(String.valueOf(deviceId), commandJson);
            
            if (publishResult) {
                // 更新指令状态为已发送
                command.setSentAt(new Date());
                command.setStatus(1); // 已发送
                deviceCommandMapper.updateById(command);
                
                // 发送指令成功后立即更新设备状态
                updateDeviceStatusFromCommand(deviceId, command);
                
                // 记录用户行为日志
                recordUserBehavior(deviceId, command);
                
                log.info("设备指令发送成功: deviceId={}, commandType={}", deviceId, command.getCommandType());
                return true;
            } else {
                // 更新指令状态为发送失败
                command.setStatus(4); // 执行失败
                deviceCommandMapper.updateById(command);
                return false;
            }
        } catch (Exception e) {
            // 更新指令状态为发送失败
            command.setStatus(4); // 执行失败
            deviceCommandMapper.updateById(command);
            log.error("发送设备指令失败: deviceId={}, commandType={}", deviceId, command.getCommandType(), e);
            return false;
        }
    }
    
    /**
     * 发送指令并记录用户行为
     *
     * @param deviceId 设备ID
     * @param command 设备指令
     * @param userId 用户ID
     * @return 是否成功
     */
    public boolean sendCommandWithUser(Long deviceId, DeviceCommand command, Long userId) {
        // 保存指令到数据库
        command.setDeviceId(deviceId);
        command.setCreatedAt(new Date());
        command.setStatus(0); // 待发送
        deviceCommandMapper.insert(command);
        
        try {
            // 将指令转换为JSON格式
            String commandJson = JSON.toJSONString(command);
            
            // 获取设备指令主题，为每个设备生成唯一主题
            String baseTopic = mqttConfig.getTopic().getDevice();
            String commandTopic = baseTopic + "/" + deviceId;
            
            // 通过MQTT发送指令到设备
            boolean publishResult = mqttClientService.publish(commandTopic, commandJson);
            
            if (publishResult) {
                // 更新指令状态为已发送
                command.setSentAt(new Date());
                command.setStatus(1); // 已发送
                deviceCommandMapper.updateById(command);
                
                // 修复：发送指令成功后立即更新设备状态
                updateDeviceStatusFromCommand(deviceId, command);
                
                // 记录用户行为日志
                if (userId != null) {
                    try {
                        // 构建行为内容JSON
                        Map<String, Object> behaviorContent = new HashMap<>();
                        behaviorContent.put("commandType", command.getCommandType());
                        
                        // 如果有commandContent，解析并合并到behaviorContent中
                        if (command.getCommandContent() != null && !command.getCommandContent().isEmpty()) {
                            Map<String, Object> contentParams = JSON.parseObject(command.getCommandContent(), Map.class);
                            behaviorContent.putAll(contentParams);
                        }
                        
                        // 根据指令类型确定行为类型
                        String behaviorType = "device_control";
                        if ("power_on".equals(command.getCommandType())) {
                            behaviorType = "power_on";
                        } else if ("power_off".equals(command.getCommandType())) {
                            behaviorType = "power_off";
                        } else if ("pump_control".equals(command.getCommandType())) {
                            behaviorType = "pump_control";
                        } else if ("light_control".equals(command.getCommandType())) {
                            behaviorType = "light_control";
                        }
                        
                        // 记录用户行为
                        userBehaviorService.logUserBehavior(
                            userId, 
                            deviceId, 
                            behaviorType, 
                            JSON.toJSONString(behaviorContent)
                        );
                    } catch (Exception e) {
                        // 记录用户行为失败不影响主流程
                        log.error("记录用户行为失败: {}", e.getMessage(), e);
                    }
                }
                
                return true;
            } else {
                // 更新指令状态为发送失败
                command.setStatus(4); // 执行失败
                deviceCommandMapper.updateById(command);
                return false;
            }
        } catch (Exception e) {
            // 更新指令状态为发送失败
            command.setStatus(4); // 执行失败
            deviceCommandMapper.updateById(command);
            return false;
        }
    }
    
    /**
     * 根据指令更新设备状态
     *
     * @param deviceId 设备ID
     * @param command 设备指令
     */
    private void updateDeviceStatusFromCommand(Long deviceId, DeviceCommand command) {
        try {
            // 查询当前设备状态
            DeviceStatus deviceStatus = deviceStatusMapper.selectOne(
                new LambdaQueryWrapper<DeviceStatus>()
                    .eq(DeviceStatus::getDeviceId, deviceId)
            );
            
            // 如果设备状态不存在，创建新的状态记录
            if (deviceStatus == null) {
                deviceStatus = new DeviceStatus();
                deviceStatus.setDeviceId(deviceId);
                deviceStatus.setPower(false);
                deviceStatus.setPump1On(false);
                deviceStatus.setPump1Intensity(0);
                deviceStatus.setPump2On(false);
                deviceStatus.setPump2Intensity(0);
                deviceStatus.setLightOn(false);
                deviceStatus.setLightColor("#FFFFFF");
                deviceStatus.setLightBrightness(100);
                deviceStatus.setLastUpdateTime(new Date());
                deviceStatusMapper.insert(deviceStatus);
            }
            
            // 解析指令内容
            String commandContent = command.getCommandContent();
            if (StringUtils.isBlank(commandContent)) {
                return;
            }
            
            // 根据指令类型更新设备状态
            String commandType = command.getCommandType();
            Map<String, Object> params = JSON.parseObject(commandContent, Map.class);
            
            // 处理直接参数格式（来自Controller的调用）
            if (params.containsKey("power")) {
                deviceStatus.setPower((Boolean) params.get("power"));
            }
            
            if (params.containsKey("pump1Intensity")) {
                deviceStatus.setPump1On(true);
                deviceStatus.setPump1Intensity((Integer) params.get("pump1Intensity"));
            }
            
            if (params.containsKey("pump2Intensity")) {
                deviceStatus.setPump2On(true);
                deviceStatus.setPump2Intensity((Integer) params.get("pump2Intensity"));
            }
            
            if (params.containsKey("lightColor")) {
                deviceStatus.setLightOn(true);
                deviceStatus.setLightColor((String) params.get("lightColor"));
            }
            
            if (params.containsKey("lightBrightness")) {
                deviceStatus.setLightOn(true);
                deviceStatus.setLightBrightness((Integer) params.get("lightBrightness"));
            }
            
            // 保持对旧命令格式的兼容
            if ("SET_POWER".equals(commandType)) {
                Boolean power = (Boolean) params.get("power");
                if (power != null) {
                    deviceStatus.setPower(power);
                }
            } else if ("SET_PUMP".equals(commandType)) {
                Integer pumpNumber = (Integer) params.get("pumpNumber");
                Boolean on = (Boolean) params.get("on");
                Integer intensity = (Integer) params.get("intensity");
                
                if (pumpNumber != null) {
                    if (pumpNumber == 1) {
                        if (on != null) deviceStatus.setPump1On(on);
                        if (intensity != null) deviceStatus.setPump1Intensity(intensity);
                    } else if (pumpNumber == 2) {
                        if (on != null) deviceStatus.setPump2On(on);
                        if (intensity != null) deviceStatus.setPump2Intensity(intensity);
                    }
                }
            } else if ("SET_LIGHT".equals(commandType)) {
                Boolean on = (Boolean) params.get("on");
                String color = (String) params.get("color");
                Integer brightness = (Integer) params.get("brightness");
                
                if (on != null) deviceStatus.setLightOn(on);
                if (color != null) deviceStatus.setLightColor(color);
                if (brightness != null) deviceStatus.setLightBrightness(brightness);
            } else if ("SET_SCENE_PATTERN".equals(commandType)) {
                // 场景模式指令，解析完整的场景参数
                // 设置电源状态
                if (params.containsKey("power")) {
                    deviceStatus.setPower((Boolean) params.get("power"));
                }
                
                // 设置喷头1状态
                if (params.containsKey("pump1")) {
                    Map<String, Object> pump1 = (Map<String, Object>) params.get("pump1");
                    if (pump1 != null) {
                        if (pump1.containsKey("on")) {
                            deviceStatus.setPump1On((Boolean) pump1.get("on"));
                        }
                        if (pump1.containsKey("intensity")) {
                            deviceStatus.setPump1Intensity((Integer) pump1.get("intensity"));
                        }
                    }
                }
                
                // 设置喷头2状态
                if (params.containsKey("pump2")) {
                    Map<String, Object> pump2 = (Map<String, Object>) params.get("pump2");
                    if (pump2 != null) {
                        if (pump2.containsKey("on")) {
                            deviceStatus.setPump2On((Boolean) pump2.get("on"));
                        }
                        if (pump2.containsKey("intensity")) {
                            deviceStatus.setPump2Intensity((Integer) pump2.get("intensity"));
                        }
                    }
                }
                
                // 设置灯光状态
                if (params.containsKey("light")) {
                    Map<String, Object> light = (Map<String, Object>) params.get("light");
                    if (light != null) {
                        if (light.containsKey("on")) {
                            deviceStatus.setLightOn((Boolean) light.get("on"));
                        }
                        if (light.containsKey("color")) {
                            deviceStatus.setLightColor((String) light.get("color"));
                        }
                        if (light.containsKey("brightness")) {
                            deviceStatus.setLightBrightness((Integer) light.get("brightness"));
                        }
                    }
                }
            }
            
            // 更新最后修改时间
            deviceStatus.setLastUpdateTime(new Date());
            
            // 保存设备状态
            deviceStatusMapper.updateById(deviceStatus);
            
            // 推送设备状态到WebSocket
            webSocketService.sendDeviceStatusUpdate(deviceId, deviceStatus);
            
        } catch (Exception e) {
            log.error("更新设备状态失败: deviceId={}, commandType={}", deviceId, command.getCommandType(), e);
        }
    }

    /**
     * 记录用户行为
     */
    private void recordUserBehavior(Long deviceId, DeviceCommand command) {
        try {
            // 获取当前用户ID（这里简化处理，实际应该从安全上下文中获取）
            Long userId = command.getUserId();
            if (userId == null) {
                // 如果没有用户ID，不记录行为
                return;
            }
            
            // 从commandContent中解析参数
            Map<String, Object> behaviorContent = new HashMap<>();
            behaviorContent.put("commandType", command.getCommandType());
            
            // 如果有commandContent，解析并合并到behaviorContent中
            if (command.getCommandContent() != null && !command.getCommandContent().isEmpty()) {
                Map<String, Object> contentParams = JSON.parseObject(command.getCommandContent(), Map.class);
                behaviorContent.putAll(contentParams);
            }
            
            // 根据指令类型确定行为类型
            String behaviorType = "device_control";
            if ("power_on".equals(command.getCommandType())) {
                behaviorType = "power_on";
            } else if ("power_off".equals(command.getCommandType())) {
                behaviorType = "power_off";
            } else if ("pump_control".equals(command.getCommandType())) {
                behaviorType = "pump_control";
            } else if ("light_control".equals(command.getCommandType())) {
                behaviorType = "light_control";
            }
            
            // 记录用户行为
            userBehaviorService.logUserBehavior(
                userId, 
                deviceId, 
                behaviorType, 
                JSON.toJSONString(behaviorContent)
            );
            
        } catch (Exception e) {
            log.error("记录用户行为失败: deviceId={}, commandType={}", deviceId, command.getCommandType(), e);
        }
    }

}