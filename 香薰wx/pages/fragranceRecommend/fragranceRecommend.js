// fragranceRecommend.js
const app = getApp()

Page({
  data: {
    fragrances: [],
    allFragrances: [], // 保存所有香薰数据，用于分类过滤
    isLoading: true,
    hasFragrances: false,
    currentCategory: 'all'
  },

  onLoad(options) {
    this.loadFragrances()
  },

  onShow() {
    if (app.globalData.isLoggedIn) {
      this.loadFragrances()
    }
  },

  // 加载香型推荐列表
  loadFragrances() {
    this.setData({
      isLoading: true
    })

    app.request('/fragrance/recommend', 'GET')
      .then(res => {
        console.log('香型推荐数据:', res)
        if (res && res.code === 0 && res.data && Array.isArray(res.data)) {
          // 转换后端返回的数据结构，使其与前端期望的格式匹配
          const formattedFragrances = res.data.map((item, index) => {
            // 根据香型名称设置图片路径
            let imagePath = '';
            const fragranceName = item.fragranceName ? item.fragranceName.toLowerCase() : '';
            const description = item.description ? item.description.toLowerCase() : '';
            
            // 优化图片路径，使用正确的plants目录
            // 优先根据名称匹配基础香型
            if (fragranceName.includes('海洋') || fragranceName.includes('ocean') || fragranceName.includes('清新海洋')) {
              imagePath = '/images/plants/sea.jpg';
            } else if (fragranceName.includes('檀香') || fragranceName.includes('sandalwood')) {
              imagePath = '/images/plants/sandalwood.jpg';
            } else if (fragranceName.includes('雪松') || fragranceName.includes('cedar')) {
              imagePath = '/images/plants/sandalwood.jpg';
            } else if (fragranceName.includes('lavender') || fragranceName.includes('薰衣草')) {
              imagePath = '/images/plants/lavender.jpg';
            } else if (fragranceName.includes('rose') || fragranceName.includes('玫瑰') || fragranceName.includes('经典花香') || fragranceName.includes('浓郁花香')) {
              imagePath = '/images/plants/rose.jpg';
            } else if (fragranceName.includes('bergamot') || fragranceName.includes('佛手柑') || fragranceName.includes('柑橘类')) {
              imagePath = '/images/plants/bergamot.jpg';
            } else if (fragranceName.includes('chamomile') || fragranceName.includes('洋甘菊')) {
              imagePath = '/images/plants/chamomile.jpg';
            } else if (fragranceName.includes('eucalyptus') || fragranceName.includes('桉树')) {
              imagePath = '/images/plants/eucalyptus.jpg';
            } else if (fragranceName.includes('lemon') || fragranceName.includes('柠檬')) {
              imagePath = '/images/plants/lemon.jpg';
            } else if (fragranceName.includes('mint') || fragranceName.includes('薄荷')) {
              imagePath = '/images/plants/mint.jpg';
            } else if (fragranceName.includes('orange blossom') || fragranceName.includes('橙花')) {
              imagePath = '/images/plants/orange blossom.jpg';
            } else if (fragranceName.includes('tea tree') || fragranceName.includes('茶树')) {
              imagePath = '/images/plants/tea tree.jpg';
            } else if (description.includes('海洋') || description.includes('ocean') || description.includes('清新海洋')) {
              imagePath = '/images/plants/sea.jpg';
            } else if (description.includes('檀香') || description.includes('sandalwood')) {
              imagePath = '/images/plants/sandalwood.jpg';
            } else if (description.includes('木质') || description.includes('wood')) {
              imagePath = '/images/plants/sandalwood.jpg';
            } else if (description.includes('柑橘') || description.includes('citrus') || description.includes('柑橘类')) {
              imagePath = '/images/plants/orange blossom.jpg';
            } else if (description.includes('经典花香') || description.includes('浓郁花香')) {
              imagePath = '/images/plants/rose.jpg';
            } else {
              // 默认图片
              imagePath = '/images/plants/lavender.jpg';
            }
            
            // 生成合理的评分（1-5之间，保留一位小数）
            const baseRating = 3.0;
            const randomVariation = Math.random() * 2.0;
            let generatedRating = Math.round((baseRating + randomVariation) * 10) / 10;
            
            // 获取分类
            const category = this.getCategoryFromEffect(item.effect, fragranceName);
            
            // 确保评分在1-5之间
            let finalRating = (item.avgRating && item.avgRating > 0) ? item.avgRating : generatedRating;
            // 确保评分不超过5分
            finalRating = Math.min(Math.max(finalRating, 1.0), 5.0);
            // 确保保留一位小数
            finalRating = Math.round(finalRating * 10) / 10;
            
            return {
              id: item.id,
              name: item.fragranceName,
              imageUrl: item.imageUrl || item.backgroundImage || imagePath,
              description: item.description,
              category: category,
              categoryText: this.getCategoryText(category),
              intensity: 3, // 默认强度为中
              intensityText: '中等',
              rating: finalRating
            };
          })
          
          this.setData({
            fragrances: formattedFragrances,
            allFragrances: formattedFragrances, // 保存所有数据用于分类过滤
            hasFragrances: formattedFragrances.length > 0,
            isLoading: false
          })
        } else {
          this.setData({
            fragrances: [],
            hasFragrances: false,
            isLoading: false
          })
          wx.showToast({
            title: res && res.message ? res.message : '暂无推荐香型',
            icon: 'none'
          })
        }
      })
      .catch(err => {
        console.error('加载香型推荐失败:', err)
        this.setData({
          isLoading: false
        })
        wx.showToast({
          title: '加载失败，请重试',
          icon: 'none'
        })
      })
  },

  // 选择香型分类
  onCategorySelect(e) {
    const category = e.currentTarget.dataset.category
    this.setData({
      currentCategory: category
    })
    // 重新加载数据，这里可以根据分类过滤数据
    // 由于后端接口不支持分类过滤，我们在前端实现过滤
    this.filterFragrancesByCategory(category)
  },

  // 根据分类过滤香型
  filterFragrancesByCategory(category) {
    // 从原始数据中过滤
    let filteredFragrances = this.data.allFragrances
    
    if (category !== 'all') {
      filteredFragrances = filteredFragrances.filter(item => item.category === category)
    }
    
    this.setData({
      fragrances: filteredFragrances,
      hasFragrances: filteredFragrances.length > 0
    })
  },

  // 从香薰效果和名称中提取分类信息
  getCategoryFromEffect(effect, name) {
    // 根据效果描述和香型名称综合判断分类
    const lowerEffect = (effect || '').toLowerCase()
    const lowerName = (name || '').toLowerCase()
    
    // 清新类
    if (lowerEffect.includes('清新') || lowerEffect.includes('海洋') || 
        lowerEffect.includes('微风') || lowerName.includes('fresh') ||
        lowerName.includes('海洋') || lowerName.includes('微风')) {
      return 'fresh'
    }
    // 花香类
    else if (lowerEffect.includes('花香') || lowerEffect.includes('玫瑰') || 
             lowerEffect.includes('茉莉') || lowerEffect.includes('薰衣草') ||
             lowerName.includes('floral') || lowerName.includes('rose') ||
             lowerName.includes('jasmine') || lowerName.includes('lavender')) {
      return 'floral'
    }
    // 木质类
    else if (lowerEffect.includes('木质') || lowerEffect.includes('檀香') || 
             lowerEffect.includes('雪松') || lowerName.includes('woody') ||
             lowerName.includes('sandalwood') || lowerName.includes('cedar')) {
      return 'woody'
    }
    // 果香类
    else if (lowerEffect.includes('果香') || lowerEffect.includes('柠檬') || 
             lowerEffect.includes('柑橘') || lowerName.includes('fruit') ||
             lowerName.includes('lemon') || lowerName.includes('orange') ||
             lowerName.includes('citrus')) {
      return 'fruit'
    }
    // 辛辣类
    else if (lowerEffect.includes('辛辣') || lowerEffect.includes('胡椒') || 
             lowerEffect.includes('肉桂') || lowerName.includes('spice') ||
             lowerName.includes('pepper') || lowerName.includes('cinnamon')) {
      return 'spicy'
    }
    // 果香类（默认）
    else {
      // 如果无法确定分类，根据名称中的关键词分配
      if (lowerName.includes('fruit') || lowerName.includes('柠檬') || lowerName.includes('orange')) {
        return 'fruit'
      }
      return 'fresh' // 默认分类
    }
  },
  
  // 获取分类的中文名称
  getCategoryText(category) {
    const categoryMap = {
      'fresh': '清新',
      'floral': '花香',
      'woody': '木质',
      'fruit': '果香',
      'spicy': '辛辣'
    }
    return categoryMap[category] || '其他'
  },

  // 查看香型详情
  onFragranceTap(e) {
    const fragranceId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/fragranceDetail/fragranceDetail?id=${fragranceId}`
    })
  },

  // 应用到设备
  onApplyToDevice(e) {
    const fragranceId = e.currentTarget.dataset.id
    wx.showActionSheet({
      itemList: ['应用到所有设备', '选择设备应用'],
      success: res => {
        if (res.tapIndex === 0) {
          // 应用到所有设备
          this.applyToAllDevices(fragranceId)
        } else {
          // 选择设备应用
          this.applyToSelectedDevice(fragranceId)
        }
      }
    })
  },

  // 应用到所有设备
  applyToAllDevices(fragranceId) {
    app.request('/fragrance/apply-all', 'POST', { fragranceId })
      .then(res => {
        if (res.code === 0) {
          // 全部成功
          wx.showToast({
            title: '应用成功',
            icon: 'success'
          })
        } else if (res.code === 1) {
          // 全部失败
          wx.showToast({
            title: res.message || '应用失败',
            icon: 'none',
            duration: 3000
          })
        } else if (res.code === 2) {
          // 部分成功
          wx.showModal({
            title: '部分应用成功',
            content: res.message || '部分设备应用成功',
            showCancel: false,
            confirmText: '确定'
          })
        } else {
          // 其他未知错误
          wx.showToast({
            title: res.message || '应用失败',
            icon: 'none',
            duration: 3000
          })
        }
      })
      .catch(err => {
        console.error('应用到所有设备失败:', err)
        wx.showToast({
          title: '应用失败，请重试',
          icon: 'none'
        })
      })
  },

  // 选择设备应用
  applyToSelectedDevice(fragranceId) {
    // 这里应该跳转到选择设备页面
    wx.navigateTo({
      url: `../deviceList/deviceList?selectMode=true&fragranceId=${fragranceId}`
    })
  },
  
  // 下拉刷新
  onPullDownRefresh() {
    this.loadFragrances();
    
    setTimeout(() => {
      wx.stopPullDownRefresh();
      wx.showToast({
        title: '刷新成功',
        icon: 'success'
      });
    }, 500);
  }
})