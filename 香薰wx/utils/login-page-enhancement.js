// 优化后的登录页面实现
// 将此代码替换或添加到您的 pages/login/login.js 文件中

const app = getApp();
const defaultAvatarUrl = 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0';

Page({
  data: {
    motto: '香薰设备物联网系统',
    userInfo: {
      avatarUrl: defaultAvatarUrl,
      nickName: '',
    },
    hasUserInfo: false,
    canIUseGetUserProfile: wx.canIUse('getUserProfile'),
    canIUseNicknameComp: wx.canIUse('input.type.nickname'),
    isLogging: false,
    loginSteps: [
      { title: '微信授权', desc: '获取您的微信头像和昵称' },
      { title: '安全登录', desc: '加密传输，保护您的隐私' },
      { title: '完成登录', desc: '享受智能香薰服务' }
    ],
    currentStep: 0
  },
  
  onLoad: function() {
    console.log('登录页面加载');
    
    // 检查用户是否已登录，如果已登录则直接跳转到首页
    if (app.checkLogin()) {
      console.log('用户已登录，跳转到首页');
      wx.redirectTo({
        url: '../index/index'
      });
      return;
    }
    
    // 检查微信版本是否支持getUserProfile
    if (!wx.canIUse('getUserProfile')) {
      console.log('当前微信版本不支持getUserProfile');
      wx.showModal({
        title: '提示',
        content: '当前微信版本不支持，请更新微信到最新版本'
      });
    }
  },
  
  // 获取用户信息 - 新版微信小程序
  getUserProfile: function() {
    if (this.data.isLogging) return;
    
    this.setData({ isLogging: true, currentStep: 1 });
    wx.showLoading({ title: '获取授权中...' });
    
    wx.getUserProfile({
      desc: '用于完善用户资料和个性化服务',
      success: (res) => {
        console.log('获取用户信息成功:', res.userInfo);
        this.setData({
          userInfo: res.userInfo,
          hasUserInfo: true,
          currentStep: 2
        });
        
        // 处理登录
        this.processLogin(res.userInfo);
      },
      fail: (err) => {
        console.error('用户拒绝授权:', err);
        this.setData({ isLogging: false, currentStep: 0 });
        wx.hideLoading();
        
        if (err.errMsg.includes('deny') || err.errMsg.includes('cancel')) {
          this.handleAuthorizationRejected();
        } else {
          wx.showToast({
            title: '授权失败，请重试',
            icon: 'none'
          });
        }
      }
    });
  },
  
  // 处理旧版获取用户信息
  onGetUserInfo: function(e) {
    if (this.data.isLogging) return;
    
    const userInfo = e.detail.userInfo;
    if (!userInfo) {
      console.error('用户拒绝授权');
      this.handleAuthorizationRejected();
      return;
    }
    
    console.log('获取用户信息成功:', userInfo);
    this.setData({
      userInfo: userInfo,
      hasUserInfo: true,
      currentStep: 2
    });
    
    // 处理登录
    this.processLogin(userInfo);
  },

  // 处理用户拒绝授权
  handleAuthorizationRejected: function() {
    wx.showModal({
      title: '授权提示',
      content: '为了提供更好的服务，需要获取您的微信用户信息，包括头像和昵称。您可以在"我-设置-隐私"中管理授权。是否重新授权？',
      confirmText: '重新授权',
      cancelText: '暂不登录',
      success: (res) => {
        if (res.confirm) {
          // 重新尝试获取用户授权
          this.initiateWeChatLogin();
        } else {
          // 用户选择暂不登录
          wx.showToast({
            title: '您可以随时登录体验完整功能',
            icon: 'none',
            duration: 3000
          });
          this.setData({ currentStep: 0 });
        }
      },
      fail: () => {
        // 如果Modal失败，使用Toast提示
        wx.showToast({
          title: '请允许授权以继续使用',
          icon: 'none',
          duration: 2000
        });
      }
    });
  },

  // 初始化微信登录流程
  initiateWeChatLogin: function() {
    if (this.data.isLogging) return;
    
    if (!wx.canIUse('getUserProfile')) {
      wx.showToast({
        title: '当前微信版本不支持登录功能',
        icon: 'none'
      });
      return;
    }
    
    this.setData({ isLogging: true, currentStep: 1 });
    wx.showLoading({ title: '获取授权中...' });
    
    // 直接调用微信授权API
    wx.getUserProfile({
      desc: '用于完善用户资料和个性化服务',
      success: (profileRes) => {
        console.log('用户授权成功:', profileRes.userInfo);
        this.setData({
          userInfo: profileRes.userInfo,
          hasUserInfo: true,
          currentStep: 2
        });
        this.processLogin(profileRes.userInfo);
      },
      fail: (err) => {
        console.error('用户授权失败:', err);
        this.setData({ isLogging: false, currentStep: 0 });
        wx.hideLoading();
        
        if (err.errMsg.includes('deny') || err.errMsg.includes('cancel')) {
          this.handleAuthorizationRejected();
        } else {
          wx.showToast({
            title: '授权失败，请重试',
            icon: 'none'
          });
        }
      }
    });
  },

  // 处理登录逻辑
  processLogin: function(userInfo) {
    this.setData({ currentStep: 2 });
    wx.showLoading({ title: '登录中...' });
    
    // 调用全局登录方法
    app.wxLogin(userInfo).then(res => {
      console.log('登录成功:', res);
      
      // 更新用户信息
      const currentUserInfo = app.getCurrentUser();
      this.setData({
        userInfo: currentUserInfo,
        hasUserInfo: true,
        currentStep: 3
      });
      
      wx.showToast({ title: '登录成功' });
      
      // 登录成功后跳转到首页
      setTimeout(() => {
        // 使用switchTab而不是redirectTo，确保首页重新加载
        wx.switchTab({
          url: '../index/index',
          success: () => {
            console.log('成功跳转到首页');
          },
          fail: (err) => {
            console.error('跳转到首页失败:', err);
            // 如果switchTab失败，尝试使用redirectTo
            wx.redirectTo({
              url: '../index/index'
            });
          }
        });
      }, 1500);
    }).catch(err => {
      console.error('登录失败:', err);
      wx.showToast({ 
        title: err.message || '登录失败', 
        icon: 'none' 
      });
      this.setData({ 
        isLogging: false, 
        currentStep: 0 
      });
    }).finally(() => {
      wx.hideLoading();
    });
  },
  
  // 微信登录
  wxLogin: function() {
    this.initiateWeChatLogin();
  },
  
  // 查看隐私政策
  viewPrivacy: function() {
    wx.showModal({
      title: '隐私政策',
      content: '我们重视您的隐私保护，您的个人信息仅用于提供更好的服务体验，不会用于其他用途。'
    });
  },
  
  // 查看用户协议
  viewTerms: function() {
    wx.showModal({
      title: '用户协议',
      content: '使用本应用即表示您同意我们的服务条款，我们致力于为您提供优质的智能香薰服务。'
    });
  },
  
  // 下拉刷新
  onPullDownRefresh: function() {
    // 重新检查登录状态
    if (app.checkLogin()) {
      wx.redirectTo({
        url: '../index/index'
      });
    }
    
    wx.stopPullDownRefresh();
  },
  
  // 页面分享
  onShareAppMessage: function() {
    return {
      title: '智能香薰设备管理系统',
      path: '/pages/login/login'
    };
  }
});