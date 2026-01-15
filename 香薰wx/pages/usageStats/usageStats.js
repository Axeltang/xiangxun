// 香薰统计与历史记录界面逻辑
const app = getApp()

Page({
  data: {
    // 统计概览数据
    statsOverview: {
      totalDuration: 12.5, // 小时
      totalUses: 38, // 次
      avgDuration: 19.7 // 分钟
    },
    
    // 最常用场景
    mostUsedScene: {
      id: 'sleep',
      name: '睡眠场景',
      icon: 'home',
      usageCount: 15
    },
    
    // 使用历史记录
    usageHistory: [
      {
        id: 1,
        date: '今天',
        time: '20:30',
        scene: '睡眠场景',
        duration: 45, // 分钟
        icon: 'check'
      },
      {
        id: 2,
        date: '今天',
        time: '14:20',
        scene: '工作场景',
        duration: 30, // 分钟
        icon: 'aroma'
      },
      {
        id: 3,
        date: '昨天',
        time: '21:15',
        scene: '睡眠场景',
        duration: 60, // 分钟
        icon: 'check'
      },
      {
        id: 4,
        date: '昨天',
        time: '10:45',
        scene: '阅读场景',
        duration: 40, // 分钟
        icon: 'home'
      },
      {
        id: 5,
        date: '3天前',
        time: '19:30',
        scene: '瑜伽场景',
        duration: 50, // 分钟
        icon: 'aroma'
      }
    ],
    
    // 加载状态
    isLoading: false
  },

  onLoad(options) {
    // 加载统计数据
    this.loadStatsData()
  },

  onShow() {
    // 页面显示时刷新数据（如果需要）
    if (app.globalData.isLoggedIn && app.globalData.statsUpdated) {
      this.loadStatsData()
      app.globalData.statsUpdated = false
    }
  },

  // 返回上一页
  onBack() {
    wx.navigateBack()
  },

  // 加载统计数据
  loadStatsData() {
    this.setData({
      isLoading: true
    })
    
    // 模拟API请求获取统计数据
    setTimeout(() => {
      // 这里可以替换为实际的API请求
      // 例如：wx.request({ ... })
      
      this.setData({
        isLoading: false
      })
    }, 800)
  },

  // 查看详细统计
  onViewDetails() {
    // 导航到详细统计页面（如果有）
    wx.showToast({
      title: '功能开发中',
      icon: 'none',
      duration: 1500
    })
  },

  // 刷新数据
  onRefresh() {
    this.loadStatsData()
  },

  // 导出数据
  onExportData() {
    wx.showModal({
      title: '导出数据',
      content: '是否导出使用记录和统计数据？',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({
            title: '导出中...',
            mask: true
          })
          
          // 模拟数据导出过程
          setTimeout(() => {
            wx.hideLoading()
            wx.showToast({
              title: '数据导出成功',
              icon: 'success',
              duration: 2000
            })
          }, 1500)
        }
      }
    })
  }
})