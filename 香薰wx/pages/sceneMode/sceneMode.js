// sceneMode.js
const app = getApp()

// 获取对象长度的辅助函数
function getObjectLength(obj) {
  let count = 0;
  for (let key in obj) {
    if (obj.hasOwnProperty(key)) {
      count++;
    }
  }
  return count;
}

// 安全的JSON解析函数
function safeJSONParse(str) {
  try {
    return JSON.parse(str);
  } catch (e) {
    return null;
  }
}

// 安全的JSON字符串化函数
function safeJSONStringify(obj) {
  try {
    return JSON.stringify(obj);
  } catch (e) {
    return '{}';
  }
}

Page({
  data: {
    // 当前选项卡
    currentTab: 'official',
    
    // 官方场景数据
    officialScenes: [],
    
    // 智能推荐数据
    smartScenes: [],
    
    // 设备ID
    deviceId: null,
    
    // 弹窗状态
    showModal: false,
    
    // 自定义场景数据
    customScene: {
      name: '',
      description: '',
      color: '#FF6B6B'
    },
    
    // 颜色选项
    colorOptions: [
      { id: 1, color: '#FF6B6B' },
      { id: 2, color: '#4ECDC4' },
      { id: 3, color: '#45B7D1' },
      { id: 4, color: '#96CEB4' },
      { id: 5, color: '#FFEAA7' },
      { id: 6, color: '#DDA0DD' },
      { id: 7, color: '#98D8C8' },
      { id: 8, color: '#F7DC6F' }
    ]
  },

  onLoad(options) {
    // 保存设备ID到页面数据中
    if (options.deviceId) {
      this.setData({
        deviceId: options.deviceId
      })
    }
    
    // 加载官方场景数据
    this.loadOfficialScenes()
    
    // 加载智能推荐数据
    this.loadSmartScenes()
  },

  onUnload() {
    // 清理可能的定时器和资源，防止内存泄漏
    if (this.data.refreshTimer) {
      clearInterval(this.data.refreshTimer)
      this.setData({
        refreshTimer: null
      })
    }
    
    // 清理防抖定时器
    if (this.data.debounceTimer) {
      clearTimeout(this.data.debounceTimer)
      this.setData({
        debounceTimer: null
      })
    }
  },

  onHide() {
    // 页面隐藏时清理资源
    if (this.data.refreshTimer) {
      clearInterval(this.data.refreshTimer)
      this.setData({
        refreshTimer: null
      })
    }
  },

  onShow() {
    // 页面显示时可以重新加载数据
    // 这里不自动加载，避免频繁请求
  },

  // 切换选项卡
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({
      currentTab: tab
    })
    
    // 如果切换到智能推荐选项卡，刷新推荐数据
    if (tab === 'smart') {
      this.loadSmartScenes()
    }
  },

  // 获取随机场景图片
  getRandomSceneImage() {
    const sceneImages = [
      '/images/scenes/calm bedroom.jpg',
      '/images/scenes/work from home desk.jpg',
      '/images/scenes/romantic.jpg',
      '/images/scenes/mindfulness space.jpg',
      '/images/scenes/reading.jpg',
      '/images/scenes/sleep.jpg',
      '/images/scenes/office.jpg',
      '/images/scenes/yoga.jpg',
      '/images/scenes/meditation.jpg'
    ]
    const randomIndex = Math.floor(Math.random() * sceneImages.length)
    return sceneImages[randomIndex]
  },

  // 加载官方场景数据
  loadOfficialScenes() {
    // 从后端获取官方场景数据
    app.request('/scene/official', 'GET')
      .then(res => {
        if (res.code === 0 && res.data && res.data.length > 0) {
          // 解析API返回的数据，将parameters转换为params对象
          const processedScenes = [];
          for (let i = 0; i < res.data.length; i++) {
            const scene = res.data[i];
            try {
              // 检查parameters字段的类型，如果是字符串则解析为JSON对象，否则直接使用
              let params = scene.parameters;
              if (typeof params === 'string') {
                params = safeJSONParse(params);
              }
              // 构建前端需要的格式，同时保留完整的原始参数
              processedScenes.push({
                id: scene.id,
                name: scene.patternName,
                description: scene.description,
                image: this.getRandomSceneImage(), // 使用随机图片
                tags: [], // 后端没有返回tags，使用空数组
                // 保留完整的原始参数
                originalParams: params,
                // 构建前端显示需要的参数结构
                params: {
                  power: params.power || false,
                  pump1: params.pump1_intensity || 0,
                  pump2: params.pump2_intensity || 0,
                  lightColor: params.light_color || '#ffffff',
                  lightBrightness: params.light_brightness || 50
                }
              });
            } catch (err) {
            }
          }
          
          this.setData({
            officialScenes: processedScenes
          })
        } else {
          console.error('获取官方场景失败:', res.message)
          // 使用模拟数据作为后备
          this.loadMockOfficialScenes()
        }
      })
      .catch(err => {
          // 使用模拟数据作为后备
          this.loadMockOfficialScenes()
        })
  },

  // 加载模拟官方场景数据
  loadMockOfficialScenes() {
    const mockOfficialScenes = [
      {
        id: 1,
        name: '放松模式',
        description: '舒缓压力，放松身心，适合下班后的休息时光',
        image: '/images/scenes/calm bedroom.jpg',
        tags: ['舒缓', '减压', '放松'],
        params: {
          pump1: 30,
          pump2: 20,
          lightColor: '#4fc3f7',
          lightBrightness: 40
        }
      },
      {
        id: 2,
        name: '专注模式',
        description: '提高注意力，增强专注力，适合工作学习时使用',
        image: '/images/scenes/work from home desk.jpg',
        tags: ['专注', '提神', '高效'],
        params: {
          pump1: 60,
          pump2: 40,
          lightColor: '#ffffff',
          lightBrightness: 80
        }
      },
      {
        id: 3,
        name: '睡眠模式',
        description: '营造宁静氛围，帮助入睡，提升睡眠质量',
        image: '/images/scenes/calm bedroom.jpg',
        tags: ['助眠', '宁静', '舒适'],
        params: {
          pump1: 15,
          pump2: 10,
          lightColor: '#ffd700',
          lightBrightness: 20
        }
      },
      {
        id: 4,
        name: '浪漫模式',
        description: '温馨浪漫氛围，适合与爱人共度的美好时光',
        image: '/images/scenes/romantic.jpg',
        tags: ['浪漫', '温馨', '约会'],
        params: {
          pump1: 45,
          pump2: 35,
          lightColor: '#f44336',
          lightBrightness: 50
        }
      },
      {
        id: 5,
        name: '冥想模式',
        description: '营造安静的冥想环境，帮助您放松身心',
        image: '/images/scenes/mindfulness space.jpg',
        tags: ['安静', '冥想', '放松'],
        params: {
          pump1: 25,
          pump2: 15,
          lightColor: '#9c27b0',
          lightBrightness: 30
        }
      }
    ]
    
    this.setData({
      officialScenes: mockOfficialScenes
    })
  },

  // 加载智能推荐场景
  loadSmartScenes() {
    // 获取用户ID
    const userId = wx.getStorageSync('userId') || 1;
    
    // 先尝试获取已有的智能推荐
    wx.request({
      url: app.globalData.apiBaseUrl + '/scene/smart',
      method: 'GET',
      success: (res) => {
        if (res.data.code === 0 && res.data.data.length > 0) {
          const smartScenesData = [];
          for (let i = 0; i < res.data.data.length; i++) {
            const scene = res.data.data[i];
            smartScenesData.push({
              id: scene.id,
              name: scene.patternName,
              reason: scene.description,
              generatedTime: this.formatTime(scene.createdAt),
              params: this.parseParams(scene.parameters)
            });
          }
          this.setData({
            smartScenes: smartScenesData
          });
          
          wx.showToast({
            title: '智能推荐已更新',
            icon: 'success'
          });
        } else {
          // 如果没有智能推荐，则显示模拟数据
          this.loadMockSmartScenes();
        }
      },
      fail: (err) => {
        // 如果获取失败，则显示模拟数据
        this.loadMockSmartScenes();
      }
    });
  },
  
  // 生成智能推荐场景
  generateSmartScenes() {
    // 获取用户ID
    const userId = wx.getStorageSync('userId') || 1;
    
    wx.showLoading({
      title: '生成智能推荐中...',
    });
    
    wx.request({
      url: app.globalData.apiBaseUrl + '/scene/smart/generate',
      method: 'POST',
      data: {
        userId: userId
      },
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 0) {
          const smartScenesData = [];
          for (let i = 0; i < res.data.data.length; i++) {
            const scene = res.data.data[i];
            smartScenesData.push({
              id: scene.id,
              name: scene.patternName,
              reason: scene.description,
              generatedTime: this.formatTime(scene.createdAt),
              params: this.parseParams(scene.parameters)
            });
          }
          this.setData({
            smartScenes: smartScenesData
          });
          
          wx.showToast({
            title: '智能推荐已更新',
            icon: 'success'
          });
        } else {
          wx.showToast({
            title: '生成智能推荐失败',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.hideLoading();
        wx.showToast({
          title: '生成智能推荐失败',
          icon: 'none'
        });
      }
    });
  },

  // 加载模拟智能推荐数据
  loadMockSmartScenes() {
    const now = new Date()
    const timeStr = now.getHours() + ':' + (now.getMinutes() < 10 ? '0' : '') + now.getMinutes()
    
    const mockSmartScenes = [
      {
        id: 101,
        name: '您的晨间模式',
        reason: '根据您在工作上午的使用习惯生成，帮助您开始充满活力的一天',
        generatedTime: timeStr + ' 生成',
        params: {
          pump1: 40,
          pump2: 30,
          lightColor: '#ffffff',
          lightBrightness: 70
        },
        image: '/images/scenes/mindfulness space.jpg'
      },
      {
        id: 102,
        name: '您的晚间放松模式',
        reason: '基于您晚上偏好的香薰强度和灯光亮度，营造舒适的休息环境',
        generatedTime: timeStr + ' 生成',
        params: {
          pump1: 25,
          pump2: 20,
          lightColor: '#ffd700',
          lightBrightness: 35
        },
        image: '/images/scenes/calm bedroom.jpg'
      },
      {
        id: 103,
        name: '您的周末阅读模式',
        reason: '根据您周末的阅读习惯和偏好，提供最适合的香薰氛围',
        generatedTime: timeStr + ' 生成',
        params: {
          pump1: 35,
          pump2: 25,
          lightColor: '#4fc3f7',
          lightBrightness: 60
        },
        image: '/images/scenes/reading.jpg'
      }
    ]
    
    this.setData({
      smartScenes: mockSmartScenes
    })
  },

  // 格式化时间
  formatTime(dateString) {
    if (!dateString) return '';
    
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = date.getMonth() + 1;
    const day = date.getDate();
    const hour = date.getHours();
    const minute = date.getMinutes();
    
    return year + '-' + (month < 10 ? '0' : '') + month + '-' + (day < 10 ? '0' : '') + day + ' ' + (hour < 10 ? '0' : '') + hour + ':' + (minute < 10 ? '0' : '') + minute;
  },
  
  // 解析参数
  parseParams(paramsString) {
    if (!paramsString) {
      return {
        pump1: 0,
        pump2: 0,
        lightColor: "#FFFFFF",
        lightBrightness: 50
      };
    }
    
    try {
      const params = typeof paramsString === 'string' ? safeJSONParse(paramsString) : paramsString;
      return {
        pump1: params.pump1_intensity || params.pump1Intensity || 0,
        pump2: params.pump2_intensity || params.pump2Intensity || 0,
        lightColor: params.light_color || params.lightColor || "#FFFFFF",
        lightBrightness: params.light_brightness || params.lightBrightness || 50
      };
    } catch (e) {
      return {
        pump1: 0,
        pump2: 0,
        lightColor: "#FFFFFF",
        lightBrightness: 50
      };
    }
  },
  
  // 刷新智能推荐
  refreshSmartScenes() {
    wx.showLoading({
      title: '正在生成推荐...',
      mask: true
    });
    
    // 获取用户ID
    const userId = wx.getStorageSync('userId') || 1;
    
    // 调用后端API生成智能推荐
    wx.request({
      url: app.globalData.apiBaseUrl + '/scene/smart/generate',
      method: 'POST',
      data: {
        userId: userId
      },
      success: (res) => {
        wx.hideLoading();
        if (res.data.code === 0 && res.data.data.length > 0) {
          // 重新加载智能推荐
          this.loadSmartScenes();
          wx.showToast({
            title: '推荐已更新',
            icon: 'success'
          });
        } else {
          // 如果没有生成数据，显示模拟数据
          this.loadMockSmartScenes();
          wx.showToast({
            title: '使用模拟数据',
            icon: 'none'
          });
        }
      },
      fail: (err) => {
        wx.hideLoading();
        // 如果生成失败，显示模拟数据
        this.loadMockSmartScenes();
        wx.showToast({
          title: '使用模拟数据',
          icon: 'none'
        });
      }
    });
  },

  // 点击官方场景卡片
  onOfficialSceneTap(e) {
    const scene = e.currentTarget.dataset.scene
  },

  // 点击智能场景卡片
  onSmartSceneTap(e) {
    const scene = e.currentTarget.dataset.scene
  },

  // 应用官方场景
  applyOfficialScene(e) {
    const scene = e.currentTarget.dataset.scene
    this.applyScene(scene, 'official')
  },

  // 应用智能场景
  applySmartScene(e) {
    const scene = e.currentTarget.dataset.scene
    this.applyScene(scene, 'smart')
  },

  // 应用场景的通用方法
  applyScene(scene, type) {
    if (!this.data.deviceId) {
      wx.showToast({
        title: '请先选择设备',
        icon: 'none'
      })
      return
    }
    
    wx.showLoading({
      title: '正在应用场景',
    })
    
    // 构建请求参数，优先使用从后端获取的完整原始参数
    // 如果没有原始参数（模拟数据），则构建参数
    let sceneParams = {};
    if (scene.originalParams) {
      // 使用完整的原始参数
      sceneParams = scene.originalParams;
    } else {
      // 模拟数据的后备处理
      sceneParams = {
        power: scene.params.power || false,
        pump1: {
          on: scene.params.pump1 > 0,
          intensity: scene.params.pump1
        },
        pump2: {
          on: scene.params.pump2 > 0,
          intensity: scene.params.pump2
        },
        light: {
          on: scene.params.lightBrightness > 0,
          color: scene.params.lightColor,
          brightness: scene.params.lightBrightness
        }
      };
    }
    
    const requestData = {
      deviceId: this.data.deviceId,
      sceneId: scene.id,
      sceneType: type,
      params: sceneParams
    }
    
    // 发送应用场景请求，使用正确的API路径
    app.request(`/scene/apply`, 'POST', requestData)
      .then(res => {
        wx.hideLoading()
        if (res.code === 0) {
          wx.showToast({
            title: '场景应用成功',
            icon: 'success'
          })
          
          // 解析API返回的设备状态（嵌套结构）
          let deviceStatus = {};
          try {
            // 如果API返回的数据不为空，则使用API返回的数据
            // 如果API返回的数据为空，则使用场景参数构建设备状态
            if (typeof res.data === 'string' && res.data) {
              deviceStatus = safeJSONParse(res.data);
            } else if (res.data && getObjectLength(res.data) > 0) {
              deviceStatus = res.data;
            } else {
              // API返回为空，使用场景参数构建设备状态
              deviceStatus = {
                power: true,
                pump1: {
                  on: scene.params.pump1 > 0,
                  intensity: scene.params.pump1
                },
                pump2: {
                  on: scene.params.pump2 > 0,
                  intensity: scene.params.pump2
                },
                light: {
                  on: scene.params.lightBrightness > 0,
                  color: scene.params.lightColor,
                  brightness: scene.params.lightBrightness
                }
              };
            }
            
            // 将嵌套结构转换为设备控制页面需要的扁平结构
            const flatStatus = {};
            for (const key in deviceStatus) {
              if (deviceStatus.hasOwnProperty(key)) {
                flatStatus[key] = deviceStatus[key];
              }
            }
            
            // 处理power字段
            flatStatus.power = flatStatus.power !== undefined ? 
              (typeof flatStatus.power === 'object' ? flatStatus.power.on : flatStatus.power) : 
              true;
            
            // 处理嵌套的pump1结构
            if (flatStatus.pump1) {
              flatStatus.pump1On = flatStatus.pump1.on || true;
              flatStatus.pump1Intensity = flatStatus.pump1.intensity || scene.params.pump1 || 0;
            } else {
              flatStatus.pump1On = scene.params.pump1 > 0;
              flatStatus.pump1Intensity = scene.params.pump1 || 0;
            }
            
            // 处理嵌套的pump2结构
            if (flatStatus.pump2) {
              flatStatus.pump2On = flatStatus.pump2.on || true;
              flatStatus.pump2Intensity = flatStatus.pump2.intensity || scene.params.pump2 || 0;
            } else {
              flatStatus.pump2On = scene.params.pump2 > 0;
              flatStatus.pump2Intensity = scene.params.pump2 || 0;
            }
            
            // 处理嵌套的light结构
            if (flatStatus.light) {
              flatStatus.lightOn = flatStatus.light.on || true;
              flatStatus.lightColor = flatStatus.light.color || scene.params.lightColor || '#ffffff';
              flatStatus.lightBrightness = flatStatus.light.brightness || scene.params.lightBrightness || 50;
            } else {
              flatStatus.lightOn = scene.params.lightBrightness > 0;
              flatStatus.lightColor = scene.params.lightColor || '#ffffff';
              flatStatus.lightBrightness = scene.params.lightBrightness || 50;
            }
            
            // 使用转换后的扁平结构
            deviceStatus = flatStatus;
          } catch (e) {
            // 如果解析失败，使用场景参数构建设备状态
            deviceStatus = {
              power: true,
              pump1On: scene.params.pump1 > 0,
              pump1Intensity: scene.params.pump1 || 0,
              pump2On: scene.params.pump2 > 0,
              pump2Intensity: scene.params.pump2 || 0,
              lightOn: scene.params.lightBrightness > 0,
              lightColor: scene.params.lightColor || '#ffffff',
              lightBrightness: scene.params.lightBrightness || 50
            };
          }
          
          // 跳转到设备详情页面，并传递最新的设备状态
          wx.navigateTo({
            url: '/pages/deviceDetail/deviceDetail?id=' + this.data.deviceId + '&deviceSn=' + this.data.deviceId + '&status=' + encodeURIComponent(safeJSONStringify(deviceStatus))
          })
        } else {
          wx.showToast({
            title: res.message || '应用场景失败',
            icon: 'none'
          })
        }
      })
      .catch(err => {
        wx.hideLoading()
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        })
      })
  },

  // 打开自定义场景弹窗
  onCustomScene() {
    this.setData({
      showModal: true,
      customScene: {
        name: '',
        description: '',
        color: '#FF6B6B'
      }
    })
  },

  // 关闭弹窗
  onCloseModal() {
    this.setData({
      showModal: false
    })
  },

  // 输入场景名称
  onNameInput(e) {
    this.setData({
      'customScene.name': e.detail.value
    })
  },

  // 输入场景描述
  onDescInput(e) {
    this.setData({
      'customScene.description': e.detail.value
    })
  },

  // 选择颜色
  onSelectColor(e) {
    const color = e.currentTarget.dataset.color
    this.setData({
      'customScene.color': color
    })
  },

  // 保存自定义场景
  onSaveScene() {
    const customScene = this.data.customScene;
    const name = customScene.name;
    const description = customScene.description;
    const color = customScene.color;
    
    // 验证输入
    if (!name.trim()) {
      wx.showToast({
        title: '请输入场景名称',
        icon: 'none'
      })
      return
    }
    
    if (!description.trim()) {
      wx.showToast({
        title: '请输入场景描述',
        icon: 'none'
      })
      return
    }
    
    // 创建新场景
    const newScene = {
      id: this.data.officialScenes.length + 1,
      name: name.trim(),
      description: description.trim(),
      image: '/images/scenes/custom-scene.jpg',
      tags: ['自定义'],
      color: color,
      params: {
        pump1: 50,
        pump2: 50,
        lightColor: color,
        lightBrightness: 50
      }
    }
    
    // 添加到场景列表
    const newOfficialScenes = [];
    for (let i = 0; i < this.data.officialScenes.length; i++) {
      newOfficialScenes.push(this.data.officialScenes[i]);
    }
    newOfficialScenes.push(newScene);
    
    this.setData({
      officialScenes: newOfficialScenes,
      showModal: false
    })
    
    // 显示成功提示
    wx.showToast({
      title: '场景创建成功',
      icon: 'success'
    })
  }
})