// login.js
const app = getApp()
const defaultAvatarUrl = 'https://mmbiz.qpic.cn/mmbiz/icTdbqWNOwNRna42FI242Lcia07jQodd2FJGIYQfG0LAJGFxM4FbnQP6yfMxBgJ0F3YRqJCJ1aPAK2dQagdusBZg/0'

Page({
  data: {
    motto: '香薰设备物联网系统',
    userInfo: {
      avatarUrl: defaultAvatarUrl,
      nickName: '',
    },
    defaultAvatarUrl: defaultAvatarUrl, // 添加默认头像URL到data中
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
  
  onLoad() {
    console.log('登录页面加载');
    
    // 初始化页面数据
    this.setData({
      userInfo: {
        avatarUrl: defaultAvatarUrl,
        nickName: ''
      },
      hasUserInfo: false,
      currentStep: 0
    });
    
    // 检查用户是否已登录，如果已登录则直接跳转到首页
    if (app.globalData.isLoggedIn) {
      console.log('用户已登录，跳转到首页');
      wx.switchTab({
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
    
    console.log('登录页面加载完成，显示登录界面');
  },
  
  // 选择头像 - 微信原生头像选择
  onChooseAvatar(e) {
    console.log('头像选择事件:', e);
    
    // 获取头像URL，处理不同情况下的数据结构
    let avatarUrl = '';
    
    if (e.detail && e.detail.avatarUrl) {
      // 标准微信头像选择事件
      avatarUrl = e.detail.avatarUrl;
    } else if (e.detail && e.detail.tempFilePath) {
      // 备用情况：返回临时文件路径
      avatarUrl = e.detail.tempFilePath;
    } else if (e.detail && e.detail.tempFiles && e.detail.tempFiles.length > 0) {
      // 备用情况：返回文件列表
      avatarUrl = e.detail.tempFiles[0].tempFilePath;
    } else {
      console.error('无法获取头像URL:', e);
      wx.showToast({
        title: '获取头像失败',
        icon: 'none'
      });
      return;
    }
    
    // 验证头像URL是否有效
    if (!avatarUrl || typeof avatarUrl !== 'string') {
      console.error('头像URL无效:', avatarUrl);
      wx.showToast({
        title: '头像URL无效',
        icon: 'none'
      });
      return;
    }
    
    // 获取当前的userInfo
    const currentUserInfo = this.data.userInfo || {};
    const nickName = currentUserInfo.nickName || '';
    const hasUserInfo = avatarUrl && avatarUrl !== this.data.defaultAvatarUrl && nickName && nickName.trim() !== '';
    
    // 创建新的userInfo对象，确保保留原有信息
    const newUserInfo = {
      ...currentUserInfo,
      avatarUrl: avatarUrl
    };
    
    this.setData({
      userInfo: newUserInfo,
      hasUserInfo: hasUserInfo
    });
    
    console.log('头像设置成功:', avatarUrl);
    console.log('更新后的userInfo:', newUserInfo);
    
    // 如果已经有昵称，更新步骤为1
    if (hasUserInfo) {
      this.setData({ currentStep: 1 });
    }
  },
  
  // 输入昵称 - 微信原生昵称输入
  onInputChange(e) {
    console.log('昵称输入事件:', e);
    
    // 获取输入值
    const nickName = e.detail.value || '';
    
    // 获取当前的userInfo
    const currentUserInfo = this.data.userInfo || {};
    const avatarUrl = currentUserInfo.avatarUrl || this.data.defaultAvatarUrl;
    const hasUserInfo = avatarUrl && avatarUrl !== this.data.defaultAvatarUrl && nickName && nickName.trim() !== '';
    
    // 创建新的userInfo对象，确保保留原有信息
    const newUserInfo = {
      ...currentUserInfo,
      nickName: nickName
    };
    
    this.setData({
      userInfo: newUserInfo,
      hasUserInfo: hasUserInfo
    });
    
    console.log('昵称设置成功:', nickName);
    console.log('更新后的userInfo:', newUserInfo);
    
    // 如果已经有头像，更新步骤为1
    if (hasUserInfo) {
      this.setData({ currentStep: 1 });
    }
  },
  
  // 获取用户信息 - 新版微信小程序
  getUserProfile() {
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
  onGetUserInfo(e) {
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
  handleAuthorizationRejected() {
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
  initiateWeChatLogin() {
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
  processLogin(e) {
    // 判断参数类型，可能是事件对象或直接的用户信息
    let userInfo = null;
    
    // 如果是事件对象，从dataset中获取userInfo
    if (e && e.currentTarget && e.currentTarget.dataset && e.currentTarget.dataset.userInfo) {
      userInfo = e.currentTarget.dataset.userInfo;
    } 
    // 如果是直接传递的用户信息对象
    else if (e && e.avatarUrl && e.nickName) {
      userInfo = e;
    }
    // 如果没有从事件中获取到userInfo，使用当前页面的userInfo
    else {
      userInfo = this.data.userInfo;
    }
    
    console.log('processLogin中的userInfo:', userInfo);
    console.log('processLogin中的data.userInfo:', this.data.userInfo);
    
    // 检查是否有完整的用户信息
    if (!userInfo || !userInfo.avatarUrl || !userInfo.nickName) {
      console.log('用户信息不完整:', userInfo);
      wx.showToast({
        title: '请完善用户信息',
        icon: 'none'
      });
      return;
    }
    
    wx.showLoading({ title: '登录中...' });
    
    // 设置当前步骤为安全登录和完成登录
    this.setData({ 
      currentStep: 2
    });
    
    // 调用全局登录方法，传入用户信息
    app.wxLogin(userInfo).then(res => {
            console.log('登录成功:', res);
            
            // 保存用户信息到本地存储和全局状态
            // 优先使用微信授权的用户信息，确保头像和昵称正确显示
            const finalUserInfo = {
              ...res.user,
              avatarUrl: userInfo.avatarUrl, // 微信头像
              nickName: userInfo.nickName,   // 微信昵称
              avatar_url: userInfo.avatarUrl, // 后端字段
              nickname: userInfo.nickName,   // 后端字段
              nickname_string: userInfo.nickName, // 备用昵称字段
              avatar_url_string: userInfo.avatarUrl // 备用头像字段
            };
            wx.setStorageSync('userInfo', finalUserInfo);
            app.globalData.userInfo = finalUserInfo;
            app.globalData.isLoggedIn = true;
            
            // 设置登录完成状态
            this.setData({ 
              currentStep: 3,
              isLogging: false
            });
            
            wx.showToast({ 
              title: '登录成功',
              icon: 'success',
              duration: 1500
            });
            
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
            
            // 根据错误类型显示不同的提示
            let errorMsg = '登录失败，请重试';
            if (err.errMsg && err.errMsg.includes('network')) {
              errorMsg = '网络连接异常，请检查网络后重试';
            } else if (err.errMsg && err.errMsg.includes('timeout')) {
              errorMsg = '请求超时，请重试';
            } else if (err.statusCode === 401) {
              errorMsg = '授权已过期，请重新授权';
            } else if (err.statusCode === 500) {
              errorMsg = '服务器错误，请稍后重试';
            }
            
            wx.showModal({
              title: '登录失败',
              content: errorMsg,
              confirmText: '确定',
              success: () => {
                this.setData({ 
                  isLogging: false,
                  currentStep: 0
                });
              }
            });
          }).finally(() => {
            wx.hideLoading();
          });
  },
  
  // 微信登录
  wxLogin() {
    this.initiateWeChatLogin()
  },
  
  // 更新用户信息
  updateUserInfo(userInfo) {
    const token = wx.getStorageSync('token')
    if (!token) {
      this.wxLogin()
      return
    }
    
    app.request('/user/info', 'POST', {
      nickname: userInfo.nickName,
      avatar_url: userInfo.avatarUrl,
      gender: userInfo.gender
    }).then(res => {
      console.log('更新用户信息成功:', res)
      // 更新全局用户信息
      if (res && res.data) {
        const updatedUserInfo = {
          ...res.data,
          avatarUrl: userInfo.avatarUrl, // 保持微信头像
          nickName: userInfo.nickName,   // 保持微信昵称
        }
        app.globalData.userInfo = updatedUserInfo
        wx.setStorageSync('userInfo', updatedUserInfo)
      }
    }).catch(err => {
      console.error('更新用户信息失败:', err)
    })
  },
  
  // 查看隐私政策
  viewPrivacy() {
    wx.showModal({
      title: '隐私政策',
      content: '我们重视您的隐私保护。本应用仅收集必要的用户信息用于提供更好的服务体验，包括：\n\n1. 微信头像和昵称：用于个性化显示\n2. 设备使用数据：用于优化服务\n3. 登录状态：用于保持会话\n\n我们承诺：\n- 不会将您的信息分享给第三方\n- 采用加密技术保护您的数据\n- 您可以随时删除账户和数据',
      showCancel: false,
      confirmText: '我知道了',
      confirmColor: '#07C160'
    })
  },
  
  // 查看用户协议
  viewTerms() {
    wx.showModal({
      title: '用户协议',
      content: '欢迎使用香薰设备物联网系统！\n\n使用本应用即表示您同意以下条款：\n\n1. 仅限合法合规使用本服务\n2. 不得恶意攻击或破坏系统\n3. 尊重其他用户的合法权益\n4. 遵守相关法律法规\n\n我们保留：\n- 修改服务条款的权利\n- 终止违规用户服务的权利\n- 维护系统安全的必要措施',
      showCancel: false,
      confirmText: '我知道了',
      confirmColor: '#07C160'
    })
  },
  
  // 下拉刷新
  onPullDownRefresh() {
    // 重新检查登录状态
    const token = wx.getStorageSync('token')
    if (token) {
      wx.redirectTo({
        url: '../index/index'
      })
    }
    
    wx.stopPullDownRefresh()
  }
})