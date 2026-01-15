// deviceDetail.js
const app = getApp()

Page({
  data: {
    deviceId: '',
    device: null,
    isLoading: true,
    // 调试模式：跳过WebSocket连接，用于开发测试
    debugMode: true,
    // 设备控制参数
    isOn: false,
    intensity1: 50, // 第一个浓度滑条
    intensity2: 50, // 第二个浓度滑条
    timer: 0,
    timerOptions: [0, 30, 60, 120, 180, 240, 300], // 定时选项（分钟）
    // 灯光控制参数
    lightColor: '#ffffff',
    lightBrightness: 50,
    // 预设颜色选项
    presetColors: [
      { name: '白光', value: '#ffffff' },
      { name: '暖光', value: '#ffd700' },
      { name: '冷光', value: '#4fc3f7' },
      { name: '紫光', value: '#9c27b0' },
      { name: '蓝光', value: '#2196f3' },
      { name: '绿光', value: '#4caf50' },
      { name: '红光', value: '#f44336' },
      { name: '橙光', value: '#ff9800' }
    ],
    // 操作状态
    isControlling: false, // 是否正在执行控制操作
    // 状态更新时间
    lastUpdateTime: '', // 最后状态更新时间
    // 请求队列管理
    requestQueue: [] // 设备控制请求队列
  },
  
  // 应用设备状态方法，用于处理从场景模式页面传递过来的设备状态
  applyDeviceStatus(deviceStatus) {
    console.log('applyDeviceStatus - 设备状态:', deviceStatus);
    
    // 确保设备状态有效
    if (!deviceStatus || !this.data.deviceId) {
      console.error('applyDeviceStatus - 无效的设备状态或设备ID');
      return;
    }
    
    // 设置标志，表示刚刚应用了场景模式状态，避免onShow重新加载覆盖
    this.justAppliedScene = true;
    
    // 处理两种可能的数据结构：
    // 1. 嵌套结构：{ power: { on: boolean }, pump1: { on: boolean, intensity: number }, ... }
    // 2. 扁平结构：{ power: boolean, pump1On: boolean, pump1Intensity: number, ... }
    
    // 提取设备状态，优先使用扁平结构，如果不存在则从嵌套结构中提取
    const power = deviceStatus.power !== undefined ? 
      (typeof deviceStatus.power === 'object' ? deviceStatus.power.on : deviceStatus.power) : 
      (deviceStatus.pump1On || deviceStatus.pump2On || false);
      
    const pump1Intensity = deviceStatus.pump1Intensity !== undefined ? 
      deviceStatus.pump1Intensity : 
      (deviceStatus.pump1?.intensity !== undefined ? deviceStatus.pump1.intensity : 0);
      
    const pump2Intensity = deviceStatus.pump2Intensity !== undefined ? 
      deviceStatus.pump2Intensity : 
      (deviceStatus.pump2?.intensity !== undefined ? deviceStatus.pump2.intensity : 0);
      
    const lightColor = deviceStatus.lightColor !== undefined ? 
      deviceStatus.lightColor : 
      (deviceStatus.light?.color !== undefined ? deviceStatus.light.color : '#ffffff');
      
    const lightBrightness = deviceStatus.lightBrightness !== undefined ? 
      deviceStatus.lightBrightness : 
      (deviceStatus.light?.brightness !== undefined ? deviceStatus.light.brightness : 50);
    
    // 计算新的页面数据
    const newData = {
      isLoading: false,
      isOn: power,
      intensity1: pump1Intensity,
      intensity2: pump2Intensity,
      lightColor: lightColor,
      lightBrightness: lightBrightness
    };
    
    // 更新设备对象状态
    const updatedDevice = {
      ...this.data.device,
      power: newData.isOn,
      pump1Intensity: newData.intensity1,
      pump2Intensity: newData.intensity2,
      lightColor: newData.lightColor,
      lightBrightness: newData.lightBrightness,
      isConnected: true
    };
    
    // 设置页面数据
    this.setData({
      ...newData,
      device: updatedDevice,
      isLoading: false
    });
    
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    // 保存设备状态到全局，确保状态同步
    app.saveDeviceStatus(this.data.deviceId, {
      isConnected: true,
      power: newData.isOn,
      deviceName: updatedDevice.deviceName,
      deviceSn: updatedDevice.deviceSn
    });
    
    // 同步更新全局设备状态
    if (!app.globalData.devices) {
      app.globalData.devices = [];
    }
    app.globalData.devices = app.globalData.devices.map(device => {
      if (String(device.id) === String(this.data.deviceId)) {
        return updatedDevice;
      }
      return device;
    });
    
    // 保存设备状态到本地
    if (this.data.deviceId) {
      app.saveDeviceStatus(this.data.deviceId, updatedDevice);
    }
    
    // 显示应用成功提示
    wx.showToast({
      title: '场景应用成功',
      icon: 'success',
      duration: 2000
    });
  },
  
  // 防抖函数
  debounce(fn, delay) {
    let timer = null;
    return function() {
      const context = this;
      const args = arguments;
      clearTimeout(timer);
      timer = setTimeout(() => {
        fn.apply(context, args);
      }, delay);
    }
  },
  
  // 初始化防抖控制方法
  onLoad(options) {
    // 初始化请求队列和状态
    this.requestQueue = [];
    this.isProcessingRequest = false;
    
    // 为控制方法添加防抖
    this.debouncedControlDevice = this.debounce(this.controlDevice, 300);
    
    console.log('onLoad - options:', options);
    
    // 修复：确保正确获取设备ID，处理数字类型和字符串类型的ID
    let deviceId = options.id;
    // 获取设备SN，用于页面显示
    let deviceSn = options.deviceSn || '';
    
    // 检查是否是模拟设备
    const isMock = options.isMock === 'true';
    console.log('onLoad - 是否是模拟设备:', isMock);
    
    // 检查是否传递了设备状态参数
    let deviceStatus = null;
    if (options.status) {
      try {
        // 先进行URL解码，然后再解析JSON
        const decodedStatus = decodeURIComponent(options.status);
        deviceStatus = JSON.parse(decodedStatus);
        console.log('onLoad - 解析到的设备状态:', deviceStatus);
      } catch (e) {
        console.error('解析设备状态失败:', e);
        console.error('原始状态参数:', options.status);
      }
    }
    
    if (deviceId !== undefined && deviceId !== null && deviceId !== '') {
      // 确保设备ID为字符串类型，便于后续验证和使用
      deviceId = String(deviceId);
      console.log('onLoad - 设备ID:', deviceId);
      console.log('onLoad - 设备SN:', deviceSn);
      this.setData({
        deviceId: deviceId,
        deviceSn: deviceSn, // 保存设备SN用于页面显示
        isMock: isMock
      })
      
      // 如果是模拟设备，不请求API，直接使用默认数据
      if (isMock) {
        console.log('onLoad - 加载模拟设备数据');
        
        // 定义设备图片列表
        const deviceImages = [
          '/images/devices/jopeel-quimpo-FBpBzKtf3-4-unsplash.jpg',
          '/images/devices/kadarius-seegars-v1ZT8Y76hqc-unsplash.jpg',
          '/images/devices/mariana-rascao-tzXG-ELdyvk-unsplash .jpg'
        ];
        
        // 获取设备ID（优先顺序：id -> deviceId -> deviceSn）
        const deviceIdStr = String(deviceId || '');
        // 移除所有非数字字符，确保不同格式的设备ID能得到相同的数字
        const deviceNum = parseInt(deviceIdStr.replace(/\D/g, '')) || 0;
        // 使用与列表页相同的索引计算方式
        const imageIndex = deviceNum % deviceImages.length;
        
        // 创建模拟设备数据
        const mockDevice = {
          id: deviceId,
          deviceSn: deviceSn || deviceId,
          isConnected: false,
          deviceName: '香薰设备',
          image: deviceImages[imageIndex],
          power: false,
          pump1Intensity: 50,
          pump2Intensity: 50,
          lightColor: '#ffffff',
          lightBrightness: 50
        };
        
        // 设置页面数据
        this.setData({
          device: mockDevice,
          isOn: false,
          intensity1: 50,
          intensity2: 50,
          lightColor: '#ffffff',
          lightBrightness: 50,
          timer: 0,
          isLoading: false
        });
        
        // 显示提示
        wx.showToast({
          title: '当前为模拟设备',
          icon: 'none',
          duration: 2000
        });
      } else {
        // 如果传递了设备状态参数，直接应用状态，否则加载设备详情
        if (deviceStatus) {
          console.log('onLoad - 应用传递的设备状态');
          this.applyDeviceStatus(deviceStatus);
        } else {
          this.loadDeviceDetail();
        }
      }
    } else {
      console.error('onLoad - 设备ID无效:', deviceId);
      wx.showToast({
        title: '设备ID无效',
        icon: 'none'
      })
      wx.navigateBack()
    }
  },

  // 加载设备详情
  loadDeviceDetail() {
    let deviceId = this.data.deviceId;
    console.log('loadDeviceDetail - deviceId:', deviceId);
    
    // 修复：在发送请求前验证设备ID，避免无效请求
    if (!deviceId || typeof deviceId !== 'string') {
      console.error('loadDeviceDetail - 设备ID无效，无法发送请求:', deviceId);
      this.setData({
        isLoading: false
      });
      wx.showToast({
        title: '设备ID无效',
        icon: 'none'
      });
      wx.navigateBack();
      return;
    }
    
    // 修复：确保deviceId是字符串类型
    deviceId = String(deviceId);
    
    this.setData({
      isLoading: true
    })

    // 从app获取设备状态和设置
    const deviceStatus = app.getDeviceStatus(deviceId);
    const deviceSettings = app.getDeviceSettingsById(deviceId);
    
    // 修复：使用正确的API路径获取设备状态
    app.request(`/device/${deviceId}/status`, 'GET')
      .then(res => {
        console.log('设备详情:', res)
        
        // 添加更好的错误处理，特别是设备不存在的情况
        if (res.code === 404 || (res.message && res.message.includes('设备不存在'))) {
          console.error('设备不存在:', deviceId);
          wx.showModal({
            title: '设备不存在',
            content: '该设备可能已被移除或不存在，请重新选择设备。',
            showCancel: false,
            confirmText: '返回设备列表',
            success: () => {
              wx.navigateBack();
            }
          });
          return;
        }
        
        if (res.code === 0 && res.data) {
          // 从app获取本地存储的设备连接状态，确保状态一致
          // 优先使用本地保存的连接状态，只有当本地状态不存在时才使用API返回的power状态
          // 注意：如果本地状态存在，无论API返回什么，都使用本地状态，确保状态同步
          let isConnected;
          if (deviceStatus?.isConnected !== undefined) {
            isConnected = deviceStatus?.isConnected;
          } else {
            isConnected = res.data.power || false;
          }
          
          // 确保本地状态和API返回的状态一致
          // 如果本地状态存在，使用本地状态并同步到API数据中
          // 如果本地状态不存在，使用API返回的状态并保存到本地
          if (deviceStatus?.isConnected !== undefined) {
            // 本地状态存在，确保API数据与本地状态一致
            res.data.power = isConnected;
          } else {
            // 本地状态不存在，使用API返回的状态并保存到本地
            isConnected = res.data.power || false;
            app.saveDeviceStatus(deviceId, {
              isConnected: isConnected,
              power: isConnected
            });
          }
          
          // 合并设备设置，优先使用本地保存的设置，然后是API返回的设置
          const mergedSettings = {
            intensity1: deviceSettings.intensity1 || res.data.pump1Intensity || 50,
            intensity2: deviceSettings.intensity2 || res.data.pump2Intensity || 50,
            lightColor: deviceSettings.lightColor || res.data.lightColor || '#ffffff',
            lightBrightness: deviceSettings.lightBrightness || res.data.lightBrightness || 50,
            timer: deviceSettings.timer !== undefined ? deviceSettings.timer : this.data.timer
          };
          
          // 确保设备ID正确设置，优先使用URL参数中的deviceSn，然后是API返回的deviceSn，最后是deviceId
          const deviceSnFromUrl = this.data.deviceSn || '';
          const deviceIdFromApi = deviceSnFromUrl || res.data.deviceSn || res.data.deviceId || res.data.id || deviceId;
          
          // 定义设备图片列表
          const deviceImages = [
            '/images/devices/jopeel-quimpo-FBpBzKtf3-4-unsplash.jpg',
            '/images/devices/kadarius-seegars-v1ZT8Y76hqc-unsplash.jpg',
            '/images/devices/mariana-rascao-tzXG-ELdyvk-unsplash .jpg'
          ];
          
          // 使用设备ID计算固定的图片索引，确保设备列表和详情页显示相同照片
          const deviceIdStr = String(deviceId || '');
          const deviceNum = parseInt(deviceIdStr.replace(/\D/g, '')) || 0;
          const imageIndex = deviceNum % deviceImages.length;
          
          this.setData({
            device: {
              ...res.data,
              id: deviceId, // 确保设备ID正确设置（用于后端API调用）
              deviceSn: deviceIdFromApi, // 确保设备ID正确设置（用于页面显示）
              isConnected: isConnected,
              deviceName: res.data.deviceName || '香薰设备',
              image: res.data.image || deviceImages[imageIndex] // 使用固定的图片索引
            },
            isOn: isConnected, // 确保isOn状态与连接状态同步
            ...mergedSettings,
            isLoading: false
          })
          
          // 保存当前设备状态到本地，确保状态持久化
          app.saveDeviceStatus(deviceId, {
            isConnected: isConnected,
            power: this.data.isOn,
            deviceName: res.data.deviceName || '香薰设备',
            deviceSn: deviceIdFromApi
          });
          
          // 修复：确保deviceId始终正确设置
          app.globalData.currentDeviceId = deviceId;
        } else {
          // API请求失败，尝试使用本地保存的状态
          if (deviceStatus) {
            // 确保设备ID正确设置，优先使用URL参数中的deviceSn，然后是本地保存的deviceSn，最后是deviceId
          const deviceSnFromUrl = this.data.deviceSn || '';
          const deviceIdFromLocal = deviceSnFromUrl || deviceStatus.deviceSn || deviceStatus.deviceId || deviceStatus.id || deviceId;
          
          // 定义设备图片列表
          const deviceImages = [
            '/images/devices/jopeel-quimpo-FBpBzKtf3-4-unsplash.jpg',
            '/images/devices/kadarius-seegars-v1ZT8Y76hqc-unsplash.jpg',
            '/images/devices/mariana-rascao-tzXG-ELdyvk-unsplash .jpg'
          ];
          
          // 获取设备ID（优先顺序：id -> deviceId -> deviceSn）
          const deviceIdStr = String(deviceStatus.id || deviceStatus.deviceId || deviceStatus.deviceSn || deviceId || '');
          // 移除所有非数字字符，确保不同格式的设备ID能得到相同的数字
          const deviceNum = parseInt(deviceIdStr.replace(/\D/g, '')) || 0;
          // 使用与列表页相同的索引计算方式
          const imageIndex = deviceNum % deviceImages.length;
          
          this.setData({
            device: {
              ...deviceStatus,
              id: deviceId, // 确保设备ID正确设置（用于后端API调用）
              deviceSn: deviceIdFromLocal, // 确保设备ID正确设置（用于页面显示）
              isConnected: deviceStatus.isConnected || false,
              deviceName: deviceStatus.deviceName || '香薰设备',
              image: deviceStatus.image || deviceImages[imageIndex] // 使用固定的图片索引
            },
              isOn: deviceStatus.isConnected || false, // 确保isOn状态与连接状态同步
              intensity1: deviceSettings.intensity1 || 50,
              intensity2: deviceSettings.intensity2 || 50,
              lightColor: deviceSettings.lightColor || '#ffffff',
              lightBrightness: deviceSettings.lightBrightness || 50,
              timer: deviceSettings.timer !== undefined ? deviceSettings.timer : this.data.timer,
              isLoading: false
            });
          } else {
          // 没有本地状态，创建一个默认设备对象，确保设备ID正确设置
          const defaultDevice = {
            id: deviceId,
            deviceSn: deviceId,
            isConnected: false,
            deviceName: '香薰设备',
            image: '/images/devices/aroma-device.jpg' // 添加默认设备图片
          };
          
          this.setData({
            device: defaultDevice,
            isLoading: false
          })
          
          // 修复：确保deviceId始终正确设置
          app.globalData.currentDeviceId = deviceId;
            
            wx.showToast({
              title: '获取设备详情失败',
              icon: 'none'
            })
          }
        }
      })
      .catch(err => {
        console.error('加载设备详情失败:', err)
        // 网络错误，尝试使用本地保存的状态
        if (deviceStatus) {
          // 确保设备ID正确设置，优先使用URL参数中的deviceSn，然后是本地保存的deviceSn，最后是deviceId
          const deviceSnFromUrl = this.data.deviceSn || '';
          const deviceIdFromLocal = deviceSnFromUrl || deviceStatus.deviceSn || deviceStatus.deviceId || deviceStatus.id || deviceId;
          
          this.setData({
            device: {
              ...deviceStatus,
              id: deviceId, // 确保设备ID正确设置（用于后端API调用）
              deviceSn: deviceIdFromLocal, // 确保设备ID正确设置（用于页面显示）
              isConnected: deviceStatus.isConnected || false,
              deviceName: deviceStatus.deviceName || '香薰设备',
              image: deviceStatus.image || '/images/devices/aroma-device.jpg' // 添加默认设备图片
            },
            isOn: deviceStatus.isConnected || false, // 确保isOn状态与连接状态同步
            intensity1: deviceSettings.intensity1 || 50,
            intensity2: deviceSettings.intensity2 || 50,
            lightColor: deviceSettings.lightColor || '#ffffff',
            lightBrightness: deviceSettings.lightBrightness || 50,
            timer: deviceSettings.timer !== undefined ? deviceSettings.timer : this.data.timer,
            isLoading: false
          });
        } else {
          // 没有本地状态，创建一个默认设备对象，确保设备ID正确设置
          const defaultDevice = {
            id: deviceId,
            deviceSn: deviceId,
            isConnected: false,
            deviceName: '香薰设备',
            image: '/images/devices/aroma-device.jpg' // 添加默认设备图片
          };
          
          this.setData({
            device: defaultDevice,
            isOn: false, // 确保isOn状态与isConnected保持同步
            isLoading: false
          })
          
          wx.showToast({
            title: '网络错误，请重试',
            icon: 'none'
          })
        }
      })
  },

  // 开关控制 - 添加操作确认机制
  onSwitchChange(e) {
    const isOn = e.detail.value;
    const currentState = this.data.isOn;
    
    // 如果状态没有变化，直接返回
    if (isOn === currentState) {
      return;
    }
    
    // 对于关键操作（电源开关），添加确认机制
    wx.showModal({
      title: '确认操作',
      content: isOn ? '确定要开启设备电源吗？' : '确定要关闭设备电源吗？',
      success: (res) => {
        if (res.confirm) {
          // 用户确认，立即更新UI状态，提供即时反馈
          this.setData({
            isOn: isOn,
            device: {
              ...this.data.device,
              isConnected: isOn
            }
          })
          
          // 保存设备状态到全局，确保与设备列表页面同步
          const deviceId = this.data.deviceId;
          app.saveDeviceStatus(deviceId, {
            isConnected: isOn,
            power: isOn,
            deviceName: this.data.device.deviceName,
            deviceSn: this.data.device.deviceSn
          })
          
          // 然后调用控制方法，执行实际的设备控制
          this.debouncedControlDevice('SET_POWER', { power: isOn })
        } else {
          // 用户取消，恢复原状态
          this.setData({ isOn: currentState })
        }
      },
      fail: () => {
        // 调用失败，恢复原状态
        this.setData({ isOn: currentState })
      }
    })
  },

  // 保存当前设备设置到本地存储
  saveCurrentSettings() {
    const { deviceId, intensity1, intensity2, lightColor, lightBrightness, timer } = this.data;
    // 保存设备设置到app
    app.saveDeviceSettings(deviceId, {
      intensity1,
      intensity2,
      lightColor,
      lightBrightness,
      timer
    });
  },

  // 第一个浓度滑条调节
  onIntensity1Change(e) {
    const intensity1 = parseInt(e.detail.value)
    this.setData({
      intensity1: intensity1
    })
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    // 只有在设备开启时才发送指令
    if (this.data.isOn) {
      this.debouncedControlDevice('SET_POWER', { 
        power: this.data.isOn, 
        pump1: { intensity: intensity1 },
        pump2: { intensity: this.data.intensity2 }
      })
    }
  },

  // 第二个浓度滑条调节
  onIntensity2Change(e) {
    const intensity2 = parseInt(e.detail.value)
    this.setData({
      intensity2: intensity2
    })
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    // 只有在设备开启时才发送指令
    if (this.data.isOn) {
      this.debouncedControlDevice('SET_POWER', { 
        power: this.data.isOn, 
        pump1: { intensity: this.data.intensity1 },
        pump2: { intensity: intensity2 }
      })
    }
  },

  // 定时选择
  onTimerChange(e) {
    // 获取选择的索引值
    const index = parseInt(e.detail.value)
    // 从timerOptions数组中获取对应的实际定时值
    const timerValue = this.data.timerOptions[index]
    
    this.setData({
      timer: timerValue
    })
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    this.debouncedControlDevice('SET_POWER', { 
      power: this.data.isOn, 
      timer: timerValue 
    })
  },

  // 灯光颜色选择
  onColorChange(e) {
    const lightColor = e.detail.value
    this.setData({ lightColor: lightColor })
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    // 只有在设备开启时才发送指令
    if (this.data.isOn) {
      this.debouncedControlDevice('SET_LIGHT', { 
        color: lightColor,
        brightness: this.data.lightBrightness 
      })
    }
  },
  
  // 预设颜色选择
  onPresetColorSelect(e) {
    const colorValue = e.currentTarget.dataset.color;
    this.setData({ lightColor: colorValue })
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    // 只有在设备开启时才发送指令
    if (this.data.isOn) {
      this.debouncedControlDevice('SET_LIGHT', { 
        color: colorValue,
        brightness: this.data.lightBrightness 
      })
    }
  },

  // 灯光亮度调节
  onBrightnessChange(e) {
    const lightBrightness = parseInt(e.detail.value)
    this.setData({ lightBrightness: lightBrightness })
    // 保存设备设置到本地存储
    this.saveCurrentSettings();
    
    // 只有在设备开启时才发送指令
    if (this.data.isOn) {
      this.debouncedControlDevice('SET_LIGHT', { 
        color: this.data.lightColor,
        brightness: lightBrightness 
      })
    }
  },

  // 请求队列管理
  requestQueue: [],
  isProcessingRequest: false,
  
  // 模拟控制响应（用于模拟设备）
  simulateControlResponse(command, params) {
    console.log('模拟控制响应:', command, params);
    
    // 根据不同的命令类型更新本地状态
    if (command === 'SET_POWER') {
      // 更新电源状态
      this.setData({
        isOn: params.power,
        device: {
          ...this.data.device,
          isConnected: params.power
        }
      });
      
      // 显示操作成功提示
      wx.showToast({
        title: params.power ? '设备已开启（模拟）' : '设备已关闭（模拟）',
        icon: 'success',
        duration: 800
      });
    } else if (command === 'SET_LIGHT') {
      // 更新灯光状态
      this.setData({
        lightColor: params.color || this.data.lightColor,
        lightBrightness: params.brightness || this.data.lightBrightness
      });
      
      wx.showToast({
        title: '灯光设置已更新（模拟）',
        icon: 'success',
        duration: 800
      });
    } else if (command === 'SET_PUMP') {
      // 更新香薰强度
      if (params.pump === 1) {
        this.setData({
          intensity1: params.intensity
        });
      } else if (params.pump === 2) {
        this.setData({
          intensity2: params.intensity
        });
      }
      
      wx.showToast({
        title: '香薰强度已调整（模拟）',
        icon: 'success',
        duration: 800
      });
    }
    
    // 保存当前设备设置到本地存储
    this.saveCurrentSettings();
  },

  // 控制设备 - 实现请求队列管理，增强错误处理
  controlDevice(command, params) {
    // 检查是否是模拟设备，如果是则不发送实际控制命令
    if (this.data.isMock) {
      console.log('模拟设备，不发送实际控制命令:', command, params);
      
      // 模拟控制响应
      this.simulateControlResponse(command, params);
      return;
    }
    
    let deviceId = this.data.deviceId;
    console.log('controlDevice - 页面deviceId:', deviceId);
    
    // 修复：获取正确的设备ID，确保其始终有效
    const globalDeviceId = app.globalData.currentDeviceId;
    console.log('controlDevice - globalData中的deviceId:', globalDeviceId);
    
    if (globalDeviceId && typeof globalDeviceId === 'string' && globalDeviceId.trim() !== '') {
      // 优先使用globalData中的deviceId，确保它是最新的
      deviceId = globalDeviceId;
      console.log('controlDevice - 优先使用globalData中的deviceId:', deviceId);
      this.setData({ deviceId });
    } else if (!deviceId || typeof deviceId !== 'string' || deviceId.trim() === '') {
      // 如果globalData中也没有有效的deviceId，记录错误并返回
      console.error('controlDevice - 无法获取有效的设备ID，页面ID:', this.data.deviceId, '全局ID:', globalDeviceId);
      
      wx.showModal({
        title: '设备控制失败',
        content: '设备ID无效，请重新选择设备',
        showCancel: false,
        confirmText: '返回设备列表',
        success: () => {
          wx.navigateBack();
        }
      });
      return;
    }
    
    // 确保设备ID是字符串类型且不为空
    deviceId = String(deviceId).trim();
    if (!deviceId) {
      console.error('controlDevice - 设备ID为空字符串');
      wx.showModal({
        title: '设备控制失败',
        content: '设备ID无效，请重新选择设备',
        showCancel: false,
        confirmText: '返回设备列表',
        success: () => {
          wx.navigateBack();
        }
      });
      return;
    }
    
    console.log('controlDevice - 最终使用的deviceId:', deviceId);
    
    // 保存操作前的状态，用于失败时回滚
    const prevState = {
      isOn: this.data.isOn,
      intensity1: this.data.intensity1,
      intensity2: this.data.intensity2,
      lightColor: this.data.lightColor,
      lightBrightness: this.data.lightBrightness,
      timer: this.data.timer,
      deviceIsConnected: this.data.device?.isConnected || false
    };
    
    // 增强错误处理：检查设备是否存在
    // 先检查本地是否有设备信息
    const deviceStatus = app.getDeviceStatus(deviceId);
    if (!deviceStatus && !this.data.device) {
      console.error('controlDevice - 设备不存在，本地无设备信息:', deviceId);
      wx.showModal({
        title: '设备控制失败',
        content: '设备不存在或已被移除，请重新选择设备',
        showCancel: false,
        confirmText: '返回设备列表',
        success: () => {
          wx.navigateBack();
        }
      });
      return;
    }
    
    // 将请求添加到队列，包含设备存在性检查标记
    this.requestQueue.push({ 
      command, 
      params, 
      prevState,
      deviceId: deviceId,
      timestamp: Date.now(),
      deviceExists: true // 标记设备已通过本地检查
    });
    
    // 处理请求队列
    this.processRequestQueue();
  },
  
  // 处理请求队列
  processRequestQueue() {
    // 如果正在处理请求或队列为空，则直接返回
    if (this.isProcessingRequest || this.requestQueue.length === 0) {
      return;
    }
    
    // 标记为正在处理请求
    this.isProcessingRequest = true;
    this.setData({ isControlling: true });
    
    // 获取队列中的第一个请求
    const request = this.requestQueue.shift();
    const { command, params, prevState, deviceId: requestDeviceId } = request;
    
    // 修复：优先使用请求中的设备ID，确保其始终有效
    let deviceId = requestDeviceId || this.data.deviceId;
    
    // 从globalData获取deviceId作为备选
    const globalDeviceId = app.globalData.currentDeviceId;
    if (globalDeviceId && typeof globalDeviceId === 'string' && globalDeviceId.trim() !== '') {
      // 优先使用globalData中的deviceId，确保它是最新的
      deviceId = globalDeviceId;
      console.log('processRequestQueue - 优先使用globalData中的deviceId:', deviceId);
      this.setData({ deviceId });
    } else if (!deviceId || typeof deviceId !== 'string' || deviceId.trim() === '') {
      // 如果globalData中也没有有效的deviceId，记录错误并返回
      console.error('processRequestQueue - 无法获取有效的设备ID，页面ID:', this.data.deviceId, '请求ID:', requestDeviceId, '全局ID:', globalDeviceId);
      this.isProcessingRequest = false;
      this.setData({ isControlling: false });
      this.rollbackState(prevState);
      
      // 显示明确的错误提示
      wx.showToast({
        title: '设备ID无效，请重新选择设备',
        icon: 'none',
        duration: 2000
      });
      
      // 延迟返回设备列表页面
      setTimeout(() => {
        wx.navigateBack();
      }, 2000);
      return;
    }
    
    // 确保设备ID是字符串类型且不为空
    deviceId = String(deviceId).trim();
    if (!deviceId) {
      console.error('processRequestQueue - 设备ID为空字符串');
      this.isProcessingRequest = false;
      this.setData({ isControlling: false });
      this.rollbackState(prevState);
      
      wx.showToast({
        title: '设备ID无效，请重新选择设备',
        icon: 'none',
        duration: 2000
      });
      return;
    }
    
    console.log('处理请求队列 - 当前请求:', request);
    console.log('处理请求队列 - 最终使用的deviceId:', deviceId);
    
    // 转换请求格式，使其与后端期望的格式匹配
    // 后端期望的是包含command、power、pump1、pump2、lightColor、lightBrightness等字段的对象
    let commandRequest = {
      command: command,
      power: this.data.isOn,
      pump1: {
        intensity: this.data.intensity1
      },
      pump2: {
        intensity: this.data.intensity2
      },
      lightColor: this.data.lightColor,
      lightBrightness: this.data.lightBrightness
    };
    
    // 记录是否是电源开关操作（通过判断params中是否包含power字段，且power值与操作前状态不同）
    const isPowerToggle = command === 'SET_POWER' && 
                          params.power !== undefined && 
                          params.power !== prevState.isOn;
    
    // 根据不同的命令类型调整参数
    if (command === 'SET_POWER') {
      commandRequest.power = params.power;
      if (params.timer !== undefined) {
        commandRequest.timer = params.timer;
      }
    } else if (command === 'SET_LIGHT') {
      commandRequest.lightColor = params.color;
      commandRequest.lightBrightness = params.brightness;
    }
    
    console.log('发送给后端的请求:', commandRequest);
    
    // 执行请求
    app.request(`/device/${deviceId}/command`, 'POST', commandRequest)
      .then(res => {
        console.log('设备控制响应:', res);
        
        // 检查响应是否成功
        if (res && res.code === 0) {
          // 根据不同的命令类型更新本地状态
          if (command === 'SET_POWER') {
            // 更新电源状态
            const updateData = {
              isOn: params.power !== undefined ? params.power : this.data.isOn,
              device: {
                ...this.data.device,
                isConnected: params.power !== undefined ? params.power : this.data.device?.isConnected || false
              }
            };
            
            // 如果是浓度调节请求，更新浓度值
            if (params.pump1?.intensity !== undefined) {
              updateData.intensity1 = params.pump1.intensity;
            }
            if (params.pump2?.intensity !== undefined) {
              updateData.intensity2 = params.pump2.intensity;
            }
            
            // 如果是定时设置请求，更新定时值
            if (params.timer !== undefined) {
              updateData.timer = params.timer;
            }
            
            this.setData(updateData);
            
            // 更新app的全局设备状态
            app.saveDeviceStatus(deviceId, {
              isConnected: updateData.isOn,
              power: updateData.isOn,
              deviceName: this.data.device.deviceName,
              deviceSn: this.data.device.deviceSn
            });
            
            // 显示操作成功提示
            let toastTitle = '';
            if (params.power !== undefined) {
              toastTitle = params.power ? '设备已开启' : '设备已关闭';
            } else if (params.pump1?.intensity !== undefined || params.pump2?.intensity !== undefined) {
              toastTitle = '香薰强度已调整';
            } else if (params.timer !== undefined) {
              toastTitle = '定时设置已更新';
            } else {
              toastTitle = '设置已更新';
            }
            
            wx.showToast({
              title: toastTitle,
              icon: 'success',
              duration: 800
            });
          } else if (command === 'SET_LIGHT') {
            // 更新灯光状态
            this.setData({
              lightColor: params.color || this.data.lightColor,
              lightBrightness: params.brightness || this.data.lightBrightness
            });
            
            wx.showToast({
              title: '灯光设置已更新',
              icon: 'success',
              duration: 800
            });
          }
          
          // 保存当前设备设置到本地存储
          this.saveCurrentSettings();
        } else {
          // 请求失败
          console.error('设备控制失败:', res);
          
          // 检查是否是浓度调节请求，如果是，则不回滚浓度值
          const isIntensityAdjustment = command === 'SET_POWER' && 
                                       (params.pump1?.intensity !== undefined || 
                                        params.pump2?.intensity !== undefined);
          
          // 检查是否是灯光调节请求，如果是，则不回滚灯光设置
          const isLightAdjustment = command === 'SET_LIGHT';
          
          // 只有非浓度和非灯光调节请求才回滚状态
          if (!isIntensityAdjustment && !isLightAdjustment) {
            this.rollbackState(prevState);
          }
          
          // 特殊处理"设备不存在"错误
          if (res && (res.code === 1 || res.code === 404) && res.message && res.message.includes('设备不存在')) {
            console.error('设备不存在错误，设备ID可能无效:', deviceId);
            wx.showModal({
              title: '设备控制失败',
              content: '设备不存在或已被移除，请重新选择设备。是否返回设备列表？',
              confirmText: '返回列表',
              cancelText: '留在当前页',
              success: (modalRes) => {
                if (modalRes.confirm) {
                  wx.navigateBack();
                }
              }
            });
          } else {
            // 其他错误
            wx.showToast({
              title: res?.message || '操作失败',
              icon: 'none',
              duration: 1200
            });
          }
        }
      })
      .catch(err => {
        console.error('控制设备失败:', err);
        
        // 检查是否是浓度调节请求，如果是，则不回滚浓度值
        const isIntensityAdjustment = command === 'SET_POWER' && 
                                     (params.pump1?.intensity !== undefined || 
                                      params.pump2?.intensity !== undefined);
        
        // 检查是否是灯光调节请求，如果是，则不回滚灯光设置
        const isLightAdjustment = command === 'SET_LIGHT';
        
        // 只有非浓度和非灯光调节请求才回滚状态
        if (!isIntensityAdjustment && !isLightAdjustment) {
          this.rollbackState(prevState);
        }
        
        // 网络错误提示
        wx.showToast({
          title: '网络错误',
          icon: 'none',
          duration: 1200
        });
      })
      .finally(() => {
        // 标记为请求处理完成
        this.isProcessingRequest = false;
        this.setData({ isControlling: false });
        
        // 继续处理队列中的下一个请求
        this.processRequestQueue();
      });
  },
  
  // 状态回滚机制
  rollbackState(prevState) {
    console.log('回滚状态至:', prevState);
    
    // 确保prevState是有效对象
    if (!prevState || typeof prevState !== 'object') {
      console.error('rollbackState - 无效的prevState:', prevState);
      return;
    }
    
    try {
      this.setData({
        isOn: prevState.isOn !== undefined ? prevState.isOn : this.data.isOn,
        intensity1: prevState.intensity1 !== undefined ? prevState.intensity1 : this.data.intensity1,
        intensity2: prevState.intensity2 !== undefined ? prevState.intensity2 : this.data.intensity2,
        lightColor: prevState.lightColor !== undefined ? prevState.lightColor : this.data.lightColor,
        lightBrightness: prevState.lightBrightness !== undefined ? prevState.lightBrightness : this.data.lightBrightness,
        timer: prevState.timer !== undefined ? prevState.timer : this.data.timer,
        device: {
          ...this.data.device,
          isConnected: prevState.deviceIsConnected !== undefined ? prevState.deviceIsConnected : this.data.device?.isConnected || false
        }
      });
      
      // 同步更新全局设备状态
      let deviceId = this.data.deviceId;
      deviceId = String(deviceId || '').trim();
      
      if (deviceId) {
        app.saveDeviceStatus(deviceId, {
          isConnected: prevState.deviceIsConnected !== undefined ? prevState.deviceIsConnected : this.data.device?.isConnected || false,
          power: prevState.isOn !== undefined ? prevState.isOn : this.data.isOn,
          deviceName: this.data.device?.deviceName || '',
          deviceSn: this.data.device?.deviceSn || ''
        });
      }
      
      console.log('状态回滚完成');
    } catch (error) {
      console.error('状态回滚失败:', error);
    }
  },

  // 更新本地设备状态
  updateLocalStatus(params) {
    console.log('updateLocalStatus - 开始更新本地状态，参数:', params);
    
    const device = {
      ...this.data.device,
      ...params
    }
    
    // 获取当前设备ID并确保是字符串类型
    let deviceId = this.data.deviceId;
    deviceId = String(deviceId || '').trim();
    console.log('updateLocalStatus - 当前设备ID:', deviceId);
    console.log('updateLocalStatus - 更新后的设备状态:', device);
    
    this.setData({
      device: device
    })
    
    // 保存设备状态到全局，确保与设备列表页面同步
    if (deviceId) {
      console.log('updateLocalStatus - 保存状态到全局，设备ID:', deviceId);
      app.saveDeviceStatus(deviceId, {
        isConnected: device.isConnected || false,
        power: device.power || false,
        deviceName: device.deviceName,
        deviceSn: device.deviceSn
      });
      console.log('updateLocalStatus - 状态已保存到全局');
    }
  },

  // 返回设备列表
  onBackToDeviceList() {
    // 断开WebSocket连接
    this.disconnectWebSocket()
    wx.navigateBack()
  },
  
  // 下拉刷新
  onPullDownRefresh() {
    this.loadDeviceDetail()
    wx.stopPullDownRefresh()
  },

  // 连接WebSocket
  connectWebSocket() {
    // 严格验证设备ID
    let deviceId = this.data.deviceId;
    deviceId = String(deviceId || '').trim();
    console.log('connectWebSocket - deviceId:', deviceId);
    
    if (!deviceId) {
      console.error('WebSocket连接失败：设备ID无效', deviceId);
      return;
    }
    
    // 检查是否已达最大重试次数，如果是则不再尝试
    if (this.reachedMaxRetries) {
      console.log('已达最大重试次数，不再尝试连接')
      return
    }
    
    // 断开可能存在的旧连接
    this.disconnectWebSocket()
    
    // 从app.js获取API基础URL并转换为WebSocket URL
    const apiBaseUrl = app.globalData.apiBaseUrl || 'http://localhost:8090/api'
    console.log('apiBaseUrl:', apiBaseUrl)
    
    // 确保URL格式正确，避免重复添加/api
    let wsBaseUrl = apiBaseUrl.replace('http://', 'ws://').replace('https://', 'wss://')
    console.log('wsBaseUrl:', wsBaseUrl)
    
    // 构建完整的WebSocket URL，确保格式正确
    const wsFullUrl = `${wsBaseUrl}/device/${deviceId}/status`
    console.log('尝试连接WebSocket:', wsFullUrl)
    
    // 再次验证URL中没有undefined
    if (wsFullUrl.includes('undefined')) {
      console.error('WebSocket URL包含undefined，连接失败:', wsFullUrl)
      return
    }
    
    // 创建新的WebSocket连接
    this.webSocket = wx.connectSocket({
      url: wsFullUrl,
      success: () => {
        console.log('WebSocket连接创建成功')
      },
      fail: (err) => {
        console.error('WebSocket连接创建失败:', err)
        // 添加错误提示
        wx.showToast({
          title: '设备连接失败',
          icon: 'none'
        })
        // 处理连接失败
        this.handleWebSocketFailure()
      }
    })
    
    // 监听WebSocket打开
    this.webSocket.onOpen(() => {
      console.log('WebSocket连接已打开')
      // 连接成功，重置重试计数
      this.reconnectAttempts = 0
      this.reachedMaxRetries = false
      // 连接成功提示
      wx.showToast({
        title: '设备连接成功',
        icon: 'success'
      })
    })
    
    // 监听WebSocket消息
    this.webSocket.onMessage((res) => {
      try {
        const message = JSON.parse(res.data)
        console.log('收到设备状态更新:', message)
        
        // 提取设备状态数据
        const deviceStatus = message.data || message
        
        // 更新设备状态
        this.updateDeviceStatus(deviceStatus)
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    })
    
    // 监听WebSocket错误
    this.webSocket.onError((error) => {
      console.error('WebSocket连接错误:', error)
      // 处理连接错误
      this.handleWebSocketFailure()
    })
    
    // 监听WebSocket关闭
    this.webSocket.onClose((res) => {
      console.log('WebSocket连接已关闭:', res)
      // 修复：添加自动重连机制
      if (!this.isUnloading) {
        wx.showToast({
          title: '设备连接已断开',
          icon: 'none'
        })
        // 处理连接关闭
        this.handleWebSocketFailure()
      }
    })
  },
  
  /**
   * 统一处理WebSocket连接失败
   */
  handleWebSocketFailure() {
    // 检查是否为调试模式，调试模式下不进行重试和提示
    const debugMode = this.data.debugMode
    if (debugMode) {
      console.log('调试模式：WebSocket连接失败，跳过重试和提示')
      return
    }
    
    // 确保只执行一次重试逻辑，避免onError和onClose同时触发导致重复重试
    if (this.isHandlingFailure) {
      return
    }
    
    this.isHandlingFailure = true
    
    // 使用setTimeout确保在事件循环的下一个周期执行，避免同步执行导致的问题
    setTimeout(() => {
      try {
        // 初始化重试计数
        if (this.reconnectAttempts === undefined) {
          this.reconnectAttempts = 0
        }
        
        // 增加重试计数
        this.reconnectAttempts++
        console.log('WebSocket连接失败，重试次数:', this.reconnectAttempts)
        
        // 设置最大重试次数
        const maxRetries = 3 // 减少重试次数，避免频繁提示
        
        if (this.reconnectAttempts < maxRetries) {
          // 未达最大重试次数，继续重试
          // 只在控制台打印日志，不弹出提示
          console.log(`WebSocket连接失败，${this.reconnectAttempts}/${maxRetries}次重试中`)
          
          // 5秒后重试连接
          setTimeout(() => {
            this.connectWebSocket()
          }, 5000)
        } else {
          // 已达最大重试次数，停止重试
          console.log('已达最大重试次数，停止WebSocket连接重试')
          // 只在控制台打印日志，不弹出提示
          console.log('设备连接失败，已达最大重试次数')
          // 标记已达最大重试次数，避免重复尝试
          this.reachedMaxRetries = true
        }
      } catch (error) {
        console.error('处理WebSocket连接失败时发生错误:', error)
      } finally {
        // 重置处理状态，允许下次处理
        this.isHandlingFailure = false
      }
    }, 0)
  },
  
  // 跳转到场景模式页面
  navigateToSceneMode() {
    let deviceId = this.data.deviceId;
    const deviceSn = this.data.device.deviceSn || deviceId;
    
    // 修复：确保设备ID是字符串类型
    deviceId = String(deviceId || '').trim();
    
    // 修复：确保传递正确的设备ID到场景模式页面
    if (!deviceId) {
      console.error('navigateToSceneMode - 设备ID无效:', deviceId);
      wx.showToast({
        title: '设备ID无效',
        icon: 'none'
      });
      return;
    }
    
    // 修复：保存当前设备ID到globalData，以便从场景模式返回时使用
    app.globalData.currentDeviceId = deviceId;
    
    wx.navigateTo({
      url: `/pages/sceneMode/sceneMode?deviceId=${deviceId}&deviceSn=${deviceSn}`
    });
  },
  
  // 断开WebSocket
  disconnectWebSocket() {
    if (this.webSocket) {
      wx.closeSocket()
      this.webSocket = null
    }
  },
  
  // 更新设备状态
  updateDeviceStatus(status) {
    console.log('updateDeviceStatus - 开始更新设备状态');
    console.log('updateDeviceStatus - 接收到的状态数据:', status);
    
    // 获取当前设备ID并确保是字符串类型
    let deviceId = this.data.deviceId;
    deviceId = String(deviceId || '').trim();
    console.log('updateDeviceStatus - 当前设备ID:', deviceId);
    
    if (!deviceId) {
      console.error('updateDeviceStatus - 设备ID无效:', deviceId);
      return;
    }
    
    // 获取当前时间，格式化为YYYY-MM-DD HH:mm:ss
    const now = new Date();
    const lastUpdateTime = now.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    });
    
    // 修复：正确映射DeviceStatus实体的字段名
    const updatedDevice = {
      ...this.data.device,
      ...status,
      isConnected: status.power || false // 确保isConnected与power状态同步
    };
    
    console.log('updateDeviceStatus - 更新后的设备对象:', updatedDevice);
    
    this.setData({
      device: updatedDevice,
      isOn: status.power || false,
      intensity1: status.pump1Intensity || 50,
      intensity2: status.pump2Intensity || 50,
      lightColor: status.lightColor || '#ffffff',
      lightBrightness: status.lightBrightness || 50,
      lastUpdateTime: lastUpdateTime
    });
    
    // 保存设备状态到全局，确保与设备列表页面同步
    const globalStatus = {
      isConnected: status.power || false,
      power: status.power || false,
      deviceName: this.data.device.deviceName,
      deviceSn: this.data.device.deviceSn
    };
    
    console.log('updateDeviceStatus - 保存到全局的状态:', globalStatus);
    app.saveDeviceStatus(deviceId, globalStatus);
    
    // 添加状态更新的视觉反馈
    this.setData({ isStatusUpdating: true });
    setTimeout(() => {
      this.setData({ isStatusUpdating: false });
    }, 500);
    
    console.log('updateDeviceStatus - 状态更新完成');
  },
  
  // 页面显示时连接WebSocket
  onShow() {
    this.isUnloading = false
    // 重置重试状态，允许重新尝试连接
    this.reconnectAttempts = 0
    this.reachedMaxRetries = false
    this.isHandlingFailure = false
    
    // 修复：如果刚刚应用了场景模式状态，不要重新加载设备详情，避免覆盖
    if (this.justAppliedScene) {
      console.log('onShow - 刚刚应用了场景模式状态，跳过重新加载设备详情');
      // 重置标志，以便下次显示页面时正常加载
      this.justAppliedScene = false;
      
      // 连接WebSocket以获取后续状态更新
      const debugMode = this.data.debugMode;
      if (!debugMode) {
        this.connectWebSocket();
      } else {
        console.log('调试模式：跳过WebSocket连接');
      }
      return;
    }
    
    // 每次显示页面时刷新设备详情，确保状态同步
    let deviceId = this.data.deviceId
    const debugMode = this.data.debugMode
    console.log('onShow - 初始页面deviceId:', deviceId)
    console.log('onShow - debugMode:', debugMode)
    
    // 修复：从场景模式返回时，从globalData获取deviceId
    const globalDeviceId = app.globalData.currentDeviceId
    console.log('onShow - globalData中的deviceId:', globalDeviceId)
    
    // 优先使用globalData中的设备ID，确保从其他页面返回时能正确恢复
    if (globalDeviceId && String(globalDeviceId).trim() !== '') {
      deviceId = String(globalDeviceId).trim()
      console.log('onShow - 从globalData获取到有效deviceId:', deviceId)
      this.setData({ deviceId })
    } else if (!deviceId || String(deviceId).trim() === '') {
      // 如果页面和globalData中都没有有效的设备ID，显示错误并返回
      console.error('onShow - 无法获取有效的设备ID，页面ID:', this.data.deviceId, '全局ID:', globalDeviceId)
      wx.showModal({
        title: '设备加载失败',
        content: '设备ID无效，请重新选择设备',
        showCancel: false,
        confirmText: '返回设备列表',
        success: () => {
          wx.navigateBack()
        }
      })
      return
    }
    
    // 确保设备ID是字符串类型且不为空
    deviceId = String(deviceId).trim()
    if (!deviceId) {
      console.error('onShow - 设备ID为空字符串')
      wx.showModal({
        title: '设备加载失败',
        content: '设备ID无效，请重新选择设备',
        showCancel: false,
        confirmText: '返回设备列表',
        success: () => {
          wx.navigateBack()
        }
      })
      return
    }
    
    console.log('onShow - 最终使用的deviceId:', deviceId)
    
    // 立即从本地存储加载设备状态，确保状态同步
    const deviceStatus = app.getDeviceStatus(deviceId);
    const deviceSettings = app.getDeviceSettingsById(deviceId);
    
    if (deviceStatus) {
      // 从本地存储更新设备状态，确保页面显示最新状态
      this.setData({
        device: {
          ...this.data.device,
          id: deviceId, // 确保设备ID正确设置
          deviceSn: this.data.deviceSn || deviceStatus.deviceSn || deviceId,
          isConnected: deviceStatus.isConnected || false
        },
        isOn: deviceStatus.power || false
      });
    }
    
    // 然后调用loadDeviceDetail方法，从API获取最新状态
    this.loadDeviceDetail()
    
    // 只有在非调试模式下才连接WebSocket
    if (!debugMode) {
      this.connectWebSocket()
    } else {
      console.log('调试模式：跳过WebSocket连接')
    }
  },
  
  // 页面隐藏时断开WebSocket
  onHide() {
    this.isUnloading = true
    const debugMode = this.data.debugMode
    if (!debugMode) {
      this.disconnectWebSocket()
    }
  },

  // 页面卸载时断开WebSocket
  onUnload() {
    this.isUnloading = true
    const debugMode = this.data.debugMode
    if (!debugMode) {
      this.disconnectWebSocket()
    }
  }
})