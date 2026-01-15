// app.js
App({
  onLaunch() {
    console.log('应用启动');
    
    // 展示本地存储能力
    const logs = wx.getStorageSync('logs') || [];
    logs.unshift(Date.now());
    wx.setStorageSync('logs', logs);

    // 检查登录状态
    this.checkLoginStatus().catch(err => {
      console.log('应用启动时检查登录状态失败:', err);
      // 错误已经在checkLoginStatus中处理，这里不需要重复处理
    });
  },
  
  // 检查登录状态方法
  checkLoginStatus() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    
    if (token && userInfo) {
      // 已登录，更新全局状态
      this.globalData.isLoggedIn = true;
      this.globalData.userInfo = userInfo;
      
      // 验证token有效性
      return this.validateToken().catch(err => {
        console.log('Token验证失败:', err);
        // 错误已经在validateToken中处理，这里不需要重复处理
        return Promise.reject(err);
      });
    } else {
      // 未登录，设置全局状态
      console.log('用户未登录');
      this.globalData.isLoggedIn = false;
      this.globalData.userInfo = null;
      return Promise.reject('用户未登录');
    }
  },

  // 验证token有效性方法
  validateToken() {
    // 通过获取用户信息验证token是否有效
    return this.getUserInfo().catch(err => {
      console.log('Token验证失败，需要重新登录:', err);
      // 清除无效的登录信息
      this.clearLoginInfo();
      // 跳转到登录页面
      wx.redirectTo({
        url: '/pages/login/login'
      });
      throw err; // 重新抛出错误，以便调用者可以处理
    });
  },

  // 清除登录信息方法
  clearLoginInfo() {
    this.globalData.isLoggedIn = false;
    this.globalData.userInfo = null;
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
  },

  // 检查登录状态方法，供页面调用
  checkLogin() {
    return this.globalData.isLoggedIn;
  },

  // 获取用户信息方法，供页面调用
  getCurrentUser() {
    return this.globalData.userInfo;
  },

  // 退出登录方法
  logout() {
    this.clearLoginInfo();
    wx.redirectTo({
      url: '/pages/login/login'
    });
  },
  
  // 微信登录
  wxLogin(userInfo) {
    return new Promise((resolve, reject) => {
      // 重新调用wx.login获取最新的code
      wx.login({
        success: (loginRes) => {
          if (loginRes.code) {
            console.log('微信登录成功，获取到code:', loginRes.code);
            
            // 保存code到全局数据
            this.globalData.loginCode = loginRes.code;
            
            // 准备登录数据，包含code和用户信息
            const loginData = {
              code: loginRes.code,
              userInfo: userInfo
            };
            
            console.log('开始登录流程，微信用户信息:', userInfo);
            console.log('登录数据:', loginData);
            
                    this.request('/user/login', 'POST', loginData).then(response => {
                console.log('登录请求成功，响应数据:', response)
                // 处理统一响应格式
                if (response.code === 0 && response.data) {
                  const loginResult = response.data;
                  if (loginResult.token) {
                    // 保存token
                    wx.setStorageSync('token', loginResult.token)
                    
                    // 保存用户信息，优先使用微信授权的用户信息
                    const serverUserInfo = loginResult.user || {};
                    const finalUserInfo = {
                      ...serverUserInfo,
                      // 确保微信授权信息优先显示在前端
                      avatarUrl: userInfo?.avatarUrl || serverUserInfo.avatarUrl || serverUserInfo.avatar_url,
                      nickName: userInfo?.nickName || serverUserInfo.nickName || serverUserInfo.nickname,
                      avatar_url: userInfo?.avatarUrl || serverUserInfo.avatarUrl || serverUserInfo.avatar_url,
                      nickname: userInfo?.nickName || serverUserInfo.nickName || serverUserInfo.nickname,
                      nickname_string: userInfo?.nickName || serverUserInfo.nickName || serverUserInfo.nickname,
                      avatar_url_string: userInfo?.avatarUrl || serverUserInfo.avatarUrl || serverUserInfo.avatar_url,
                      // 确保包含用户ID
                      userId: serverUserInfo.userId || serverUserInfo.id || serverUserInfo.user_id || '',
                      id: serverUserInfo.id || serverUserInfo.userId || serverUserInfo.user_id || '',
                      user_id: serverUserInfo.user_id || serverUserInfo.userId || serverUserInfo.id || ''
                    }
                    
                    console.log('最终保存的用户信息:', finalUserInfo)
                    
                    this.globalData.userInfo = finalUserInfo
                    this.globalData.isLoggedIn = true
                    wx.setStorageSync('userInfo', finalUserInfo)
                    
                    resolve(loginResult)
                  } else {
                    console.log('响应数据中没有token字段')
                    reject('登录失败：' + (response.message || '未知错误'))
                  }
                } else {
                  console.log('登录失败，返回code:', response.code)
                  reject('登录失败：' + (response.message || '未知错误'))
                }
              }).catch(error => {
                console.log('登录请求失败:', error)
                reject('登录失败：' + (error.message || '未知错误'))
              })
            } else {
              console.error('微信登录失败，未获取到code:', loginRes.errMsg);
              reject('微信登录失败：' + loginRes.errMsg);
            }
          },
          fail: (err) => {
            console.error('调用wx.login失败:', err);
            reject('调用微信登录API失败：' + err.errMsg);
          }
        });
    })
  },
  
  // 获取用户信息
  getUserInfo() {
    return new Promise((resolve, reject) => {
      const token = wx.getStorageSync('token')
      if (!token) {
        console.log('没有token，不获取用户信息')
        reject('没有token');
        return;
      }
      
      console.log('准备请求用户信息，token:', token)
      
      this.request('/user/info', 'GET')
        .then(res => {
          console.log('用户信息请求成功，响应:', res)
          // 处理统一响应格式
          if (res.code === 0 && res.data) {
            // 获取当前保存的用户信息（可能包含微信授权信息）
            const currentUserInfo = wx.getStorageSync('userInfo') || {};
            
            // 合并用户信息，优先保留微信授权的头像和昵称
            const mergedUserInfo = {
              ...res.data,
              avatarUrl: currentUserInfo.avatarUrl || res.data.avatarUrl || res.data.avatar_url || '',
              nickName: currentUserInfo.nickName || res.data.nickName || res.data.nickname || '',
              avatar_url: currentUserInfo.avatar_url || res.data.avatar_url || res.data.avatarUrl || '',
              nickname: currentUserInfo.nickname || res.data.nickname || res.data.nickName || '',
              nickname_string: currentUserInfo.nickname_string || res.data.nickname_string || res.data.nickName || '',
              avatar_url_string: currentUserInfo.avatar_url_string || res.data.avatar_url_string || res.data.avatarUrl || '',
              // 确保用户ID也被正确处理
              userId: currentUserInfo.userId || res.data.userId || res.data.id || res.data.user_id || '',
              id: currentUserInfo.id || res.data.id || res.data.userId || res.data.user_id || '',
              user_id: currentUserInfo.user_id || res.data.user_id || res.data.userId || res.data.id || ''
            };
            
            this.globalData.userInfo = mergedUserInfo
            this.globalData.isLoggedIn = true
            wx.setStorageSync('userInfo', mergedUserInfo)
            resolve(mergedUserInfo);
          } else {
            console.log('获取用户信息失败，响应码:', res.code, '，响应消息:', res.message)
            // API返回了错误，但不清除token，避免频繁登录
            // 保留本地存储的用户信息，确保应用可用性
            reject(res.message || '获取用户信息失败');
          }
        })
        .catch(err => {
          console.error('获取用户信息失败:', err)
          // 网络错误，不清除token，避免频繁登录
          // 保留本地存储的用户信息，确保应用可用性
          reject(err);
        })
    });
  },
  
  // 请求缓存对象，用于缓存GET请求结果
  requestCache: {},
  
  // 防抖定时器
  requestDebounceTimers: {},
  
  // 全局请求方法 - 增强版，添加了缓存、节流和防抖
  request(url, method, data, options = {}) {
    // 解构选项，默认启用GET请求缓存和防抖
    const { 
      cache = method === 'GET', // GET请求默认启用缓存
      cacheTime = 60000, // 缓存时间，默认1分钟
      debounce = true, // 默认启用防抖
      debounceTime = 300, // 防抖时间，默认300ms
      throttle = false, // 是否启用节流
      throttleTime = 500 // 节流时间，默认500ms
    } = options;
    
    return new Promise((resolve, reject) => {
      // 生成请求唯一标识
      const requestKey = `${method || 'GET'}:${url}:${JSON.stringify(data || {})}`;
      
      // 检查是否有缓存且缓存未过期
      if (cache && method === 'GET' && this.requestCache[requestKey]) {
        const cacheItem = this.requestCache[requestKey];
        if (Date.now() - cacheItem.timestamp < cacheTime) {
          resolve(cacheItem.data);
          return;
        } else {
          // 缓存过期，删除
          delete this.requestCache[requestKey];
        }
      }
      
      // 检查是否需要防抖
      if (debounce) {
        // 清除之前的定时器
        if (this.requestDebounceTimers[requestKey]) {
          clearTimeout(this.requestDebounceTimers[requestKey]);
        }
        
        // 设置新的防抖定时器
        this.requestDebounceTimers[requestKey] = setTimeout(() => {
          this._sendRequest(url, method, data, resolve, reject, cache, requestKey);
        }, debounceTime);
        return;
      }
      
      // 检查是否需要节流
      if (throttle && this.requestCache[`throttle:${requestKey}`]) {
        return;
      }
      
      // 发送请求
      this._sendRequest(url, method, data, resolve, reject, cache, requestKey);
      
      // 设置节流标记
      if (throttle) {
        this.requestCache[`throttle:${requestKey}`] = true;
        setTimeout(() => {
          delete this.requestCache[`throttle:${requestKey}`];
        }, throttleTime);
      }
    });
  },
  
  // 实际发送请求的方法
  _sendRequest(url, method, data, resolve, reject, cache, requestKey) {
    const token = wx.getStorageSync('token');
    console.log('Sending request to:', this.globalData.apiBaseUrl + url);
    console.log('Request method:', method || 'GET');
    console.log('Request data:', data);
    
    wx.request({
      url: this.globalData.apiBaseUrl + url,
      method: method || 'GET',
      data: data,
      header: {
        'Authorization': token ? `Bearer ${token}` : '',
        'Content-Type': 'application/json'
      },
      success: res => {
        console.log('Response received:', res);
        
        if (res.statusCode === 200) {
          // 处理后端返回的响应
          const responseData = res.data;
          console.log('Response data:', responseData);
          
          // 缓存GET请求结果
          if (cache && method === 'GET') {
            this.requestCache[requestKey] = {
              data: responseData,
              timestamp: Date.now()
            };
          }
          
          // 返回原始响应数据
          resolve(responseData);
        } else if (res.statusCode === 401) {
          // 登录过期，重新登录
          console.log('Token expired, redirect to login page');
          wx.hideLoading();
          // 清除无效的登录信息
          this.clearLoginInfo();
          // 跳转到登录页面
          wx.redirectTo({
            url: '/pages/login/login'
          });
          reject('登录已过期，请重新登录');
        } else {
          // 网络请求成功但状态码非200
          console.error('Request failed with status:', res.statusCode);
          const errorMsg = res.data.msg || res.data.message || `请求失败(${res.statusCode})`;
          wx.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          });
          reject({ code: res.statusCode, message: errorMsg });
        }
      },
      fail: error => {
        // 网络请求失败
        console.error('Network request failed:', error);
        wx.showToast({
          title: '网络错误，请检查网络连接',
          icon: 'none',
          duration: 2000
        });
        reject({ code: -1, message: '网络错误，请检查网络连接' });
      }
    });
  },
  
  // 保存设备状态到本地存储
  saveDeviceStatus(deviceId, status) {
    // 获取所有设备状态
    const deviceStates = this.getDeviceStates();
    // 更新当前设备状态
    deviceStates[deviceId] = status;
    // 保存到本地存储
    wx.setStorageSync('deviceStates', deviceStates);
    // 更新全局状态
    this.globalData.deviceStates = deviceStates;
  },
  
  // 获取所有设备状态
  getDeviceStates() {
    // 优先从全局获取，如果没有则从本地存储获取
    if (this.globalData.deviceStates) {
      return this.globalData.deviceStates;
    }
    // 从本地存储获取
    const deviceStates = wx.getStorageSync('deviceStates') || {};
    // 更新全局状态
    this.globalData.deviceStates = deviceStates;
    return deviceStates;
  },
  
  // 获取单个设备状态
  getDeviceStatus(deviceId) {
    const deviceStates = this.getDeviceStates();
    return deviceStates[deviceId] || null;
  },
  
  // 保存设备设置到本地存储
  saveDeviceSettings(deviceId, settings) {
    // 获取所有设备设置
    const deviceSettings = this.getDeviceSettings();
    // 更新当前设备设置
    deviceSettings[deviceId] = settings;
    // 保存到本地存储
    wx.setStorageSync('deviceSettings', deviceSettings);
    // 更新全局状态
    this.globalData.deviceSettings = deviceSettings;
  },
  
  // 获取所有设备设置
  getDeviceSettings() {
    // 优先从全局获取，如果没有则从本地存储获取
    if (this.globalData.deviceSettings) {
      return this.globalData.deviceSettings;
    }
    // 从本地存储获取
    const deviceSettings = wx.getStorageSync('deviceSettings') || {};
    // 更新全局状态
    this.globalData.deviceSettings = deviceSettings;
    return deviceSettings;
  },
  
  // 获取单个设备设置
  getDeviceSettingsById(deviceId) {
    const deviceSettings = this.getDeviceSettings();
    return deviceSettings[deviceId] || {};
  },
  
  globalData: {
    userInfo: null,
    isLoggedIn: false,
    // 本地开发环境（需要配置微信开发者工具不校验合法域名）
    // 注意：API文档中指定的端口是8090（与后端配置一致）
    apiBaseUrl: 'http://localhost:8090/api',
    // 设备状态管理
    deviceStates: null,
    // 设备设置管理
    deviceSettings: null,
    // 设备列表
    devices: [],
    // 当前选中的设备ID，用于场景模式返回时恢复设备ID
    currentDeviceId: null,
    // 评论数更新管理
    commentUpdates: {},
    // 点赞数更新管理
    likeUpdates: {}
    
    // 内网穿透地址（推荐）
    // apiBaseUrl: 'https://your-ngrok-domain.ngrok.io/api'
    
    // 生产环境地址
    // apiBaseUrl: 'https://your-domain.com/api'
    
    // 当前配置：使用本地IP地址（需要手机和电脑在同一网络）
    // apiBaseUrl: 'http://10.9.4.18:8090/api'
  }
})

