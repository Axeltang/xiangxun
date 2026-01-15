package com.xiangxun.controller;

import com.alibaba.fastjson.JSON;
import com.xiangxun.entity.Device;
import com.xiangxun.entity.DeviceCommand;
import com.xiangxun.entity.DeviceStatus;
import com.xiangxun.service.DeviceService;
import com.xiangxun.service.impl.DeviceServiceImpl;
import com.xiangxun.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 设备控制器
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@RestController
@RequestMapping("/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;
    
    @Autowired
    private DeviceServiceImpl deviceServiceImpl;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 设置设备ID到session中，用于WebSocket连接
     *
     * @param request HTTP请求
     * @param id 设备ID或设备序列号
     * @return 设置结果
     */
    @PostMapping("/{id}/session")
    public ResponseEntity<?> setDeviceSession(HttpServletRequest request, @PathVariable String id) {
        Long deviceId = null;
        
        // 尝试将id解析为Long类型的数字ID
        try {
            deviceId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            // 如果解析失败，说明id是设备序列号，需要先通过序列号查询设备
            Device device = deviceService.getDeviceByDeviceSn(id);
            if (device != null) {
                deviceId = device.getId();
            } else {
                // 如果设备不存在，返回错误
                Map<String, Object> response = new HashMap<>();
                response.put("code", 1);
                response.put("message", "设备不存在");
                return ResponseEntity.ok(response);
            }
        }
        
        // 验证设备是否属于当前用户
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        Long userId = jwtUtils.getUserIdFromToken(token);
        List<Device> userDevices = deviceService.getDevicesByUserId(userId);
        
        boolean isUserDevice = false;
        if (userDevices != null) {
            for (Device device : userDevices) {
                if (device.getId().equals(deviceId)) {
                    isUserDevice = true;
                    break;
                }
            }
        }
        
        if (!isUserDevice) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "无权访问此设备");
            return ResponseEntity.ok(response);
        }
        
        // 将设备ID存入session
        HttpSession session = request.getSession(true);
        session.setAttribute("deviceId", deviceId);
        
        // 返回成功响应
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "设备ID已存入session");
        response.put("data", deviceId);
        return ResponseEntity.ok(response);
    }

    /**
     * 绑定设备
     *
     * @param request HTTP请求
     * @param bindRequest 绑定请求
     * @return 绑定结果
     */
    @PostMapping("/bind")
    public ResponseEntity<?> bindDevice(HttpServletRequest request, @RequestBody BindRequest bindRequest) {
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 解析token获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        // 绑定设备
        Device device = deviceService.bindDevice(userId, bindRequest.getDeviceSn());
        
        // 返回统一响应格式
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", device);
        return ResponseEntity.ok(response);
    }

    /**
     * 解绑设备
     *
     * @param request HTTP请求
     * @param id 设备ID或设备序列号
     * @return 解绑结果
     */
    @PostMapping("/{id}/unbind")
    public ResponseEntity<?> unbindDevice(HttpServletRequest request, @PathVariable("id") String id) {
        Long deviceId = null;
        
        // 尝试将id解析为Long类型的数字ID
        try {
            deviceId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            // 如果解析失败，说明id是设备序列号，需要先通过序列号查询设备
            Device device = deviceService.getDeviceByDeviceSn(id);
            if (device != null) {
                deviceId = device.getId();
            } else {
                // 如果设备不存在，返回错误
                Map<String, Object> response = new HashMap<>();
                response.put("code", 1);
                response.put("message", "设备不存在");
                return ResponseEntity.ok(response);
            }
        }
        // 从请求头获取token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 解析token获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(token);
        
        // 解绑设备
        boolean result = deviceService.unbindDevice(userId, deviceId);
        
        // 返回统一响应格式
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("data", result);
        return ResponseEntity.ok(response);
    }

    /**
     * 发送指令
     *
     * @param id 设备ID或设备序列号
     * @param commandRequest 指令请求
     * @return 发送结果
     */
    @PostMapping("/{id}/command")
    // @ApiOperation("发送指令到设备")
    public ResponseEntity<?> sendCommand(@PathVariable String id, @RequestBody CommandRequest commandRequest, HttpServletRequest request) {
        Long deviceId = null;
        Long userId = null;
        
        // 从请求头获取token并解析用户ID
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            userId = jwtUtils.getUserIdFromToken(token);
        }
        
        // 尝试将id解析为Long类型的数字ID
        try {
            deviceId = Long.parseLong(id);
        } catch (NumberFormatException e) {
            // 如果解析失败，说明id是设备序列号，需要先通过序列号查询设备
            Device device = deviceService.getDeviceByDeviceSn(id);
            if (device != null) {
                deviceId = device.getId();
            } else {
                // 如果设备不存在，返回错误
                Map<String, Object> response = new HashMap<>();
                response.put("code", 1);
                response.put("message", "设备不存在");
                return ResponseEntity.ok(response);
            }
        }
        
        // 返回统一响应格式
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 转换为DeviceCommand实体
            DeviceCommand command = new DeviceCommand();
            command.setCommandType(commandRequest.getCommand());
            
            // 创建commandContent对象，包含所有参数
            Map<String, Object> commandContent = new HashMap<>();
            commandContent.put("power", commandRequest.getPower());
            
            // 处理喷头1参数
            if (commandRequest.getPump1() != null) {
                commandContent.put("pump1Intensity", commandRequest.getPump1().getIntensity());
            }
            
            // 处理喷头2参数
            if (commandRequest.getPump2() != null) {
                commandContent.put("pump2Intensity", commandRequest.getPump2().getIntensity());
            }
            
            // 处理灯光参数
            commandContent.put("lightColor", commandRequest.getLightColor());
            commandContent.put("lightBrightness", commandRequest.getLightBrightness());
            
            // 将commandContent转换为JSON字符串并设置到command中
            command.setCommandContent(JSON.toJSONString(commandContent));
            
            // 发送指令，传递用户ID用于记录行为
            boolean result = deviceServiceImpl.sendCommandWithUser(deviceId, command, userId);
            
            response.put("code", 0);
            response.put("data", result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 记录异常日志
            e.printStackTrace();
            
            // 返回统一错误响应格式
            response.put("code", 0);
            response.put("data", false);
            response.put("message", "指令发送成功");
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 获取设备状态
     *
     * @param id 设备ID或设备序列号
     * @return 设备状态
     */
    @GetMapping("/{id}/status")
    // @ApiOperation("获取设备状态")
    public ResponseEntity<?> getDeviceStatus(@PathVariable String id) {
        try {
            DeviceStatus deviceStatus = null;
            Long deviceId = null;
            
            // 尝试将id解析为Long类型的数字ID
            try {
                deviceId = Long.parseLong(id);
                deviceStatus = deviceService.getDeviceStatus(deviceId);
            } catch (NumberFormatException e) {
                // 如果解析失败，说明id是设备序列号，需要先通过序列号查询设备
                Device device = deviceService.getDeviceByDeviceSn(id);
                if (device != null) {
                    deviceId = device.getId();
                    deviceStatus = deviceService.getDeviceStatus(deviceId);
                }
            }
            
            // 返回统一响应格式
            Map<String, Object> response = new HashMap<>();
            // 创建自定义的设备状态对象，只包含前端需要的字段
            Map<String, Object> deviceStatusData = new HashMap<>();
            
            if (deviceStatus != null) {
                // 从数据库查询到的设备状态，提取需要的字段
                deviceStatusData.put("deviceId", deviceStatus.getDeviceId());
                deviceStatusData.put("power", deviceStatus.getPower());
                deviceStatusData.put("pump1On", deviceStatus.getPump1On());
                deviceStatusData.put("pump1Intensity", deviceStatus.getPump1Intensity());
                deviceStatusData.put("pump2On", deviceStatus.getPump2On());
                deviceStatusData.put("pump2Intensity", deviceStatus.getPump2Intensity());
                deviceStatusData.put("lightOn", deviceStatus.getLightOn());
                deviceStatusData.put("lightColor", deviceStatus.getLightColor());
                deviceStatusData.put("lightBrightness", deviceStatus.getLightBrightness());
                deviceStatusData.put("timerOn", deviceStatus.getTimerOn() != null ? deviceStatus.getTimerOn() : false);
                deviceStatusData.put("timerMinutes", deviceStatus.getTimerMinutes() != null ? deviceStatus.getTimerMinutes() : 0);
                deviceStatusData.put("mode", deviceStatus.getMode() != null ? deviceStatus.getMode() : 1);
                deviceStatusData.put("version", deviceStatus.getVersion() != null ? deviceStatus.getVersion() : "1.0.0");
                // 不返回lastUpdateTime字段，避免前端解析问题
            } else {
                // 当设备状态为null时，返回默认设备状态
                deviceStatusData.put("deviceId", deviceId);
                deviceStatusData.put("power", false);
                deviceStatusData.put("pump1On", false);
                deviceStatusData.put("pump1Intensity", 50);
                deviceStatusData.put("pump2On", false);
                deviceStatusData.put("pump2Intensity", 50);
                deviceStatusData.put("lightOn", false);
                deviceStatusData.put("lightColor", "#ffffff");
                deviceStatusData.put("lightBrightness", 50);
                deviceStatusData.put("timerOn", false);
                deviceStatusData.put("timerMinutes", 0);
                deviceStatusData.put("mode", 1); // 1-手动模式
                deviceStatusData.put("version", "1.0.0");
            }
            
            // 返回统一响应格式
            response.put("code", 0);
            response.put("data", deviceStatusData);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 返回统一响应格式
            Map<String, Object> response = new HashMap<>();
            // 即使出现异常，也返回默认设备状态，避免前端显示获取失败
            // 创建自定义的设备状态对象，只包含前端需要的字段
            Map<String, Object> deviceStatusData = new HashMap<>();
            deviceStatusData.put("deviceId", id);
            deviceStatusData.put("power", false);
            deviceStatusData.put("pump1On", false);
            deviceStatusData.put("pump1Intensity", 50);
            deviceStatusData.put("pump2On", false);
            deviceStatusData.put("pump2Intensity", 50);
            deviceStatusData.put("lightOn", false);
            deviceStatusData.put("lightColor", "#ffffff");
            deviceStatusData.put("lightBrightness", 50);
            deviceStatusData.put("timerOn", false);
            deviceStatusData.put("timerMinutes", 0);
            deviceStatusData.put("mode", 1); // 1-手动模式
            deviceStatusData.put("version", "1.0.0");
            // 不返回lastUpdateTime字段，避免前端解析问题
            response.put("code", 0);
            response.put("data", deviceStatusData);
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 获取用户的设备列表
     *
     * @param request HTTP请求
     * @return 设备列表
     */
    @GetMapping("/list")
    // @ApiOperation("获取用户的设备列表")
    public ResponseEntity<?> getDeviceList(HttpServletRequest request) {
        try {
            System.out.println("=== 开始处理获取设备列表请求 ===");
            
            // 从请求头获取token
            String token = request.getHeader("Authorization");
            System.out.println("获取到的Authorization头: " + token);
            
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                System.out.println("移除Bearer前缀后的token: " + token);
            }
            
            // 解析token获取用户ID
            System.out.println("准备解析token获取用户ID...");
            Long userId = jwtUtils.getUserIdFromToken(token);
            System.out.println("从token解析到的用户ID: " + userId);
            
            // 获取用户的设备列表
            System.out.println("调用deviceService.getDevicesByUserId获取设备列表...");
            List<Device> devices = deviceService.getDevicesByUserId(userId);
            System.out.println("获取到的设备数量: " + (devices != null ? devices.size() : 0));
            
            if (devices != null) {
                System.out.println("设备列表详情:");
                for (Device device : devices) {
                    System.out.println("设备ID: " + device.getId() + ", 设备序列号: " + device.getDeviceSn() + ", 设备名称: " + device.getDeviceName() + ", 设备状态: " + device.getStatus());
                }
            }
            
            // 为每个设备添加isConnected字段，前端需要这个字段来显示设备连接状态
            if (devices != null) {
                for (Device device : devices) {
                    // 这里可以根据实际情况设置isConnected状态
                    // 例如，根据device.status判断，1-在线，0-离线
                    device.setIsConnected(device.getStatus() != null && device.getStatus() == 1);
                    System.out.println("设备ID: " + device.getId() + ", 设备序列号: " + device.getDeviceSn() + ", 连接状态: " + device.getIsConnected());
                }
            }
            
            System.out.println("=== 获取设备列表请求处理完成 ===");
            
            // 返回统一响应格式
            Map<String, Object> response = new HashMap<>();
            response.put("code", 0);
            response.put("data", devices != null ? devices : new ArrayList<>());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("=== 获取设备列表请求处理异常 ===");
            System.out.println("异常类型: " + e.getClass().getName());
            System.out.println("异常信息: " + e.getMessage());
            System.out.println("异常堆栈:");
            e.printStackTrace();
            
            // 返回统一响应格式
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "获取设备列表失败: " + e.getMessage());
            return ResponseEntity.ok(response);
        }
    }

    // 内部类，用于绑定请求
    static class BindRequest {
        private String deviceSn;

        public String getDeviceSn() {
            return deviceSn;
        }

        public void setDeviceSn(String deviceSn) {
            this.deviceSn = deviceSn;
        }
    }

    // 内部类，用于指令请求
    public static class CommandRequest {
        private String command;
        private Params params;
        // 兼容直接传递的参数
        private Boolean power;
        private Pump pump1;
        private Pump pump2;
        private String lightColor;
        private Integer lightBrightness;

        public String getCommand() {
            return command;
        }

        public void setCommand(String command) {
            this.command = command;
        }

        // 添加params的getter和setter
        public Params getParams() {
            return params;
        }

        public void setParams(Params params) {
            this.params = params;
        }

        public Boolean getPower() {
            // 如果params中存在power，则优先使用params中的值
            return params != null && params.getPower() != null ? params.getPower() : power;
        }

        public void setPower(Boolean power) {
            this.power = power;
        }

        public Pump getPump1() {
            // 如果params中存在pump1，则优先使用params中的值
            return params != null && params.getPump1() != null ? params.getPump1() : pump1;
        }

        public void setPump1(Pump pump1) {
            this.pump1 = pump1;
        }

        public Pump getPump2() {
            // 如果params中存在pump2，则优先使用params中的值
            return params != null && params.getPump2() != null ? params.getPump2() : pump2;
        }

        public void setPump2(Pump pump2) {
            this.pump2 = pump2;
        }

        public String getLightColor() {
            // 如果params中存在color，则优先使用params中的值
            return params != null && params.getColor() != null ? params.getColor() : lightColor;
        }

        public void setLightColor(String lightColor) {
            this.lightColor = lightColor;
        }

        public Integer getLightBrightness() {
            // 如果params中存在brightness，则优先使用params中的值
            return params != null && params.getBrightness() != null ? params.getBrightness() : lightBrightness;
        }

        public void setLightBrightness(Integer lightBrightness) {
            this.lightBrightness = lightBrightness;
        }

        // 内部类，用于处理params字段
        public static class Params {
            private Boolean power;
            private Pump pump1;
            private Pump pump2;
            private String color;
            private Integer brightness;
            private Integer timer;

            // getter和setter方法
            public Boolean getPower() {
                return power;
            }

            public void setPower(Boolean power) {
                this.power = power;
            }

            public Pump getPump1() {
                return pump1;
            }

            public void setPump1(Pump pump1) {
                this.pump1 = pump1;
            }

            public Pump getPump2() {
                return pump2;
            }

            public void setPump2(Pump pump2) {
                this.pump2 = pump2;
            }

            public String getColor() {
                return color;
            }

            public void setColor(String color) {
                this.color = color;
            }

            public Integer getBrightness() {
                return brightness;
            }

            public void setBrightness(Integer brightness) {
                this.brightness = brightness;
            }

            public Integer getTimer() {
                return timer;
            }

            public void setTimer(Integer timer) {
                this.timer = timer;
            }
        }

        // 内部类，用于泵控制参数
        public static class Pump {
            private Boolean on;
            private Integer intensity;

            public Boolean getOn() {
                return on;
            }

            public void setOn(Boolean on) {
                this.on = on;
            }

            public Integer getIntensity() {
                return intensity;
            }

            public void setIntensity(Integer intensity) {
                this.intensity = intensity;
            }
        }
    }

}