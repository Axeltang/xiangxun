// 优化后的登录实现
// 将此代码添加到您的 app.js 文件中

// 1. 优化 onLaunch 方法，添加更完善的登录逻辑
function onLaunch() {
  console.log('应用启动');
  
  // 展示本地存储能力
  const logs = wx.getStorageSync('logs') || [];
  logs.unshift(Date.now());
  wx.setStorageSync('logs', logs);

  // 检查登录状态
  checkLoginStatus();
}

// 2. 新增检查登录状态方法
function checkLoginStatus() {
  const token = wx.getStorageSync('token');
  const userInfo = wx.getStorageSync('userInfo');
  
  if (token && userInfo) {
    // 已登录，更新全局状态
    getApp().globalData.isLoggedIn = true;
    getApp().globalData.userInfo = userInfo;
    
    // 验证token有效性
    validateToken();
  } else {
    // 未登录，跳转到登录页面
    console.log('用户未登录，跳转到登录页面');
    wx.redirectTo({
      url: '/pages/login/login'
    });
  }
}

// 3. 新增验证token有效性方法
function validateToken() {
  // 通过获取用户信息验证token是否有效
  getApp().getUserInfo().catch(err => {
    console.log('Token验证失败，需要重新登录:', err);
    // 清除无效的登录信息
    clearLoginInfo();
    // 跳转到登录页面
    wx.redirectTo({
      url: '/pages/login/login'
    });
  });
}

// 4. 新增清除登录信息方法
function clearLoginInfo() {
  getApp().globalData.isLoggedIn = false;
  getApp().globalData.userInfo = null;
  wx.removeStorageSync('token');
  wx.removeStorageSync('userInfo');
}

// 5. 优化微信登录方法
function wxLogin(userInfo) {
  return new Promise((resolve, reject) => {
    // 先调用wx.login获取code
    wx.login({
      success: (res) => {
        if (res.code) {
          console.log('微信登录成功，获取到code:', res.code);
          
          // 保存code到全局数据
          getApp().globalData.loginCode = res.code;
          
          // 发送code到后端
          getApp().request('/user/login', 'POST', {
            code: res.code,
            userInfo: userInfo
          }).then(response => {
            console.log('后端登录成功:', response);
            
            // 处理登录响应
            if (response.code === 0 && response.data) {
              const { token, user } = response.data;
              
              // 保存token和用户信息
              wx.setStorageSync('token', token);
              
              // 合并用户信息，优先使用微信授权信息
              const mergedUserInfo = {
                ...user,
                avatarUrl: userInfo.avatarUrl || user.avatarUrl,
                nickName: userInfo.nickName || user.nickName,
                avatar_url: userInfo.avatarUrl || user.avatar_url,
                nickname: userInfo.nickName || user.nickname
              };
              
              // 保存用户信息
              wx.setStorageSync('userInfo', mergedUserInfo);
              getApp().globalData.userInfo = mergedUserInfo;
              getApp().globalData.isLoggedIn = true;
              
              resolve(response.data);
            } else {
              reject(new Error(response.message || '登录失败'));
            }
          }).catch(err => {
            console.error('后端登录请求失败:', err);
            reject(err);
          });
        } else {
          console.error('微信登录失败:', res.errMsg);
          reject(new Error('微信登录失败'));
        }
      },
      fail: (err) => {
        console.error('wx.login调用失败:', err);
        reject(err);
      }
    });
  });
}

// 6. 新增检查登录状态方法，供页面调用
function checkLogin() {
  return getApp().globalData.isLoggedIn;
}

// 7. 新增获取用户信息方法，供页面调用
function getCurrentUser() {
  return getApp().globalData.userInfo;
}

// 8. 新增退出登录方法
function logout() {
  clearLoginInfo();
  wx.redirectTo({
    url: '/pages/login/login'
  });
}

// 导出所有函数，以便在app.js中使用
module.exports = {
  onLaunch,
  checkLoginStatus,
  validateToken,
  clearLoginInfo,
  wxLogin,
  checkLogin,
  getCurrentUser,
  logout
};