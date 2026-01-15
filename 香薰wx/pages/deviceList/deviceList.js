// deviceList.js
const app = getApp()

Page({
  data: {
    devices: [],
    filteredDevices: [],
    isLoading: true,
    hasDevices: false,
    isRefreshing: false,
    activeFilter: 'all',
    searchKeyword: ''
  },

  onLoad() {
    this.loadDevices()
  },

  onShow() {
    console.log('deviceList onShow - 页面显示')
    
    // 检查登录状态
    if (app.globalData.isLoggedIn) {
      console.log('deviceList onShow - 用户已登录，加载设备列表')
      this.loadDevices()
    } else {
      // 检查本地存储的token
      const token = wx.getStorageSync('token')
      console.log('deviceList onShow - 未登录，检查本地token:', !!token)
      
      if (token) {
        console.log('deviceList onShow - 发现本地token，设置登录状态并加载设备列表')
        // 设置全局登录状态
        app.globalData.isLoggedIn = true
        this.loadDevices()
      } else {
        console.log('deviceList onShow - 未找到token，不加载设备列表')
        // 未登录，不加载设备列表
        this.setData({
          devices: [],
          filteredDevices: [],
          hasDevices: false,
          isLoading: false
        })
      }
    }
  },

  // 加载设备列表
  loadDevices() {
    this.setData({
      isLoading: true
    })

    // 添加调试日志
    console.log('deviceList loadDevices - 开始加载设备列表')
    console.log('deviceList loadDevices - isLoggedIn:', app.globalData.isLoggedIn)
    console.log('deviceList loadDevices - token exists:', !!wx.getStorageSync('token'))

    app.request('/device/list', 'GET')
      .then(res => {
        console.log('deviceList loadDevices - API响应:', res)
        
        let deviceList = []
        
        // 定义设备图片列表
        const deviceImages = [
          '/images/devices/jopeel-quimpo-FBpBzKtf3-4-unsplash.jpg',
          '/images/devices/kadarius-seegars-v1ZT8Y76hqc-unsplash.jpg',
          '/images/devices/mariana-rascao-tzXG-ELdyvk-unsplash.jpg'
        ]

        // 只有当后端返回了设备数据时，才使用后端数据
        if (res.code === 0 && res.data && res.data.length > 0) {
          console.log('deviceList loadDevices - 后端返回设备数据:', res.data)
          deviceList = res.data.map((device) => {
            // 获取设备ID（优先顺序：id -> deviceId -> deviceSn）
            const deviceIdStr = String(device.id || device.deviceId || device.deviceSn || '');
            // 移除所有非数字字符，确保不同格式的设备ID能得到相同的数字
            const deviceNum = parseInt(deviceIdStr.replace(/\D/g, '')) || 0;
            // 使用与详情页相同的索引计算方式
            const imageIndex = deviceNum % deviceImages.length;
            
            return Object.assign({}, device, {
              image: device.image || deviceImages[imageIndex], // 使用固定的图片索引
              fromAPI: true // 标记设备来自API
            });
          });
          
          // 从app获取设备连接状态，确保状态一致
          const deviceStates = app.getDeviceStates()
          
          // 合并本地连接状态到设备列表
          const updatedDevices = deviceList.map(device => {
            // 确保设备ID为字符串类型，保持与设备详情页面一致
            const deviceId = String(device.id || device.deviceSn || '');
            // 优先使用本地状态，确保与设备详情页面的状态一致
            const localDeviceStatus = deviceStates[deviceId];
            // 从本地状态获取连接状态，默认使用后端返回的状态
            const isConnected = localDeviceStatus?.isConnected !== undefined ? localDeviceStatus?.isConnected : device.isConnected || false;
            
            // 更新设备状态，确保状态一致
            return Object.assign({}, device, {
              isConnected: isConnected
            })
          })
          
          // 过滤设备列表
          const filteredDevices = this.filterDevicesData(updatedDevices)
          
          console.log('deviceList loadDevices - 更新后的设备列表:', updatedDevices)
          console.log('deviceList loadDevices - 过滤后的设备列表:', filteredDevices)
          
          // 合并setData调用，减少重渲染
          this.setData({
            devices: updatedDevices,
            filteredDevices: filteredDevices,
            hasDevices: updatedDevices.length > 0,
            isLoading: false,
            isRefreshing: false
          })
        } else {
          console.log('deviceList loadDevices - 后端没有返回设备数据或返回空列表')
          // 后端没有返回设备数据，显示空列表
          this.setData({
            devices: [],
            filteredDevices: [],
            hasDevices: false,
            isLoading: false,
            isRefreshing: false
          })
          
          // 显示提示信息
          wx.showToast({
            title: '暂无设备，请添加设备',
            icon: 'none',
            duration: 2000
          })
        }
      })
      .catch(err => {
        console.error('deviceList loadDevices - 加载设备列表失败:', err)
        
        // 请求失败时显示空列表，不使用模拟数据
        this.setData({
          devices: [],
          filteredDevices: [],
          hasDevices: false,
          isLoading: false,
          isRefreshing: false
        })
        
        // 显示错误提示
        wx.showToast({
          title: '加载设备列表失败',
          icon: 'none',
          duration: 2000
        })
      })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.setData({
      isRefreshing: true
    })
    this.loadDevices()
    setTimeout(() => {
      wx.stopPullDownRefresh()
    }, 500)
  },

  // 设备详情
  onDeviceTap(e) {
    const device = e.currentTarget.dataset.device
    // 同时传递id和deviceSn字段，id用于后端API调用，deviceSn用于页面显示
    const deviceId = device.id || ''
    const deviceSn = device.deviceSn || ''
    
    // 检查设备是否来自后端API（而不是模拟数据）
    const isFromAPI = device.fromAPI || false;
    
    // 保存当前设备ID到globalData，确保其他页面可以使用
    app.globalData.currentDeviceId = deviceId;
    console.log('onDeviceTap - 保存设备ID到globalData:', deviceId);
    console.log('onDeviceTap - 设备是否来自API:', isFromAPI);
    
    // 如果设备不是来自API，显示提示
    if (!isFromAPI) {
      wx.showModal({
        title: '提示',
        content: '该设备是模拟数据，无法进行实际控制。是否继续查看？',
        confirmText: '继续查看',
        cancelText: '取消',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({
              url: `/pages/deviceDetail/deviceDetail?id=${deviceId}&deviceSn=${deviceSn}&isMock=true`
            })
          }
        }
      });
    } else {
      wx.navigateTo({
        url: `/pages/deviceDetail/deviceDetail?id=${deviceId}&deviceSn=${deviceSn}`
      })
    }
  },

  // 添加设备
  onAddDevice() {
    wx.navigateTo({
      url: '/pages/addDevice/addDevice'
    })
  },

  // 连接设备
  onConnectDevice(e) {
    // 确保设备ID为字符串类型，保持与设备详情页面一致
    let deviceId = e.currentTarget.dataset.id
    deviceId = String(deviceId || '')
    
    const device = this.data.devices.find(d => 
      String(d.id || '') === deviceId
    )
    
    if (!device) return
    
    const powerState = !device.isConnected
    wx.showLoading({
      title: powerState ? '连接中...' : '断开中...'
    })
    
    // 立即更新UI状态，提供即时反馈
    this.updateDeviceStatus(deviceId, powerState)
    
    app.request(`/device/${deviceId}/command`, 'POST', {
      command: 'SET_POWER',
      params: { power: powerState }
    })
      .then(res => {
        wx.hideLoading()
        if (res.code === 0) {
          wx.showToast({
            title: powerState ? '连接成功' : '断开成功',
            icon: 'success'
          })
        } else {
          // API调用失败，回滚设备状态
          this.updateDeviceStatus(deviceId, !powerState)
          wx.showToast({
            title: res.message || '操作失败',
            icon: 'none'
          })
        }
      })
      .catch(err => {
        wx.hideLoading()
        console.error('操作设备失败:', err)
        // 网络错误，回滚设备状态
        this.updateDeviceStatus(deviceId, !powerState)
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        })
      })
  },

  // 更新设备状态
  updateDeviceStatus(deviceId, isConnected) {
    // 确保设备ID为字符串类型，保持与设备详情页面一致
    deviceId = String(deviceId || '')
    
    const devices = this.data.devices.map(device => {
      if (String(device.id || '') === deviceId) {
        return Object.assign({}, device, {
          isConnected: isConnected
        })
      }
      return device
    })
    
    // 过滤设备列表
    const filteredDevices = this.filterDevicesData(devices)
    
    // 合并setData调用，减少重渲染
    this.setData({
      devices: devices,
      filteredDevices: filteredDevices
    })
    
    // 将设备连接状态保存到本地存储，确保从详情页返回后状态不会丢失
    // 使用app.js中的saveDeviceStatus方法，确保与设备详情页面的状态管理保持一致
    const device = devices.find(d => String(d.id || '') === deviceId)
    if (device) {
      app.saveDeviceStatus(deviceId, {
        isConnected: isConnected,
        power: isConnected,
        deviceName: device.deviceName,
        deviceSn: device.deviceSn
      })
    }
  },
  
  // 过滤设备列表 - 纯函数，返回过滤后的数据
  filterDevicesData(devices) {
    const { activeFilter, searchKeyword } = this.data
    
    let filtered = devices.slice()
    
    // 按状态过滤
    if (activeFilter === 'connected') {
      filtered = filtered.filter(device => device.isConnected)
    } else if (activeFilter === 'disconnected') {
      filtered = filtered.filter(device => !device.isConnected)
    }
    
    // 按关键词搜索
    if (searchKeyword) {
      const keyword = searchKeyword.toLowerCase()
      filtered = filtered.filter(device => {
        const deviceName = (device.deviceName || '').toLowerCase()
        const deviceSn = (device.deviceSn || '').toLowerCase()
        return deviceName.includes(keyword) || deviceSn.includes(keyword)
      })
    }
    
    return filtered
  },
  
  // 过滤设备列表 - 调用纯函数并设置data
  filterDevices() {
    const filteredDevices = this.filterDevicesData(this.data.devices)
    this.setData({
      filteredDevices: filteredDevices
    })
  },
  
  // 搜索输入处理
  onSearchInput(e) {
    const keyword = e.detail.value
    this.setData({
      searchKeyword: keyword
    })
    this.filterDevices()
  },
  
  // 清除搜索
  clearSearch() {
    this.setData({
      searchKeyword: ''
    })
    this.filterDevices()
  },
  
  // 过滤条件变化
  onFilterChange(e) {
    const filter = e.currentTarget.dataset.filter
    this.setData({
      activeFilter: filter
    })
    this.filterDevices()
  }
})




