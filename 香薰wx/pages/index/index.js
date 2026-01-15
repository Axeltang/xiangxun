// index.js
const app = getApp()

Page({
  data: {
    motto: '智能香薰'
  },

  onLoad() {
    // 初始化页面，无需加载用户信息
  },

  // 跳转到设备列表
  gotoDeviceList() {
    wx.switchTab({
      url: '../deviceList/deviceList'
    })
  },

  // 跳转到香薰推荐
  gotoFragranceRecommend() {
    wx.navigateTo({
      url: '../fragranceRecommend/fragranceRecommend'
    })
  },

  // 跳转到场景模式
  gotoSceneMode() {
    wx.navigateTo({
      url: '../sceneMode/sceneMode'
    })
  },

  // 跳转到设备列表（兼容WXML绑定）
  navigateToDeviceList() {
    this.gotoDeviceList()
  },

  // 跳转到香薰库
  navigateToFragranceLibrary() {
    this.gotoFragranceLibrary()
  },

  // 跳转到场景模式（兼容WXML绑定）
  navigateToSceneMode() {
    this.gotoSceneMode()
  },

  // 跳转到香薰库
  gotoFragranceLibrary() {
    wx.navigateTo({
      url: '../fragranceLibrary/fragranceLibrary'
    })
  },

  // 跳转到添加设备
  gotoAddDevice() {
    wx.navigateTo({
      url: '../addDevice/addDevice'
    })
  },

  // 跳转到社区交流
  gotoCommunity() {
    wx.switchTab({
      url: '../community/community'
    })
  },

  // 跳转到社区发现
  navigateToCommunity() {
    wx.switchTab({
      url: '../community/community'
    })
  },

  // 跳转到添加设备
  navigateToAddDevice() {
    wx.navigateTo({
      url: '../addDevice/addDevice'
    })
  },

  // 跳转到香型推荐
  navigateToFragranceRecommend() {
    wx.navigateTo({
      url: '../fragranceRecommend/fragranceRecommend'
    })
  }
})
