// pages/commentDetail/commentDetail.js
const app = getApp();
const { formatTime } = require('../../utils/util');

// 格式化时间工具函数，处理null和ISO字符串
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
    postId: null,
    post: null,
    comments: [],
    commentText: '',
    page: 1,
    size: 20,
    hasMore: true,
    // 新增：记录真实的评论总数
    totalComments: 0
  },

  onLoad(options) {
    if (options.postId) {
      this.setData({ postId: options.postId });
      this.loadPostDetail();
      this.loadComments();
    }
  },

  // 加载帖子详情
  loadPostDetail() {
    wx.showLoading({
      title: '加载中...',
    });
    
    console.log('Loading post detail for postId:', this.data.postId);
    
    // 使用API获取帖子详情
    app.request(`/community/posts/${this.data.postId}`, 'GET', {}, {
      cache: false
    })
    .then(res => {
      wx.hideLoading();
      console.log('Post detail response:', res);
      
      if (res.code === 0 && res.data) {
        let post = res.data;
        
        // 从全局数据同步点赞状态和评论数
        if (app.globalData.likeUpdates && app.globalData.likeUpdates[this.data.postId]) {
          const likeUpdate = app.globalData.likeUpdates[this.data.postId];
          post.likeCount = likeUpdate.likeCount;
          post.isLiked = likeUpdate.isLiked;
          post.likes = likeUpdate.likeCount;
        }
        
        if (app.globalData.commentUpdates && app.globalData.commentUpdates[this.data.postId]) {
          const commentUpdate = app.globalData.commentUpdates[this.data.postId];
          post.commentCount = commentUpdate.commentCount;
          post.comments = commentUpdate.commentCount;
        }
        
        // 确保所有字段都存在且值一致
        post.likeCount = post.likeCount || post.likes || 0;
        post.comments = post.comments || post.commentCount || 0;
        post.commentCount = post.commentCount || post.comments || 0;
        post.likes = post.likeCount;
        post.isLiked = post.isLiked || false;
        post.userAvatar = post.userAvatar || post.userAvatarUrl || 'https://picsum.photos/seed/default-avatar/100/100.jpg';
        post.userName = post.userName || '未知用户';
        
        // 格式化时间
        if (!this.data.post) {
          post.createTime = formatDateTime(post.createTime);
        }
        
        // 处理香型图片路径
        if (post.fragrance && post.fragrance.name) {
          const fragranceName = post.fragrance.name;
          let imagePath = '';
          
          // 根据香型名称设置对应的图片路径
          switch(fragranceName) {
            case '海洋':
              imagePath = '/images/plants/sea.jpg';
              break;
            case '檀香':
              imagePath = '/images/plants/sandalwood.jpg';
              break;
            case '薰衣草':
              imagePath = '/images/plants/lavender.jpg';
              break;
            case '茉莉':
              imagePath = '/images/plants/jasmine.jpg';
              break;
            case '玫瑰':
              imagePath = '/images/plants/rose.jpg';
              break;
            case '柠檬':
              imagePath = '/images/plants/lemon.jpg';
              break;
            case '松木':
              imagePath = '/images/plants/pine.jpg';
              break;
            case '茶树':
              imagePath = '/images/plants/tea.jpg';
              break;
            case '薄荷':
              imagePath = '/images/plants/mint.jpg';
              break;
            default:
              imagePath = '/images/plants/default.jpg';
          }
          
          post.fragrance.image = imagePath;
        }
        
        this.setData({ post });
        console.log('Post detail loaded successfully:', post);
      } else {
        console.error('Failed to load post detail, response:', res);
        wx.showToast({
          title: res.message || '加载帖子详情失败',
          icon: 'none',
          duration: 2000
        });
        
        // 不自动返回，让用户决定是否返回
        // wx.navigateBack();
      }
    })
    .catch(err => {
      wx.hideLoading();
      console.error('加载帖子详情失败:', err);
      
      // 显示详细的错误信息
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
      
      // 不自动返回，让用户决定是否返回
      // wx.navigateBack();
    });
  },

  // 加载评论列表
  loadComments() {
    wx.showLoading({
      title: '加载中...',
    });
    
    console.log('Loading comments for postId:', this.data.postId);
    
    // 使用统一的API端点获取评论
    app.request(`/community/posts/${this.data.postId}/comments`, 'GET', {
      page: this.data.page,
      size: this.data.size
    }, {
      cache: false
    })
    .then(res => {
      wx.hideLoading();
      console.log('Comments response:', res);
      
      if (res.code === 0 && res.data) {
        const comments = (res.data.records || []).map(comment => ({
          ...comment,
          createTime: formatDateTime(comment.createTime)
        }));
        
        // 获取总评论数
        const totalComments = res.data.total || comments.length;
        
        console.log('Processed comments:', comments);
        console.log('Total comments count:', totalComments);
        
        // 更新数据
        this.setData({
          comments: this.data.page === 1 ? comments : this.data.comments.concat(comments),
          hasMore: this.data.page < (res.data.pages || 1),
          totalComments: totalComments
        });
        
        // 更新帖子的评论数
        this.updatePostCommentCount(totalComments);
        
      } else {
        console.error('Failed to load comments, response:', res);
        wx.showToast({
          title: res.message || '加载评论失败',
          icon: 'none',
          duration: 2000
        });
      }
    })
    .catch(err => {
      wx.hideLoading();
      console.error('加载评论列表失败:', err);
      
      // 显示详细的错误信息
      let errorMessage = '网络错误，请重试';
      if (err.statusCode === 401) {
        errorMessage = '请先登录后再试';
      } else if (err.statusCode === 403) {
        errorMessage = '没有权限访问';
      } else if (err.statusCode === 404) {
        errorMessage = '评论不存在';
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

  // 更新帖子的评论数到全局数据
  updatePostCommentCount(totalComments) {
    if (!this.data.postId) return;
    
    const postId = parseInt(this.data.postId);
    
    // 更新当前页面的帖子数据
    if (this.data.post) {
      const post = this.data.post;
      post.commentCount = totalComments;
      post.comments = totalComments;
      this.setData({ post });
    }
    
    // 更新全局数据，确保社区页面同步
    if (!app.globalData.commentUpdates) {
      app.globalData.commentUpdates = {};
    }
    
    app.globalData.commentUpdates[postId] = {
      commentCount: totalComments,
      timestamp: Date.now()
    };
    
    console.log('更新全局评论数:', postId, totalComments);
  },

  // 输入评论
  onCommentInput(e) {
    this.setData({ commentText: e.detail.value });
  },

  // 发表评论
  onSubmitComment() {
    if (!this.data.commentText.trim()) {
      wx.showToast({
        title: '评论内容不能为空',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '发表中...',
    });

    // 调用API发表评论
    app.request(`/community/posts/${this.data.postId}/comments`, 'POST', {
      content: this.data.commentText.trim()
    }, {
      cache: false
    })
    .then(res => {
      wx.hideLoading();
      
      if (res.code === 0) {
        // 评论发表成功，清空输入框
        this.setData({
          commentText: ''
        });
        
        // 重新加载评论列表
        this.setData({
          page: 1
        });
        
        this.loadComments();
        
        wx.showToast({
          title: '评论成功',
          icon: 'success'
        });
      } else {
        wx.showToast({
          title: res.message || '评论失败',
          icon: 'none'
        });
      }
    })
    .catch(err => {
      wx.hideLoading();
      console.error('发表评论失败:', err);
      wx.showToast({
        title: '网络错误，请重试',
        icon: 'none'
      });
    });
  },

  // 点赞评论
  onLikeComment(e) {
    const index = e.currentTarget.dataset.index;
    const comments = this.data.comments;
    const isLiked = comments[index].isLiked;

    // 更新评论点赞状态
    comments[index].isLiked = !isLiked;
    comments[index].likeCount += isLiked ? -1 : 1;
    
    this.setData({ comments });
    
    wx.showToast({
      title: isLiked ? '取消点赞' : '点赞成功',
      icon: 'success',
      duration: 1000
    });
  },

  // 加载更多评论
  onLoadMore() {
    if (!this.data.hasMore) return;
    
    this.setData({
      page: this.data.page + 1
    });
    
    this.loadComments();
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.setData({
      page: 1
    });
    
    this.loadComments();
    wx.stopPullDownRefresh();
  },
  
  // 点赞帖子
  onLikePost() {
    if (!this.data.post) return;
    
    const post = this.data.post;
    const originalLikeCount = post.likeCount || 0;
    const originalIsLiked = post.isLiked || false;
    
    // 切换点赞状态
    const newIsLiked = !originalIsLiked;
    const newLikeCount = newIsLiked ? originalLikeCount + 1 : originalLikeCount - 1;
    
    // 乐观更新UI
    post.isLiked = newIsLiked;
    post.likeCount = newLikeCount;
    post.likes = newLikeCount;
    
    this.setData({ post });
    
    // 更新全局点赞数据
    const postId = parseInt(this.data.postId);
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
    const apiUrl = `/community/post/${postId}/like`;
    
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
          this.setData({ post });
          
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
          this.setData({ post });
          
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
        this.setData({ post });
        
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
  }
});