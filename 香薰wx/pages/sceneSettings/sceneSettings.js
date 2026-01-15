// 香薰场景设置界面逻辑
const app = getApp()

Page({
  data: {
    // 场景列表
    scenes: [
      {
        id: 'sleep',
        name: '睡眠场景',
        description: '舒缓助眠，放松身心',
        icon: 'home',
        settings: {
          intensity1: 30,
          intensity2: 20,
          duration: 120 // 分钟
        }
      },
      {
        id: 'work',
        name: '工作场景',
        description: '提升专注，高效工作',
        icon: 'aroma',
        settings: {
          intensity1: 60,
          intensity2: 40,
          duration: 180 // 分钟
        }
      },
      {
        id: 'yoga',
        name: '瑜伽场景',
        description: '平静心灵，冥想放松',
        icon: 'check',
        settings: {
          intensity1: 45,
          intensity2: 45,
          duration: 60 // 分钟
        }
      },
      {
        id: 'party',
        name: '派对场景',
        description: '活力氛围，欢乐聚会',
        icon: 'add',
        settings: {
          intensity1: 80,
          intensity2: 70,
          duration: 120 // 分钟
        }
      },
      {
        id: 'reading',
        name: '阅读场景',
        description: '沉浸阅读，提升专注',
        icon: 'home',
        settings: {
          intensity1: 50,
          intensity2: 30,
          duration: 90 // 分钟
        }
      }
    ],
    
    // 当前使用的场景
    currentScene: {
      id: 'sleep',
      name: '睡眠场景',
      icon: 'sleep',
      active: false
    },
    
    // 加载状态
    isLoading: false
  },

  onLoad(options) {
    // 从全局数据获取当前场景（如果有）
    if (app.globalData.currentScene) {
      this.setData({
        currentScene: app.globalData.currentScene
      })
    }
  },

  onShow() {
    // 页面显示时刷新场景状态
    if (app.globalData.isLoggedIn) {
      this.refreshSceneStatus()
    }
  },

  // 返回上一页
  onBack() {
    wx.navigateBack()
  },

  // 刷新场景状态
  refreshSceneStatus() {
    // 模拟API请求获取最新状态
    setTimeout(() => {
      this.setData({
        // 更新状态信息
      })
    }, 500)
  },

  // 选择场景
  onSceneSelect(e) {
    const sceneId = e.currentTarget.dataset.scene
    const selectedScene = this.data.scenes.find(scene => scene.id === sceneId)
    
    if (selectedScene) {
      wx.showLoading({
        title: '切换场景...',
        mask: true
      })
      
      // 模拟API请求应用场景
      setTimeout(() => {
        wx.hideLoading()
        
        // 更新当前场景
        this.setData({
          currentScene: {
            id: selectedScene.id,
            name: selectedScene.name,
            icon: selectedScene.icon,
            active: true
          }
        })
        
        // 保存到全局数据
        app.globalData.currentScene = this.data.currentScene
        
        // 显示成功提示
        wx.showToast({
          title: '场景已应用',
          icon: 'success',
          duration: 1500
        })
      }, 1000)
    }
  },

  // 自定义场景
  onCustomScene() {
    wx.navigateTo({
      url: '../customScene/customScene'
    })
  },

  // 切换场景状态
  onToggleScene() {
    const isActive = this.data.currentScene.active
    
    wx.showLoading({
      title: isActive ? '暂停场景...' : '启用场景...',
      mask: true
    })
    
    // 模拟API请求
    setTimeout(() => {
      wx.hideLoading()
      
      // 更新场景状态
      this.setData({
        currentScene: {
          ...this.data.currentScene,
          active: !isActive
        }
      })
      
      // 保存到全局数据
      app.globalData.currentScene = this.data.currentScene
      
      // 显示成功提示
      wx.showToast({
        title: isActive ? '场景已暂停' : '场景已启用',
        icon: 'success',
        duration: 1500
      })
    }, 800)
  }
})