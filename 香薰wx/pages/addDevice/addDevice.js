// addDevice.js
const app = getApp()

Page({
  data: {
    deviceId: '',
    isLoading: false,
    scanResult: ''
  },

  onLoad() {
    // 页面加载时的初始化操作
  },

  // 输入设备ID
  onDeviceIdInput(e) {
    this.setData({
      deviceId: e.detail.value
    })
  },

  // 扫描二维码
  scanQRCode() {
    wx.scanCode({
      success: res => {
        console.log('扫描结果:', res)
        // 假设二维码内容是设备ID
        this.setData({
          deviceId: res.result,
          scanResult: res.result
        })
        wx.showToast({
          title: '扫描成功',
          icon: 'success'
        })
      },
      fail: err => {
        console.error('扫描失败:', err)
        wx.showToast({
          title: '扫描失败，请重试',
          icon: 'none'
        })
      }
    })
  },

  // 绑定设备
  bindDevice() {
    console.log('绑定设备按钮被点击')
    const deviceSn = this.data.deviceId.trim()
    if (!deviceSn) {
      wx.showToast({
        title: '请输入设备ID',
        icon: 'none'
      })
      return
    }

    this.setData({
      isLoading: true
    })

    console.log('发送API请求:', '/device/bind', { deviceSn: deviceSn })
    
    // 使用app.request进行设备绑定
    app.request('/device/bind', 'POST', { deviceSn: deviceSn })
      .then(res => {
        console.log('API请求成功:', res)
        this.setData({ isLoading: false })
        wx.showToast({
          title: '设备绑定成功',
          icon: 'success'
        })
        
        // 直接跳转到设备列表页面，不使用延时
        wx.switchTab({
          url: '/pages/deviceList/deviceList',
          success: () => {
            // 跳转成功后，触发设备列表页面的刷新
            const pages = getCurrentPages()
            const deviceListPage = pages.find(page => page.route === 'pages/deviceList/deviceList')
            if (deviceListPage && deviceListPage.loadDevices) {
              console.log('addDevice - 成功跳转到设备列表，触发刷新')
              deviceListPage.loadDevices()
            }
          }
        })
      })
      .catch(err => {
        console.error('API请求失败:', err)
        this.setData({ isLoading: false })
        wx.showToast({
          title: err.message || '网络错误，请重试',
          icon: 'none'
        })
      })
  },

  // 取消绑定设备（可选功能）
  unbindDevice() {
    wx.showModal({
      title: '解绑设备',
      content: '设备解绑功能需要先查看已绑定设备列表，然后选择要解绑的设备。',
      confirmText: '去设备列表',
      success: modalRes => {
        if (modalRes.confirm) {
          // 跳转到设备列表页面
          wx.navigateTo({
            url: '/pages/deviceList/deviceList'
          })
        }
      }
    })
  },
  
  // 下拉刷新
  onPullDownRefresh() {
    // 清空输入框
    this.setData({
      deviceId: '',
      scanResult: ''
    });
    
    wx.showToast({
      title: '已清空',
      icon: 'success'
    });
    
    setTimeout(() => {
      wx.stopPullDownRefresh();
    }, 500);
  }
})