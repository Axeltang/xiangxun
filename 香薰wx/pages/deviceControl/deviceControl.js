// 香薰设备控制面板逻辑
const app = getApp()

Page({
  data: {
    // 设备基本信息
    deviceId: '',
    device: null,
    deviceInfo: {
      name: '智能香薰设备',
      id: 'XA0012345',
      status: 'offline' // online / offline
    },
    
    // 电源状态
    isOn: false,
    
    // 喷头强度
    intensity1: 50,
    intensity2: 50,
    
    // 灯光控制
    lightColor: '#ffffff',
    lightBrightness: 50,
    
    // 定时设置
    workTime: '09:00',
    stopTime: '21:00',
    
    // 动画状态
    animating: false,
    
    // 最后状态更新时间
    lastUpdateTime: ''
  },

  onLoad(options) {
    // 从options获取设备信息
    if (options.deviceId) {
      this.setData({
        deviceId: options.deviceId
      })
    }
    
    // 标记是否从场景模式页面跳转过来
    this.fromSceneMode = false;
    
    // 接收从场景模式页面传递的设备状态
    if (options.status) {
      try {
        const deviceStatus = JSON.parse(decodeURIComponent(options.status))
        console.log('从场景模式页面接收设备状态:', deviceStatus)
        
        // 处理嵌套结构的设备状态
        this.updateDeviceStatus(this.transformDeviceStatus(deviceStatus))
        
        // 标记是从场景模式页面跳转过来的
        this.fromSceneMode = true;
      } catch (e) {
        console.error('解析设备状态参数失败:', e)
        // 如果解析失败，再从后端加载设备信息
        if (options.deviceId) {
          this.loadDeviceInfo(options.deviceId)
        }
      }
    } else if (options.deviceId) {
      // 如果没有从场景模式页面传递状态，则从后端加载设备信息
      this.loadDeviceInfo(options.deviceId)
    }
  },

  onShow() {
    // 如果是从场景模式页面跳转过来的，不立即刷新设备状态，避免覆盖传递的状态
    if (app.globalData.isLoggedIn) {
      if (!this.fromSceneMode) {
        // 正常情况下立即刷新状态并启动轮询
        this.refreshDeviceStatus()
        this.startStatusPolling()
      } else {
        // 从场景模式页面跳转过来，不立即刷新状态和轮询
        this.fromSceneMode = false; // 重置标记
        // 延迟启动轮询，给后端足够时间更新状态
        setTimeout(() => {
          this.startStatusPolling()
        }, 10000); // 延迟10秒启动轮询
      }
    }
  },

  onHide() {
    // 页面隐藏时断开WebSocket
    this.disconnectWebSocket()
  },

  onUnload() {
    // 停止设备状态轮询
  this.stopStatusPolling()
    
    // 清理所有定时器，防止内存泄漏
    if (this.refreshTimer) {
      clearTimeout(this.refreshTimer)
      this.refreshTimer = null
    }
    
    if (this.statusUpdateTimer) {
      clearInterval(this.statusUpdateTimer)
      this.statusUpdateTimer = null
    }
    
    // 清理所有可能的定时器
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  },

  // 返回上一页
  onBack() {
    wx.navigateBack()
  },

  // 加载设备信息
  loadDeviceInfo(deviceId) {
    if (!deviceId) {
      wx.showToast({
        title: '设备ID无效',
        icon: 'none'
      })
      return
    }
    
    wx.showLoading({
      title: '加载中...',
      mask: true
    })
    
    // 从API获取设备信息
    app.request(`/device/${deviceId}/status`, 'GET')
      .then(res => {
        wx.hideLoading()
        if (res.code === 0 && res.data) {
          // 更新设备信息
          this.setData({
            device: res.data,
            deviceInfo: {
              name: res.data.deviceName || '智能香薰设备',
              id: deviceId,
              status: res.data.power ? 'online' : 'offline'
            },
            isOn: res.data.power || false,
            intensity1: res.data.pump1Intensity || 50,
            intensity2: res.data.pump2Intensity || 50,
            lightColor: res.data.lightColor || '#ffffff',
            lightBrightness: res.data.lightBrightness || 50
          })
        } else {
          wx.showToast({
            title: '获取设备信息失败',
            icon: 'none'
          })
        }
      })
      .catch(err => {
        wx.hideLoading()
        console.error('加载设备信息失败:', err)
        wx.showToast({
          title: '网络错误',
          icon: 'none'
        })
      })
  },

  // 刷新设备状态
  refreshDeviceStatus() {
    if (!this.data.deviceId) return
    
    // 从API获取最新状态
    app.request(`/device/${this.data.deviceId}/status`, 'GET')
      .then(res => {
        if (res.code === 0 && res.data) {
          this.updateDeviceStatus(res.data)
        }
      })
      .catch(err => {
        console.error('刷新设备状态失败:', err)
      })
  },

  // 启动设备状态轮询
  startStatusPolling() {
    // 如果已经在轮询，则不重复启动
    if (this.statusUpdateTimer) {
      return
    }
    
    console.log('启动设备状态轮询')
    
    // 每5秒轮询一次设备状态
    this.statusUpdateTimer = setInterval(() => {
      if (this.data.deviceId) {
        this.refreshDeviceStatus()
      }
    }, 5000)
  },
  
  // 停止设备状态轮询
  stopStatusPolling() {
    if (this.statusUpdateTimer) {
      clearInterval(this.statusUpdateTimer)
      this.statusUpdateTimer = null
      console.log('已停止设备状态轮询')
    }
  },
  
  // 转换嵌套结构的设备状态为扁平结构，同时兼容直接的扁平格式和数字类型的泵强度
  transformDeviceStatus(originalStatus) {
    const flatStatus = { ...originalStatus }
    
    // 处理power字段
    if (flatStatus.power === undefined) {
      flatStatus.power = true // 默认开启设备
    }
    
    // 处理嵌套的pump1结构、数字类型的pump1强度或直接的扁平格式
    if (flatStatus.pump1) {
      if (typeof flatStatus.pump1 === 'object') {
        // 嵌套对象格式
        flatStatus.pump1On = flatStatus.pump1.on !== undefined ? flatStatus.pump1.on : true
        flatStatus.pump1Intensity = flatStatus.pump1.intensity !== undefined ? flatStatus.pump1.intensity : 0
      } else if (typeof flatStatus.pump1 === 'number') {
        // 数字格式（直接表示强度）
        flatStatus.pump1On = true
        flatStatus.pump1Intensity = flatStatus.pump1
      }
    } else if (flatStatus.pump1Intensity !== undefined) {
      // 直接的扁平格式
      flatStatus.pump1On = true
    }
    
    // 处理嵌套的pump2结构、数字类型的pump2强度或直接的扁平格式
    if (flatStatus.pump2) {
      if (typeof flatStatus.pump2 === 'object') {
        // 嵌套对象格式
        flatStatus.pump2On = flatStatus.pump2.on !== undefined ? flatStatus.pump2.on : true
        flatStatus.pump2Intensity = flatStatus.pump2.intensity !== undefined ? flatStatus.pump2.intensity : 0
      } else if (typeof flatStatus.pump2 === 'number') {
        // 数字格式（直接表示强度）
        flatStatus.pump2On = true
        flatStatus.pump2Intensity = flatStatus.pump2
      }
    } else if (flatStatus.pump2Intensity !== undefined) {
      // 直接的扁平格式
      flatStatus.pump2On = true
    }
    
    // 处理嵌套的light结构或直接的扁平格式
    if (flatStatus.light) {
      if (typeof flatStatus.light === 'object') {
        // 嵌套对象格式
        flatStatus.lightOn = flatStatus.light.on !== undefined ? flatStatus.light.on : true
        flatStatus.lightColor = flatStatus.light.color || '#ffffff'
        flatStatus.lightBrightness = flatStatus.light.brightness !== undefined ? flatStatus.light.brightness : 50
      }
    } else {
      // 直接的扁平格式
      if (flatStatus.lightOn === undefined) {
        flatStatus.lightOn = true
      }
      if (flatStatus.lightColor === undefined) {
        flatStatus.lightColor = '#ffffff'
      }
      if (flatStatus.lightBrightness === undefined) {
        flatStatus.lightBrightness = 50
      }
    }
    
    return flatStatus
  },
  
  // 更新设备状态
  updateDeviceStatus(status) {
    // 获取当前时间
    const now = new Date()
    const lastUpdateTime = now.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
    
    // 更新页面数据
    this.setData({
      device: {
        ...this.data.device,
        ...status
      },
      deviceInfo: {
        ...this.data.deviceInfo,
        status: status.power ? 'online' : 'offline'
      },
      isOn: status.power !== undefined ? status.power : false,
      intensity1: status.pump1Intensity !== undefined ? status.pump1Intensity : this.data.intensity1,
      intensity2: status.pump2Intensity !== undefined ? status.pump2Intensity : this.data.intensity2,
      lightColor: status.lightColor !== undefined ? status.lightColor : this.data.lightColor,
      lightBrightness: status.lightBrightness !== undefined ? status.lightBrightness : this.data.lightBrightness,
      lastUpdateTime: lastUpdateTime
    })
  },

  // 电源开关切换
  onPowerToggle(e) {
    const isOn = e.detail.value
    this.setData({ isOn })
    
    // 执行电源控制API请求
    this.controlDevice('SET_POWER', { power: isOn })
  },

  // 喷头1强度调节
  onIntensityChange1(e) {
    const intensity = e.detail.value
    this.setData({ intensity1: intensity })
    
    // 执行强度调节API请求
    this.controlDevice('SET_PUMP1', { intensity: intensity })
  },

  // 喷头2强度调节
  onIntensityChange2(e) {
    const intensity = e.detail.value
    this.setData({ intensity2: intensity })
    
    // 执行强度调节API请求
    this.controlDevice('SET_PUMP2', { intensity: intensity })
  },

  // 灯光颜色点击选择
  onLightColorTap(e) {
    const color = e.currentTarget.dataset.color
    this.setData({ lightColor: color })
    
    // 执行灯光颜色控制API请求
    this.controlDevice('SET_LIGHT', { 
      color: color, 
      brightness: this.data.lightBrightness 
    })
  },

  // 灯光颜色变化（保留兼容性）
  onLightColorChange(e) {
    const colorOptions = ['#ffffff', '#ffd700', '#4fc3f7', '#9c27b0', '#2196f3', '#4caf50', '#f44336', '#ff9800']
    const colorIndex = parseInt(e.detail.value)
    const color = colorOptions[colorIndex] || '#ffffff'
    this.setData({ lightColor: color })
    
    // 执行灯光颜色控制API请求
    this.controlDevice('SET_LIGHT', { 
      color: color, 
      brightness: this.data.lightBrightness 
    })
  },

  // 灯光亮度变化
  onLightBrightnessChange(e) {
    const brightness = e.detail.value
    this.setData({ lightBrightness: brightness })
    
    // 执行灯光亮度控制API请求
    this.controlDevice('SET_LIGHT', { 
      color: this.data.lightColor, 
      brightness: brightness 
    })
  },

  // 工作时间选择
  onWorkTimeChange(e) {
    this.setData({ workTime: e.detail.value })
    this.updateTimer()
  },

  // 停止时间选择
  onStopTimeChange(e) {
    this.setData({ stopTime: e.detail.value })
    this.updateTimer()
  },

  // 更新定时器设置
  updateTimer() {
    const { workTime, stopTime } = this.data
    
    // 执行定时器更新API请求
    this.controlDevice('SET_TIMER', { workTime, stopTime })
  },

  // 设备控制通用方法
  controlDevice(command, params) {
    // 修复：确保使用正确的设备ID
    let deviceId = this.data.deviceId;
    
    // 从globalData获取deviceId作为备选
    const globalDeviceId = app.globalData.currentDeviceId;
    if (!deviceId && globalDeviceId) {
      deviceId = globalDeviceId;
      console.log('controlDevice - 从globalData获取到deviceId:', deviceId);
      this.setData({ deviceId });
    }
    
    if (!deviceId || typeof deviceId !== 'string') {
      wx.showToast({
        title: '设备ID无效',
        icon: 'none'
      })
      return
    }
    
    this.setData({ animating: true })
    
    // 构建请求参数，根据后端API格式调整
    let requestData = {
      command: command
    }
    
    // 根据不同的命令类型构建不同的参数结构
    if (command === 'SET_POWER') {
      requestData.power = params.power
    } else if (command === 'SET_PUMP1') {
      requestData.pump1 = { intensity: params.intensity }
    } else if (command === 'SET_PUMP2') {
      requestData.pump2 = { intensity: params.intensity }
    } else if (command === 'SET_LIGHT') {
      requestData.lightColor = params.color
      requestData.lightBrightness = params.brightness
    }
    
    // 发送控制请求
    app.request(`/device/${deviceId}/command`, 'POST', requestData)
      .then(res => {
        console.log('设备控制响应:', res)
        if (res.code === 0) {
          // 控制成功后立即更新页面数据
          const updateData = {}
          
          // 根据命令类型更新对应的数据
          if (command === 'SET_POWER') {
            updateData.isOn = params.power
            updateData.deviceInfo = {
              ...this.data.deviceInfo,
              status: params.power ? 'online' : 'offline'
            }
          } else if (command === 'SET_PUMP1') {
            updateData.intensity1 = params.intensity
          } else if (command === 'SET_PUMP2') {
            updateData.intensity2 = params.intensity
          } else if (command === 'SET_LIGHT') {
            updateData.lightColor = params.color
            updateData.lightBrightness = params.brightness
          }
          
          // 如果有需要更新的数据，立即更新
          if (Object.keys(updateData).length > 0) {
            this.setData(updateData)
          }
          
          wx.showToast({
            title: '操作成功',
            icon: 'success',
            duration: 1500
          })
        } else {
          wx.showToast({
            title: res.message || '操作失败',
            icon: 'none',
            duration: 1500
          })
        }
      })
      .catch(err => {
        console.error('控制设备失败:', err)
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none',
          duration: 1500
        })
      })
      .finally(() => {
        this.setData({ animating: false })
      })
  },

  // 重置设置
  onReset() {
    wx.showModal({
      title: '确认重置',
      content: '确定要重置所有设置吗？',
      success: (res) => {
        if (res.confirm) {
          this.setData({
            isOn: false,
            intensity1: 50,
            intensity2: 50,
            lightColor: '#ffffff',
            lightBrightness: 50,
            workTime: '09:00',
            stopTime: '21:00'
          })
          
          // 执行重置API请求
          this.controlDevice('RESET', {})
        }
      }
    })
  },

  // 保存设置
  onSave() {
    const { isOn, intensity1, intensity2, lightColor, lightBrightness, workTime, stopTime } = this.data
    
    // 执行保存设置API请求
    this.controlDevice('SAVE_SETTINGS', { 
      isOn, 
      intensity1, 
      intensity2, 
      lightColor, 
      lightBrightness, 
      workTime, 
      stopTime 
    })
  }
})