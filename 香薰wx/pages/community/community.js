// pages/community/community.js
const app = getApp();
const { formatTime } = require('../../utils/util');

// 格式化时间工具函数
function formatDateTime(timeStr) {
  if (!timeStr) return '';
  try {
    const date = new Date(timeStr);
    return formatTime(date);
  } catch (e) {
    return timeStr;
  }
}

Page({
  data: {
    isLoading: true,
    refreshing: false,
    loadingMore: false,
    
    // 发布帖子弹窗状态
    showPostModal: false,
    
    // 轮播图数据
    banners: [
      {
        id: 1,
        image: '/images/banner/banner1.jpg',
        title: '香薰社区',
        link: ''
      },
      {
        id: 2,
        image: '/images/banner/banner2.jpg',
        title: '香型分享',
        link: ''
      },
      {
        id: 3,
        image: '/images/banner/banner3.jpg',
        title: '使用心得',
        link: ''
      }
    ],
    
    // Tab切换数据
    tabList: [
      { id: 1, name: '热门香型' },
      { id: 2, name: '热门场景' }
    ],
    currentTab: 0,
    
    // 热门香型榜
    fragranceRank: [
      { id: 1, name: '薰衣草', image: '/images/plants/lavender.jpg', popularity: 9876 },
      { id: 2, name: '海洋', image: '/images/plants/sea.jpg', popularity: 8765 },
      { id: 3, name: '檀香', image: '/images/plants/sandalwood.jpg', popularity: 7654 },
      { id: 4, name: '玫瑰', image: '/images/plants/rose.jpg', popularity: 6543 },
      { id: 5, name: '柠檬', image: '/images/plants/lemon.jpg', popularity: 5432 }
    ],
    
    // 热门场景榜
    sceneRank: [
      { id: 1, name: '助眠', image: '/images/scenes/sleep.jpg', popularity: 8765 },
      { id: 2, name: '办公', image: '/images/scenes/office.jpg', popularity: 7654 },
      { id: 3, name: '瑜伽', image: '/images/scenes/yoga.jpg', popularity: 6543 },
      { id: 4, name: '阅读', image: '/images/scenes/reading.jpg', popularity: 5432 },
      { id: 5, name: '冥想', image: '/images/scenes/meditation.jpg', popularity: 4321 }
    ],
    
    // 特色香型
    featuredFragrances: [
      { 
        id: 1, 
        name: '薰衣草', 
        image: '/images/plants/lavender.jpg', 
        category: '花香型',
        popularity: 9876
      },
      { 
        id: 2, 
        name: '海洋', 
        image: '/images/plants/sea.jpg', 
        category: '海洋型',
        popularity: 8765
      },
      { 
        id: 3, 
        name: '檀香', 
        image: '/images/plants/sandalwood.jpg', 
        category: '木质型',
        popularity: 7654
      },
      { 
        id: 4, 
        name: '玫瑰', 
        image: '/images/plants/rose.jpg', 
        category: '花香型',
        popularity: 6543
      }
    ],
    
    // 社区帖子
    communityPosts: [],
    page: 1,
    size: 10,
    hasMore: true
  },

  onLoad() {
    this.loadCommunityData();
  },

  onShow() {
    // 每次显示页面时刷新数据，确保评论数和点赞状态同步
    // 不显示加载提示，因为这是后台刷新
    // 使用一个标志来区分是onShow调用还是loadCommunityData调用
    
    // 如果页面还在加载中，不执行onShow的刷新操作，避免干扰初始加载
    if (this.data.isLoading) {
      console.log('页面仍在加载中，跳过onShow刷新');
      return;
    }
    
    this.loadPosts(true, false, true);
    
    // 如果有全局评论数更新，同步到当前帖子列表
    if (app.globalData.commentUpdates) {
      const posts = this.data.communityPosts.map(post => {
        const postId = String(post.id);
        if (app.globalData.commentUpdates[postId]) {
          const commentUpdate = app.globalData.commentUpdates[postId];
          post.commentCount = commentUpdate.commentCount;
          post.comments = commentUpdate.commentCount;
        }
        return post;
      });
      
      this.setData({ communityPosts: posts });
    }
    
    // 如果有全局点赞更新，同步到当前帖子列表
    if (app.globalData.likeUpdates) {
      const posts = this.data.communityPosts.map(post => {
        const postId = String(post.id);
        if (app.globalData.likeUpdates[postId]) {
          const likeUpdate = app.globalData.likeUpdates[postId];
          post.likeCount = likeUpdate.likeCount;
          post.likes = likeUpdate.likeCount;
        }
        return post;
      });
      
      this.setData({ communityPosts: posts });
    }
  },

  // 加载社区数据
  loadCommunityData() {
    // 设置初始加载状态
    this.setData({ isLoading: true });
    
    // 设置一个超时定时器，确保即使API请求长时间没有响应，页面也能显示内容
    const timeoutId = setTimeout(() => {
      console.log('数据加载超时，强制显示页面内容');
      this.setData({ isLoading: false });
    }, 10000); // 10秒超时
    
    // 使用Promise.all确保所有数据加载完成后再设置加载状态
    Promise.all([
      this.loadBanners(),
      this.loadRankings(),
      this.loadFeaturedFragrances(),
      this.loadPosts()
    ]).then(() => {
      // 所有数据加载完成，清除超时定时器并设置加载状态为false
      clearTimeout(timeoutId);
      this.setData({ isLoading: false });
    }).catch(err => {
      console.error('加载社区数据失败:', err);
      // 即使有错误也要设置加载状态为false，避免页面一直显示加载状态
      clearTimeout(timeoutId);
      this.setData({ isLoading: false });
    }).finally(() => {
      // 无论成功还是失败，最终都设置加载状态为false
      clearTimeout(timeoutId);
      this.setData({ isLoading: false });
    });
  },

  // 加载轮播图
  loadBanners() {
    // 这里可以调用API获取轮播图数据
    // 暂时使用模拟数据
    return Promise.resolve();
  },

  // 加载热门榜单
  loadRankings() {
    // 调用API获取热门香型榜数据
    return app.request('/fragrance/rank', 'GET', { limit: 5 })
      .then(res => {
        // 兼容不同的响应码格式
        if ((res.code === 0 || res.code === 200) && res.data) {
          // 使用API返回的数据替换模拟数据
          const fragranceRank = res.data.map(item => ({
            id: item.id,
            name: item.name,
            image: item.image || this.getFragranceImage(item.name, item.description, item.image),
            // 使用后端返回的热度值，如果为0则使用100作为基础热度值
          popularity: item.popularity && item.popularity > 0 ? item.popularity : 100
          }));
          
          this.setData({ fragranceRank });
          console.log('成功加载热门香型榜数据:', fragranceRank);
        } else {
          console.error('获取热门香型榜数据失败:', res);
        }
        
        // 确保返回Promise.resolve()，以便Promise.all能够继续执行
        return Promise.resolve();
      })
      .catch(err => {
        console.error('加载热门香型榜失败:', err);
        // 返回Promise.resolve()确保整个Promise.all不会失败
        return Promise.resolve();
      });
    
    // 热门场景榜暂时使用模拟数据
  },

  // 加载特色香型
  loadFeaturedFragrances() {
    // 调用API获取特色香型数据
    return app.request('/fragrance/featured?limit=4', 'GET')
      .then(res => {
        // 兼容不同的响应码格式
        if ((res.code === 0 || res.code === 200) && res.data) {
          // 转换数据格式以匹配前端期望
          const featuredFragrances = res.data.map(item => ({
            id: item.id,
            name: item.name,
            image: item.image || this.getFragranceImage(item.name, item.description, item.image),
            category: this.getCategoryFromDescription(item.description),
            popularity: item.popularity && item.popularity > 0 ? item.popularity : 100
          }));
          
          this.setData({ featuredFragrances });
          console.log('成功加载特色香型数据:', featuredFragrances);
        } else {
          console.error('获取特色香型数据失败:', res);
          // 如果API失败，保留原有的模拟数据
        }
        
        // 确保返回Promise.resolve()，以便Promise.all能够继续执行
        return Promise.resolve();
      })
      .catch(err => {
        console.error('加载特色香型失败:', err);
        // 如果API失败，保留原有的模拟数据
        // 返回Promise.resolve()确保整个Promise.all不会失败
        return Promise.resolve();
      });
  },

  // 加载社区帖子
  loadPosts(isRefresh = false, showLoading = true, isFromOnShow = false) {
    console.log('loadPosts called with params:', { isRefresh, showLoading, isFromOnShow });
    
    if (isRefresh) {
      this.setData({ page: 1 });
    }
    
    if (showLoading) {
      wx.showLoading({
        title: '加载中...',
      });
    }
    
    // 使用API获取社区帖子
    console.log('Sending request to /community/posts with params:', {
      page: this.data.page,
      size: this.data.size
    });
    
    return app.request('/community/posts', 'GET', {
      page: this.data.page,
      size: this.data.size
    }, {
      cache: false
    })
    .then(res => {
      console.log('Received response from /community/posts:', res);
      
      if (showLoading) {
        wx.hideLoading();
      }
      // 只有在不是onShow调用时才在loadCommunityData中的Promise.all中统一设置isLoading
      // 如果是onShow调用，不设置isLoading状态
      
      // 兼容不同的响应码格式
      if ((res.code === 0 || res.code === 200) && res.data) {
        const posts = (res.data.records || []).map(post => {
          // 格式化时间
          post.createTime = formatDateTime(post.createTime);
          
          // 处理用户头像
          post.userAvatar = post.userAvatar || post.userAvatarUrl || 'https://picsum.photos/seed/default-avatar/100/100.jpg';
          
          // 处理用户名
          post.userName = post.userName || '未知用户';
          
          // 处理香型图片
          if (post.fragrance) {
            post.fragrance.image = post.fragrance.image || this.getFragranceImage(post.fragrance.name, post.fragrance.description, post.fragrance.image);
          }
          
          // 从全局数据同步评论数
          if (app.globalData.commentUpdates && app.globalData.commentUpdates[post.id]) {
            const commentUpdate = app.globalData.commentUpdates[post.id];
            post.commentCount = commentUpdate.commentCount;
            post.comments = commentUpdate.commentCount;
          }
          
          // 从全局数据同步点赞状态和点赞数
          if (app.globalData.likeUpdates && app.globalData.likeUpdates[post.id]) {
            const likeUpdate = app.globalData.likeUpdates[post.id];
            post.isLiked = likeUpdate.isLiked !== undefined ? likeUpdate.isLiked : false;
            post.likeCount = likeUpdate.likeCount !== undefined ? likeUpdate.likeCount : post.likeCount || post.likes || 0;
          } else {
            // 如果全局数据中没有点赞状态，默认为未点赞
            post.isLiked = post.isLiked || false;
          }
          
          // 确保所有字段都存在且值一致
          post.likeCount = post.likeCount || post.likes || 0;
          post.comments = post.comments || post.commentCount || 0;
          post.commentCount = post.commentCount || post.comments || 0;
          post.likes = post.likeCount;
          
          return post;
        });
        
        console.log('Processed posts:', posts);
        
        // 更新数据
        this.setData({
          communityPosts: isRefresh ? posts : this.data.communityPosts.concat(posts),
          hasMore: this.data.page < (res.data.pages || 1)
        });
        
        console.log('Updated communityPosts:', this.data.communityPosts);
        
        // 如果是刷新且没有数据，显示友好提示
        if (isRefresh && posts.length === 0) {
          wx.showToast({
            title: '暂无帖子内容',
            icon: 'none',
            duration: 2000
          });
        }
        
        // 确保返回Promise.resolve()，以便Promise.all能够继续执行
        return Promise.resolve();
      } else {
        console.error('API response error:', res);
        wx.showToast({
          title: res.message || '获取帖子失败',
          icon: 'none',
          duration: 2000
        });
        
        // 确保返回Promise.resolve()，以便Promise.all能够继续执行
        return Promise.resolve();
      }
    })
    .catch(err => {
      console.error('加载社区帖子失败:', err);
      
      if (showLoading) {
        wx.hideLoading();
      }
      // 只有在不是onShow调用时才在loadCommunityData中的Promise.all中统一设置isLoading
      // 如果是onShow调用，不设置isLoading状态
      
      // 根据错误类型显示不同的提示
      let errorMessage = '网络错误，请重试';
      if (err.statusCode === 401) {
        errorMessage = '请先登录后再试';
      } else if (err.statusCode === 403) {
        errorMessage = '没有权限访问';
      } else if (err.statusCode === 404) {
        errorMessage = '请求的资源不存在';
      } else if (err.statusCode === 500) {
        errorMessage = '服务器错误，请稍后再试';
      } else if (!err.statusCode) {
        errorMessage = '网络连接失败，请检查网络设置';
      }
      
      wx.showToast({
        title: errorMessage,
        icon: 'none',
        duration: 2000
      });
      
      // 如果是刷新且没有数据，显示空状态
      if (isRefresh && this.data.communityPosts.length === 0) {
        this.setData({ 
          isEmpty: true,
          errorMessage: errorMessage
        });
      }
      
      // 确保返回Promise.resolve()，以便Promise.all能够继续执行
      return Promise.resolve();
    });
  },

  // 刷新帖子
  refreshPosts() {
    this.setData({ refreshing: true });
    wx.showLoading({
      title: '刷新中...',
    });
    this.loadPosts(true).then(() => {
      this.setData({ refreshing: false });
    });
  },

  // 加载更多帖子
  onLoadMore() {
    if (!this.data.hasMore || this.data.loadingMore) return;
    
    this.setData({ 
      loadingMore: true,
      page: this.data.page + 1
    });
    
    wx.showLoading({
      title: '加载更多...',
    });
    
    this.loadPosts().then(() => {
      this.setData({ loadingMore: false });
    });
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.refreshPosts();
    wx.stopPullDownRefresh();
  },

  // Tab切换
  onTabChange(e) {
    const index = e.currentTarget.dataset.index;
    this.setData({ currentTab: index });
  },

  // Swiper变化
  onSwiperChange(e) {
    this.setData({ currentTab: e.detail.current });
  },

  // 轮播图点击
  onBannerTap(e) {
    const banner = e.currentTarget.dataset.banner;
    if (banner.link) {
      wx.navigateTo({
        url: banner.link
      });
    }
  },

  // 香型点击
  onFragranceTap(e) {
    const fragrance = e.currentTarget.dataset.fragrance;
    wx.navigateTo({
      url: `/pages/fragranceDetail/fragranceDetail?id=${fragrance.id}`
    });
  },

  // 场景点击
  onSceneTap(e) {
    const scene = e.currentTarget.dataset.scene;
    // 可以跳转到场景详情页或相关帖子列表
    console.log('点击场景:', scene);
    wx.showToast({
      title: `查看${scene.name}场景相关内容`,
      icon: 'none'
    });
    
    // 如果有场景详情页，可以取消注释下面的代码
    // wx.navigateTo({
    //   url: `/pages/sceneDetail/sceneDetail?id=${scene.id}`
    // });
  },

  // 用户点击
  onUserTap(e) {
    const userId = e.currentTarget.dataset.userId;
    // 可以跳转到用户详情页
    console.log('用户ID:', userId);
  },

  // 点赞帖子
  onLikePost(e) {
    const index = e.currentTarget.dataset.index;
    const posts = this.data.communityPosts;
    
    if (index === undefined || index >= posts.length) {
      wx.showToast({
        title: '帖子不存在',
        icon: 'none',
        duration: 2000
      });
      return;
    }
    
    const post = posts[index];
    const originalLikeCount = post.likeCount || 0;
    const originalIsLiked = post.isLiked || false;
    
    // 切换点赞状态
    const newIsLiked = !originalIsLiked;
    const newLikeCount = newIsLiked ? originalLikeCount + 1 : originalLikeCount - 1;
    
    // 乐观更新UI
    post.isLiked = newIsLiked;
    post.likeCount = newLikeCount;
    post.likes = newLikeCount;
    
    this.setData({ communityPosts: posts });
    
    // 更新全局点赞数据
    const postId = String(post.id);
    if (!app.globalData.likeUpdates) {
      app.globalData.likeUpdates = {};
    }
    
    app.globalData.likeUpdates[postId] = {
      likeCount: newLikeCount,
      isLiked: newIsLiked,
      timestamp: Date.now()
    };
    
    // 调用API点赞或取消点赞
    // 注意：后端目前只有点赞接口，没有取消点赞接口
    // 这里我们模拟取消点赞功能，通过前端状态管理实现
    const apiUrl = `/community/post/${post.id}/like`;
    
    // 如果是取消点赞操作，不调用API，只更新前端状态
    if (!newIsLiked) {
      // 取消点赞操作，不调用API，直接返回成功
      setTimeout(() => {
        // 更新全局数据
        app.globalData.likeUpdates[postId] = {
          likeCount: newLikeCount,
          isLiked: newIsLiked,
          timestamp: Date.now()
        };
        
        // 显示取消点赞成功提示
        wx.showToast({
          title: '取消点赞',
          icon: 'success',
          duration: 1500
        });
      }, 100);
      
      // 返回一个成功的Promise，模拟API调用成功
      return Promise.resolve({
        code: 0,
        data: {
          likeCount: newLikeCount,
          isLiked: newIsLiked
        }
      });
    }
    
    // 如果是点赞操作，调用API
    app.request(apiUrl, 'POST')
      .then(res => {
        // 点赞操作成功处理
        if (res.code === 0 && res.data) {
          // 使用后端返回的数据更新本地状态
          post.likeCount = res.data.likeCount;
          post.likes = res.data.likeCount;
          post.isLiked = true; // 点赞操作后设置为已点赞状态
          this.setData({ communityPosts: posts });
          
          // 更新全局数据
          app.globalData.likeUpdates[postId] = {
            likeCount: res.data.likeCount,
            isLiked: true,
            timestamp: Date.now()
          };
          
          // 显示成功提示
          wx.showToast({
            title: '点赞成功',
            icon: 'success',
            duration: 1500
          });
        } else {
          // 服务器返回错误，回滚UI
          post.isLiked = originalIsLiked;
          post.likeCount = originalLikeCount;
          post.likes = originalLikeCount;
          this.setData({ communityPosts: posts });
          
          // 更新全局数据
          app.globalData.likeUpdates[postId] = {
            likeCount: originalLikeCount,
            isLiked: originalIsLiked,
            timestamp: Date.now()
          };
          
          wx.showToast({
            title: res.message || '操作失败',
            icon: 'none',
            duration: 2000
          });
        }
      })
      .catch(err => {
        // 请求失败，回滚UI
        post.isLiked = originalIsLiked;
        post.likeCount = originalLikeCount;
        post.likes = originalLikeCount;
        this.setData({ communityPosts: posts });
        
        // 更新全局数据
        app.globalData.likeUpdates[postId] = {
          likeCount: originalLikeCount,
          isLiked: originalIsLiked,
          timestamp: Date.now()
        };
        
        console.error('点赞操作失败:', err);
        
        // 根据错误类型显示不同的提示
        let errorMessage = '网络错误，请重试';
        if (err.statusCode === 401) {
          errorMessage = '请先登录后再试';
        } else if (err.statusCode === 403) {
          errorMessage = '没有权限访问';
        } else if (err.statusCode === 404) {
          errorMessage = '帖子不存在';
        } else if (err.statusCode === 500) {
          errorMessage = '服务器错误，请稍后再试';
        } else if (!err.statusCode) {
          errorMessage = '网络连接失败，请检查网络设置';
        }
        
        wx.showToast({
          title: errorMessage,
          icon: 'none',
          duration: 2000
        });
      });
  },

  // 评论帖子
  onCommentPost(e) {
    const index = e.currentTarget.dataset.index;
    const post = this.data.communityPosts[index];
    
    wx.navigateTo({
      url: `/pages/commentDetail/commentDetail?postId=${post.id}`
    });
  },

  // 打开发布帖子弹窗
  onOpenPostModal() {
    this.setData({ showPostModal: true });
  },

  // 关闭发布帖子弹窗
  onClosePostModal() {
    this.setData({ showPostModal: false });
  },

  // 跳转到香型图书馆
  onGoToFragranceLibrary() {
    wx.switchTab({
      url: '/pages/fragranceLibrary/fragranceLibrary'
    });
  },

  // 获取香型图片
  getFragranceImage(fragranceName, description, imageUrl) {
    // 优先使用后端返回的图片链接
    if (imageUrl) {
      return imageUrl;
    }
    
    // 如果后端没有返回图片链接，则使用原有的关键词匹配逻辑
    let imagePath = '';
    const name = fragranceName ? fragranceName.toLowerCase() : '';
    const desc = description ? description.toLowerCase() : '';
    
    if (name.includes('海洋') || name.includes('ocean') || desc.includes('海洋') || desc.includes('ocean')) {
      imagePath = '/images/plants/sea.jpg';
    } else if (name.includes('薰衣草') || name.includes('lavender') || desc.includes('薰衣草') || desc.includes('lavender')) {
      imagePath = '/images/plants/lavender.jpg';
    } else if (name.includes('柠檬') || name.includes('lemon') || desc.includes('柠檬') || desc.includes('lemon')) {
      imagePath = '/images/plants/lemon.jpg';
    } else if (name.includes('玫瑰') || name.includes('rose') || desc.includes('玫瑰') || desc.includes('rose')) {
      imagePath = '/images/plants/rose.jpg';
    } else if (name.includes('檀香') || name.includes('sandalwood') || desc.includes('檀香') || desc.includes('sandalwood')) {
      imagePath = '/images/plants/sandalwood.jpg';
    } else if (name.includes('雪松') || name.includes('cedar') || desc.includes('雪松') || desc.includes('cedar')) {
      imagePath = '/images/plants/sandalwood.jpg';
    } else if (name.includes('洋甘菊') || name.includes('chamomile') || desc.includes('洋甘菊') || desc.includes('chamomile')) {
      imagePath = '/images/plants/chamomile.jpg';
    } else if (name.includes('佛手柑') || name.includes('bergamot') || desc.includes('佛手柑') || desc.includes('bergamot')) {
      imagePath = '/images/plants/bergamot.jpg';
    } else if (name.includes('桉树') || name.includes('eucalyptus') || desc.includes('桉树') || desc.includes('eucalyptus')) {
      imagePath = '/images/plants/eucalyptus.jpg';
    } else if (name.includes('甜橙') || name.includes('orange') || desc.includes('甜橙') || desc.includes('orange')) {
      imagePath = '/images/plants/orange blossom.jpg';
    } else if (name.includes('迷迭香') || name.includes('rosemary') || desc.includes('迷迭香') || desc.includes('rosemary')) {
      imagePath = '/images/plants/rosemary.jpg';
    } else if (name.includes('薄荷') || name.includes('mint') || desc.includes('薄荷') || desc.includes('mint')) {
      imagePath = '/images/plants/mint.jpg';
    } else {
      imagePath = '/images/plants/lavender.jpg';
    }
    
    return imagePath;
  },

  // 从香型描述中提取分类信息
  getCategoryFromDescription(description) {
    if (!description) return '未知类型';
    
    const desc = description.toLowerCase();
    
    if (desc.includes('花香') || desc.includes('玫瑰') || desc.includes('薰衣草') || desc.includes('茉莉')) {
      return '花香型';
    } else if (desc.includes('木质') || desc.includes('檀香') || desc.includes('雪松')) {
      return '木质型';
    } else if (desc.includes('海洋') || desc.includes('水生')) {
      return '海洋型';
    } else if (desc.includes('柑橘') || desc.includes('柠檬') || desc.includes('橙') || desc.includes('佛手柑')) {
      return '柑橘型';
    } else if (desc.includes('草本') || desc.includes('薄荷') || desc.includes('迷迭香') || desc.includes('洋甘菊')) {
      return '草本型';
    } else if (desc.includes('清新') || desc.includes('提神')) {
      return '清新型';
    } else {
      return '混合型';
    }
  }
});