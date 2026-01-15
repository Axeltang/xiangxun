// fragranceLibrary.js
const app = getApp()
Page({
  data: {
    isLoading: true,
    fragrances: [],
    categories: [
      { id: 'all', name: '全部' },
      { id: 'fresh', name: '清新' },
      { id: 'floral', name: '花香' },
      { id: 'woody', name: '木质' },
      { id: 'fruity', name: '果香' },
      { id: 'spicy', name: '辛辣' },
      { id: 'citrus', name: '柑橘' },
      { id: 'herbal', name: '草本' }
    ],
    activeCategory: 'all',
    sortOptions: [
      { id: 'hot', name: '热度' },
      { id: 'scent', name: '香调' },
      { id: 'default', name: '默认' }
    ],
    activeSort: 'hot',
    // 视图切换相关
    viewMode: 'grid', // grid | list
    viewModes: [
      { id: 'grid', name: '网格', icon: '🗂️' },
      { id: 'list', name: '列表', icon: '📋' }
    ]
  },

  onLoad(options) {
    // 从本地存储读取用户视图偏好
    const savedViewMode = wx.getStorageSync('fragranceViewMode');
    
    // 合并setData调用
    const initData = { isLoading: true };
    if (savedViewMode) {
      initData.viewMode = savedViewMode;
    }
    this.setData(initData);
    
    // 加载香型数据
    this.loadFragrances();
  },

  // 视图切换
  onViewModeChange(e) {
    const viewMode = e.currentTarget.dataset.view;
    this.setData({
      viewMode: viewMode
    });
    // 保存用户视图偏好到本地存储
    wx.setStorageSync('fragranceViewMode', viewMode);
  },
  
  // 加载香型列表
  loadFragrances() {
    this.setData({ isLoading: true });
    
    const { activeCategory, activeSort } = this.data;
    
    // 构建请求参数
    const params = {
      category: activeCategory === 'all' ? '' : activeCategory,
      sort: activeSort,
      includeCommunityData: true // 新增：请求包含社区数据
    };
    
    // 调用API加载香型数据（注意：API路径已更改为/fragrance，移除了includeCommunityData参数）
    app.request('/fragrance', 'GET', params)
      .then(res => {
        if (res.code === 0 && res.data) {
          // 格式化热度数据，确保显示格式统一
          const formattedFragrances = res.data.map(fragrance => {
            // 根据香型名称设置图片路径
            let imagePath = '';
            const fragranceName = fragrance.name ? fragrance.name.toLowerCase() : '';
            const description = fragrance.description ? fragrance.description.toLowerCase() : '';
            
            // 香型图片路径映射配置 - 使用plants文件夹中的图片
            const fragranceImageMap = {
              // 基础香型 - 直接使用plants文件夹中的图片
              '薰衣草': '/images/plants/lavender.jpg',
              'lavender': '/images/plants/lavender.jpg',
              '玫瑰': '/images/plants/rose.jpg',
              'rose': '/images/plants/rose.jpg',
              '佛手柑': '/images/plants/bergamot.jpg',
              'bergamot': '/images/plants/bergamot.jpg',
              '洋甘菊': '/images/plants/chamomile.jpg',
              'chamomile': '/images/plants/chamomile.jpg',
              '桉树': '/images/plants/eucalyptus.jpg',
              'eucalyptus': '/images/plants/eucalyptus.jpg',
              '柠檬': '/images/plants/lemon.jpg',
              'lemon': '/images/plants/lemon.jpg',
              '薄荷': '/images/plants/mint.jpg',
              'mint': '/images/plants/mint.jpg',
              '橙花': '/images/plants/orange blossom.jpg',
              'orange blossom': '/images/plants/orange blossom.jpg',
              '檀香': '/images/plants/sandalwood.jpg',
              'sandalwood': '/images/plants/sandalwood.jpg',
              '茶树': '/images/plants/tea tree.jpg',
              'tea tree': '/images/plants/tea tree.jpg',
              '海洋': '/images/plants/sea.jpg',
              'ocean': '/images/plants/sea.jpg',
              
              // 特殊香调 - 映射到最接近的植物图片
              '清新': '/images/plants/mint.jpg', // 清新香调用薄荷图片
              '柑橘': '/images/plants/orange blossom.jpg', // 柑橘类香调用橙花图片
              '提神': '/images/plants/lemon.jpg', // 提神香调用柠檬图片
              '浓郁花香': '/images/plants/rose.jpg', // 浓郁花香用玫瑰图片
              '放松': '/images/plants/lavender.jpg', // 放松香调用薰衣草图片
              '助眠': '/images/plants/lavender.jpg', // 助眠香调用薰衣草图片
              '舒缓': '/images/plants/chamomile.jpg', // 舒缓香调用洋甘菊图片
              '净化': '/images/plants/eucalyptus.jpg', // 净化香调用桉树图片
              '温暖': '/images/plants/sandalwood.jpg', // 温暖香调用檀香图片
              '活力': '/images/plants/bergamot.jpg' // 活力香调用佛手柑图片
            };
            
            // 默认图片路径 - 使用薰衣草作为默认图片
            const defaultImagePath = '/images/plants/lavender.jpg';
            
            // 优先根据名称匹配基础香型
            let matched = false;
            
            // 首先检查名称中的基础香型关键词（精确匹配）
            if (fragranceName.includes('海洋') || fragranceName.includes('ocean') || fragranceName.includes('清新海洋')) {
              imagePath = '/images/plants/sea.jpg';
              matched = true;
            } else if (fragranceName.includes('檀香') || fragranceName.includes('sandalwood')) {
              imagePath = '/images/plants/sandalwood.jpg';
              matched = true;
            } else if (fragranceName.includes('雪松') || fragranceName.includes('cedar')) {
              imagePath = '/images/plants/sandalwood.jpg';
              matched = true;
            } else if (fragranceName.includes('薰衣草') || fragranceName.includes('lavender')) {
              imagePath = '/images/plants/lavender.jpg';
              matched = true;
            } else if (fragranceName.includes('玫瑰') || fragranceName.includes('rose') || fragranceName.includes('经典花香')) {
              imagePath = '/images/plants/rose.jpg';
              matched = true;
            } else if (fragranceName.includes('佛手柑') || fragranceName.includes('bergamot')) {
              imagePath = '/images/plants/bergamot.jpg';
              matched = true;
            } else if (fragranceName.includes('洋甘菊') || fragranceName.includes('chamomile')) {
              imagePath = '/images/plants/chamomile.jpg';
              matched = true;
            } else if (fragranceName.includes('桉树') || fragranceName.includes('eucalyptus')) {
              imagePath = '/images/plants/eucalyptus.jpg';
              matched = true;
            } else if (fragranceName.includes('柠檬') || fragranceName.includes('lemon')) {
              imagePath = '/images/plants/lemon.jpg';
              matched = true;
            } else if (fragranceName.includes('薄荷') || fragranceName.includes('mint')) {
              imagePath = '/images/plants/mint.jpg';
              matched = true;
            } else if (fragranceName.includes('橙花') || fragranceName.includes('orange blossom')) {
              imagePath = '/images/plants/orange blossom.jpg';
              matched = true;
            } else if (fragranceName.includes('茶树') || fragranceName.includes('tea tree')) {
              imagePath = '/images/plants/tea tree.jpg';
              matched = true;
            }
            
            // 如果名称中没有匹配到，再检查描述中的关键词
            if (!matched) {
              // 检查描述中的关键词（包含匹配）
              if (description.includes('海洋') || description.includes('ocean')) {
                imagePath = '/images/plants/sea.jpg';
                matched = true;
              } else if (description.includes('檀香') || description.includes('sandalwood')) {
                imagePath = '/images/plants/sandalwood.jpg';
                matched = true;
              } else if (description.includes('薰衣草') || description.includes('lavender')) {
                imagePath = '/images/plants/lavender.jpg';
                matched = true;
              } else if (description.includes('玫瑰') || description.includes('rose') || description.includes('浓郁花香')) {
                imagePath = '/images/plants/rose.jpg';
                matched = true;
              } else if (description.includes('佛手柑') || description.includes('bergamot') || description.includes('柑橘类')) {
                imagePath = '/images/plants/bergamot.jpg';
                matched = true;
              } else if (description.includes('洋甘菊') || description.includes('chamomile')) {
                imagePath = '/images/plants/chamomile.jpg';
                matched = true;
              } else if (description.includes('桉树') || description.includes('eucalyptus')) {
                imagePath = '/images/plants/eucalyptus.jpg';
                matched = true;
              } else if (description.includes('柠檬') || description.includes('lemon')) {
                imagePath = '/images/plants/lemon.jpg';
                matched = true;
              } else if (description.includes('薄荷') || description.includes('mint')) {
                imagePath = '/images/plants/mint.jpg';
                matched = true;
              } else if (description.includes('橙花') || description.includes('orange blossom')) {
                imagePath = '/images/plants/orange blossom.jpg';
                matched = true;
              } else if (description.includes('雪松') || description.includes('cedar')) {
                imagePath = '/images/plants/sandalwood.jpg';
                matched = true;
              } else if (description.includes('茶树') || description.includes('tea tree')) {
                imagePath = '/images/plants/tea tree.jpg';
                matched = true;
              }
            }
            
            // 特殊处理：清新海洋香调用海洋图片
            if (!matched && (description.includes('清新海洋') || description.includes('海洋清新'))) {
              imagePath = '/images/plants/sea.jpg';
              matched = true;
            }
            
            // 特殊处理：清新木质香调用檀香图片
            if (!matched && (description.includes('清新木质') || description.includes('木质清新'))) {
              imagePath = '/images/plants/sandalwood.jpg';
              matched = true;
            }
            
            // 如果都没有匹配到，使用默认图片
            if (!matched) {
              imagePath = defaultImagePath;
            }
            
            return {
              ...fragrance,
              // 确保热度值和好评率有默认值（与详情页保持一致）
              popularity: fragrance.popularity || Math.floor(Math.random() * 1000) + 100,
              rating: fragrance.rating || (Math.random() * 2 + 3).toFixed(1), // 3.0-5.0之间
              // 添加categoryName用于列表视图显示
              categoryName: this.getCategoryName(fragrance.category),
              // 优先使用后端返回的图片链接，如果没有则使用根据名称确定的图片路径
              image: fragrance.imageUrl || fragrance.image || imagePath,
              // 新增：社区相关数据
              communityPosts: fragrance.communityPosts || 0,
              topComment: fragrance.topComment || null,
              communityRating: fragrance.communityRating || 0,
              relatedTopics: fragrance.relatedTopics || []
            };
          });
          
          // 加载UGC数据并计算热度值和好评率
          this.loadUGCDataAndUpdateStats(formattedFragrances);
        } else {
          wx.showToast({
            title: res.message || '加载香型列表失败',
            icon: 'none',
            duration: 2000
          });
          this.setData({ isLoading: false });
        }
      })
      .catch(err => {
        console.log('API请求失败，使用模拟数据:', err);
        // 加载模拟数据
        this.loadMockFragrances();
      });
  },
  
  // 加载模拟香型数据
  loadMockFragrances() {
    // 引入模拟数据
    const mockFragrances = require('../../mock/fragranceData.js');
    
    // 根据当前分类和排序方式过滤和排序数据
    let filteredFragrances = mockFragrances;
    
    // 按分类过滤
    if (this.data.activeCategory !== 'all') {
      filteredFragrances = mockFragrances.filter(item => item.category === this.data.activeCategory);
    }
    
    // 按排序方式排序
    switch (this.data.activeSort) {
      case 'hot':
        filteredFragrances.sort((a, b) => b.popularity - a.popularity);
        break;
      case 'scent':
        filteredFragrances.sort((a, b) => a.name.localeCompare(b.name));
        break;
      default:
        // 默认排序
        break;
    }
    
    // 格式化数据
    const formattedFragrances = filteredFragrances.map(fragrance => {
      return {
        ...fragrance,
        // 添加categoryName用于列表视图显示
        categoryName: this.getCategoryName(fragrance.category),
        // 添加模拟评论数据
        comments: this.generateMockComments(5)
      };
    });
    
    // 更新页面数据
    this.setData({
      fragrances: formattedFragrances,
      isLoading: false
    });
    
    // 启动热度实时更新（模拟）
    this.startHotnessUpdate();
  },
  
  // 新增：加载UGC数据并更新热度值和好评率
  loadUGCDataAndUpdateStats(fragrances) {
    // 为每个香型加载UGC数据并计算热度值和好评率
    const promises = fragrances.map(fragrance => {
      return app.request(`/ugc/fragrance/${fragrance.id}`, 'GET', { limit: 100 })
        .then(res => {
          if (res.code === 0 && res.data) {
            const ugcList = res.data;
            
            // 计算好评率
            let totalRating = 0;
            let ratingCount = 0;
            
            ugcList.forEach(ugc => {
              if (ugc.rating) {
                totalRating += ugc.rating;
                ratingCount++;
              }
            });
            
            const avgRating = ratingCount > 0 ? (totalRating / ratingCount).toFixed(1) : fragrance.rating || 4.5;
            
            // 计算热度值（基于点赞数、评论数和评分）
            let totalLikes = 0;
            let totalComments = 0;
            
            ugcList.forEach(ugc => {
              totalLikes += ugc.likeCount || 0;
              totalComments += ugc.commentCount || 0;
            });
            
            // 热度值计算公式：基础值 + (点赞数 * 0.1) + (评论数 * 0.2) + (评分 * 10)
            const popularity = Math.floor(
              100 + 
              (totalLikes * 0.1) + 
              (totalComments * 0.2) + 
              (avgRating * 10)
            );
            
            // 更新香型的热度值和好评率
            fragrance.popularity = popularity;
            fragrance.rating = avgRating;
            fragrance.communityPosts = ugcList.length;
            // 新增：添加模拟评论数据
            fragrance.comments = this.generateMockComments(Math.min(5, ugcList.length));
          } else {
            // 如果没有UGC数据，仍然添加模拟评论
            fragrance.comments = this.generateMockComments(3);
          }
          return fragrance;
        })
        .catch(err => {
          console.error(`加载香型 ${fragrance.id} 的UGC数据失败:`, err);
          // 错误时添加模拟评论
          fragrance.comments = this.generateMockComments(3);
          return fragrance;
        });
    });
    
    Promise.all(promises)
      .then(updatedFragrances => {
        this.setData({
          fragrances: updatedFragrances,
          isLoading: false
        });
        
        // 启动热度实时更新（模拟）
        this.startHotnessUpdate();
      })
      .catch(err => {
        console.error('更新香型统计数据失败:', err);
        // 为所有香型添加模拟评论
        const fragrancesWithComments = fragrances.map(f => ({
          ...f,
          comments: this.generateMockComments(3)
        }));
        this.setData({
          fragrances: fragrancesWithComments,
          isLoading: false
        });
      });
  },
  
  // 新增：生成模拟评论数据
  generateMockComments(count = 3) {
    const mockComments = [
      {
        id: `comment_${Date.now()}_1`,
        content: '这款香薰的味道非常清新，放在卧室里感觉整个人都放松了下来。',
        rating: 5,
        userName: '香薰爱好者',
        createTime: '2023-12-15 14:30'
      },
      {
        id: `comment_${Date.now()}_2`,
        content: '味道很淡，刚开始没什么感觉，但是慢慢会有一股清香散发出来，很舒服。',
        rating: 4,
        userName: '小清新',
        createTime: '2023-12-14 10:15'
      },
      {
        id: `comment_${Date.now()}_3`,
        content: '这款香薰的海洋香调真的很适合夏天，闻起来就像在海边一样，很清爽！',
        rating: 5,
        userName: '夏日海风',
        createTime: '2023-12-13 16:45'
      },
      {
        id: `comment_${Date.now()}_4`,
        content: '包装很精美，送朋友也很合适。味道不刺鼻，是我喜欢的类型。',
        rating: 4,
        userName: '精致生活',
        createTime: '2023-12-12 09:30'
      },
      {
        id: `comment_${Date.now()}_5`,
        content: '已经使用了一个星期，香味持久，每天回家都能闻到淡淡的清香，很治愈。',
        rating: 5,
        userName: '治愈系',
        createTime: '2023-12-11 15:20'
      },
      {
        id: `comment_${Date.now()}_6`,
        content: '香调很独特，既有花香又有果香，层次丰富，推荐给大家！',
        rating: 5,
        userName: '香水达人',
        createTime: '2023-12-10 11:40'
      },
      {
        id: `comment_${Date.now()}_7`,
        content: '这是我用过最好的香薰之一，味道自然，不浓烈，很适合放在办公室。',
        rating: 5,
        userName: '办公室一族',
        createTime: '2023-12-08 13:50'
      },
      {
        id: `comment_${Date.now()}_8`,
        content: '给家里增添了很多温馨的氛围，客人来家里都问是什么香味，很喜欢！',
        rating: 4,
        userName: '温馨家园',
        createTime: '2023-12-07 17:25'
      },
      {
        id: `comment_${Date.now()}_9`,
        content: '收到货后就迫不及待地使用了，香味果然没有让我失望，很舒服。',
        rating: 5,
        userName: '期待已久',
        createTime: '2023-12-06 10:50'
      },
      {
        id: `comment_${Date.now()}_10`,
        content: '香味持久，性价比很高，会继续购买的。',
        rating: 5,
        userName: '忠实粉丝',
        createTime: '2023-12-05 14:20'
      }
    ];
    
    // 根据count参数返回指定数量的模拟数据
    return mockComments.slice(0, count);
  } ,
  // 获取分类名称
  getCategoryName(category) {
    const categoryMap = {
      'fresh': '清新',
      'floral': '花香',
      'woody': '木质',
      'fruity': '果香',
      'spicy': '辛辣',
      'citrus': '柑橘',
      'herbal': '草本'
    };
    return categoryMap[category] || '其他';
  },
  
  // 启动热度实时更新（模拟）
  startHotnessUpdate() {
    // 清除之前的定时器
    if (this.hotnessTimer) {
      clearInterval(this.hotnessTimer);
    }
    
    // 每5分钟更新一次热度值（降低更新频率）
    this.hotnessTimer = setInterval(() => {
      // 不再重新加载所有UGC数据，而是进行小幅度的热度值调整
      const updatedFragrances = this.data.fragrances.map(fragrance => {
        // 生成小幅度的随机变化（-5到+5之间）
        const change = Math.floor(Math.random() * 11) - 5;
        // 确保热度值不会低于100
        const newPopularity = Math.max(100, fragrance.popularity + change);
        
        return {
          ...fragrance,
          popularity: newPopularity
        };
      });
      
      this.setData({
        fragrances: updatedFragrances
      });
    }, 300000); // 5分钟 = 300秒 = 300000毫秒
  },

  // 切换分类
  onCategoryChange(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({
      activeCategory: category,
      isLoading: true
    });
    // 加载筛选后的数据
    this.loadFragrances();
  },

  // 切换排序方式
  onSortChange(e) {
    const sort = e.currentTarget.dataset.sort;
    this.setData({
      activeSort: sort,
      isLoading: true
    });
    // 加载排序后的数据
    this.loadFragrances();
  },

  // 打开香型详情页
  onFragranceTap(e) {
    const fragrance = e.currentTarget.dataset.fragrance;
    wx.navigateTo({
      url: `/pages/fragranceDetail/fragranceDetail?id=${fragrance.id}`
    });
  },
  
  // 新增：跳转到社区讨论页面
  onCommunityDiscussion(e) {
    const fragrance = e.currentTarget.dataset.fragrance;
    wx.navigateTo({
      url: `/pages/community/discussion?fragranceId=${fragrance.id}&fragranceName=${fragrance.name}`
    });
  },
  
  // 新增：点击话题标签
  onTopicTap(e) {
    const topic = e.currentTarget.dataset.topic;
    wx.navigateTo({
      url: `/pages/community/topic?name=${topic}`
    });
  },
  
  // 新增：更新特定香型的热度值（用于点赞、评论等操作后）
  updateSingleFragranceStats(fragranceId) {
    // 找到要更新的香型
    const fragranceIndex = this.data.fragrances.findIndex(f => f.id === fragranceId);
    if (fragranceIndex === -1) return;
    
    const fragrance = this.data.fragrances[fragranceIndex];
    
    // 加载该香型的最新UGC数据
    app.request(`/ugc/fragrance/${fragranceId}`, 'GET', { limit: 100 })
      .then(res => {
        if (res.code === 0 && res.data) {
          const ugcList = res.data;
          
          // 计算好评率
          let totalRating = 0;
          let ratingCount = 0;
          
          ugcList.forEach(ugc => {
            if (ugc.rating) {
              totalRating += ugc.rating;
              ratingCount++;
            }
          });
          
          const avgRating = ratingCount > 0 ? (totalRating / ratingCount).toFixed(1) : fragrance.rating || 4.5;
          
          // 计算热度值（基于点赞数、评论数和评分）
          let totalLikes = 0;
          let totalComments = 0;
          
          ugcList.forEach(ugc => {
            totalLikes += ugc.likeCount || 0;
            totalComments += ugc.commentCount || 0;
          });
          
          // 热度值计算公式：基础值 + (点赞数 * 0.1) + (评论数 * 0.2) + (评分 * 10)
          const popularity = Math.floor(
            100 + 
            (totalLikes * 0.1) + 
            (totalComments * 0.2) + 
            (avgRating * 10)
          );
          
          // 更新该香型的热度值和好评率
          const updatedFragrances = [...this.data.fragrances];
          updatedFragrances[fragranceIndex] = {
            ...fragrance,
            popularity: popularity,
            rating: avgRating,
            communityPosts: ugcList.length
          };
          
          this.setData({
            fragrances: updatedFragrances
          });
        }
      })
      .catch(err => {
        console.error(`加载香型 ${fragranceId} 的UGC数据失败:`, err);
      });
  },
  
  // 下拉刷新
  onPullDownRefresh() {
    // 下拉刷新时重新加载所有数据，包括UGC数据
    this.loadFragrances();
    
    setTimeout(() => {
      wx.stopPullDownRefresh();
      wx.showToast({
        title: '刷新成功',
        icon: 'success'
      });
    }, 1000); // 增加延迟时间，确保UGC数据加载完成
  }
});
