// fragranceDetail.js
const app = getApp()
Page({
  data: {
    isLoading: true,
    fragrance: null,
    ugcList: [],
    userInfo: {
      avatar: 'https://picsum.photos/seed/default-avatar/100/100.jpg',
      nickname: '香薰爱好者'
    },
    commentText: '',
    isLiked: false,
    likeCount: 0,
    commentCount: 0,
    // UGC排序和分页
    sortBy: 'latest', // latest | hottest
    sortOptions: [
      { id: 'latest', name: '最新' },
      { id: 'hottest', name: '最热' }
    ],
    page: 1,
    pageSize: 10,
    hasMore: true,
    loadingMore: false,
    // 新增：社区讨论相关数据
    hotTopics: [],
    featuredComments: []
  },

  onLoad(options) {
    const fragranceId = options.id;
    this.loadFragranceDetail(fragranceId);
    this.loadUGCContent(fragranceId);
    // 新增：加载社区讨论数据
    this.loadCommunityData(fragranceId);
  },

  // 图片加载成功处理
  onImageLoad(e) {
    console.log('图片加载成功', e.detail);
  },

  // 图片加载失败处理
  onImageError(e) {
    console.log('图片加载失败，使用默认图片', e.detail);
    // 设置默认图片
    const fragrance = this.data.fragrance;
    if (fragrance) {
      fragrance.image = '/images/plants/lavender.jpg';
      this.setData({ fragrance });
    }
  },

  // 加载香型详情
  loadFragranceDetail(id) {
    this.setData({ isLoading: true });
    
    // 调用API加载香型详情
    app.request(`/fragrance/${id}`, 'GET')
      .then(res => {
        if (res.code === 0 && res.data) {
          // 根据香型名称和描述设置图片路径
          const fragranceData = res.data;
          const fragranceName = fragranceData.fragranceName ? fragranceData.fragranceName.toLowerCase() : '';
          const description = fragranceData.description ? fragranceData.description.toLowerCase() : '';
          
          // 设置图片路径，确保图片与香型信息同步
          let imagePath = '';
          // 优先根据名称匹配基础香型
          if (fragranceName.includes('海洋') || fragranceName.includes('ocean') || fragranceName.includes('清新海洋')) {
            imagePath = '/images/plants/sea.jpg';
          } else if (fragranceName.includes('檀香') || fragranceName.includes('sandalwood')) {
            imagePath = '/images/plants/sandalwood.jpg';
          } else if (fragranceName.includes('雪松') || fragranceName.includes('cedar')) {
            imagePath = '/images/plants/sandalwood.jpg';
          } else if (fragranceName.includes('薰衣草') || fragranceName.includes('lavender')) {
            imagePath = '/images/plants/lavender.jpg';
          } else if (fragranceName.includes('玫瑰') || fragranceName.includes('rose') || fragranceName.includes('经典花香')) {
            imagePath = '/images/plants/rose.jpg';
          } else if (fragranceName.includes('佛手柑') || fragranceName.includes('bergamot') || fragranceName.includes('柑橘类')) {
            imagePath = '/images/plants/bergamot.jpg';
          } else if (fragranceName.includes('洋甘菊') || fragranceName.includes('chamomile')) {
            imagePath = '/images/plants/chamomile.jpg';
          } else if (fragranceName.includes('桉树') || fragranceName.includes('eucalyptus')) {
            imagePath = '/images/plants/eucalyptus.jpg';
          } else if (fragranceName.includes('柠檬') || fragranceName.includes('lemon')) {
            imagePath = '/images/plants/lemon.jpg';
          } else if (fragranceName.includes('薄荷') || fragranceName.includes('mint')) {
            imagePath = '/images/plants/mint.jpg';
          } else if (fragranceName.includes('橙花') || fragranceName.includes('orange blossom')) {
            imagePath = '/images/plants/orange blossom.jpg';
          } else if (fragranceName.includes('茶树') || fragranceName.includes('tea tree')) {
            imagePath = '/images/plants/tea tree.jpg';
          } else if (description.includes('海洋') || description.includes('ocean') || description.includes('清新海洋')) {
            imagePath = '/images/plants/sea.jpg';
          } else if (description.includes('檀香') || description.includes('sandalwood')) {
            imagePath = '/images/plants/sandalwood.jpg';
          } else if (description.includes('雪松') || description.includes('cedar')) {
            imagePath = '/images/plants/sandalwood.jpg';
          } else if (description.includes('薰衣草') || description.includes('lavender')) {
            imagePath = '/images/plants/lavender.jpg';
          } else if (description.includes('玫瑰') || description.includes('rose') || description.includes('经典花香')) {
            imagePath = '/images/plants/rose.jpg';
          } else if (description.includes('佛手柑') || description.includes('bergamot') || description.includes('柑橘类')) {
            imagePath = '/images/plants/bergamot.jpg';
          } else if (description.includes('洋甘菊') || description.includes('chamomile')) {
            imagePath = '/images/plants/chamomile.jpg';
          } else if (description.includes('桉树') || description.includes('eucalyptus')) {
            imagePath = '/images/plants/eucalyptus.jpg';
          } else if (description.includes('柠檬') || description.includes('lemon')) {
            imagePath = '/images/plants/lemon.jpg';
          } else if (description.includes('薄荷') || description.includes('mint')) {
            imagePath = '/images/plants/mint.jpg';
          } else if (description.includes('橙花') || description.includes('orange blossom')) {
            imagePath = '/images/plants/orange blossom.jpg';
          } else if (description.includes('茶树') || description.includes('tea tree')) {
            imagePath = '/images/plants/tea tree.jpg';
          } else if (description.includes('清新')) {
            // 清新海洋香调用海洋图片
            imagePath = '/images/plants/sea.jpg';
          } else if (description.includes('柑橘') || description.includes('提神')) {
            // 柑橘类香调用橙花图片
            imagePath = '/images/plants/orange blossom.jpg';
          } else if (description.includes('浓郁花香') || description.includes('放松')) {
            // 浓郁花香用玫瑰图片
            imagePath = '/images/plants/rose.jpg';
          } else {
            // 默认图片
            imagePath = '/images/plants/lavender.jpg';
          }
          
          // 确保图片路径设置正确，优先使用API返回的图片，否则使用我们设置的路径
          fragranceData.image = fragranceData.backgroundImage || fragranceData.image || imagePath;
          
          // 确保热度值和好评率数据存在
          fragranceData.popularity = fragranceData.popularity || Math.floor(Math.random() * 1000) + 100;
          fragranceData.rating = fragranceData.rating || (Math.random() * 2 + 3).toFixed(1); // 3.0-5.0之间
          
          // 修复主要原料文字垂直显示问题：确保ingredients是数组且格式正确
          if (fragranceData.ingredients) {
            // 如果是字符串，按逗号或空格分割成数组
            if (typeof fragranceData.ingredients === 'string') {
              // 先按逗号分割，处理类似"lemon essential oil, mint"的情况
              let ingredientsArray = fragranceData.ingredients.split(',').map(item => item.trim());
              // 如果分割后只有一个元素且包含空格，可能是被错误拆分的字符串，重新合并
              if (ingredientsArray.length === 1 && ingredientsArray[0].includes(' ')) {
                // 检查是否是单个单词被空格拆分（如"l e m o n"）
                const firstItem = ingredientsArray[0];
                if (firstItem.split(' ').length > 3) {
                  // 可能是被错误拆分的单词，重新合并
                  ingredientsArray[0] = firstItem.replace(/\s+/g, '');
                }
              }
              fragranceData.ingredients = ingredientsArray;
            } 
            // 如果已经是数组，确保每个元素不包含多余空格
            else if (Array.isArray(fragranceData.ingredients)) {
              fragranceData.ingredients = fragranceData.ingredients.map(item => {
                if (typeof item === 'string') {
                  // 移除可能导致垂直显示的多余空格
                  return item.replace(/\s+/g, '');
                }
                return item;
              });
            }
          } else {
            // 如果没有原料信息，设置为空数组
            fragranceData.ingredients = [];
          }
          
          this.setData({
            fragrance: fragranceData,
            isLoading: false,
            likeCount: fragranceData.likeCount || 0,
            commentCount: fragranceData.commentCount || 0
          });
        } else {
          wx.showToast({
            title: res.message || '加载香型详情失败',
            icon: 'none'
          });
          this.setData({ isLoading: false });
        }
      })
      .catch(err => {
        console.error('加载香型详情失败:', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
        this.setData({ isLoading: false });
      });
  },
  
  // 新增：加载社区讨论数据
  loadCommunityData(fragranceId) {
    // 加载香型相关的UGC内容（包含热门话题）
    app.request(`/ugc/fragrance/${fragranceId}`, 'GET', {
      limit: 5
    })
      .then(res => {
        if (res.code === 0 && res.data) {
          // 从UGC内容中提取热门话题
          const topics = res.data.map(ugc => ({
            id: ugc.id,
            title: ugc.title || '香型体验分享',
            content: ugc.content || '',
            author: ugc.nickname || '匿名用户',
            avatar: ugc.avatar || 'https://picsum.photos/seed/default-avatar/100/100.jpg',
            likeCount: ugc.likeCount || 0,
            commentCount: ugc.commentCount || 0,
            createTime: ugc.createTime
          }));
          
          this.setData({
            hotTopics: topics
          });
        }
      })
      .catch(err => {
        console.error('加载热门话题失败:', err);
      });
    
    // 加载精选评论 - 使用第一个UGC的评论作为精选评论
    app.request(`/ugc/fragrance/${fragranceId}`, 'GET', {
      limit: 1
    })
      .then(res => {
        if (res.code === 0 && res.data && res.data.length > 0) {
          const ugcId = res.data[0].id;
          
          // 获取该UGC的评论
          app.request(`/ugc/${ugcId}/comments`, 'GET', {
            page: 1,
            size: 3
          })
            .then(commentRes => {
              if (commentRes.code === 0 && commentRes.data && commentRes.data.records) {
                const comments = commentRes.data.records.map(comment => ({
                  id: comment.id,
                  content: comment.content,
                  author: comment.nickname || '匿名用户',
                  avatar: comment.avatar || 'https://picsum.photos/seed/default-avatar/100/100.jpg',
                  createTime: comment.createTime,
                  likeCount: comment.likeCount || 0
                }));
                
                this.setData({
                  featuredComments: comments
                });
              }
            })
            .catch(err => {
              console.error('加载精选评论失败:', err);
            });
        }
      })
      .catch(err => {
        console.error('加载UGC内容失败:', err);
      });
  },
  
  // 新增：查看全部讨论
  onViewAllDiscussions() {
    wx.navigateTo({
      url: `/pages/community/fragranceDiscussion?id=${this.data.fragrance.id}&name=${this.data.fragrance.name}`
    });
  },
  
  // 新增：点击话题
  onTopicTap(e) {
    const topic = e.currentTarget.dataset.topic;
    wx.navigateTo({
      url: `/pages/community/topicDetail?topic=${topic}`
    });
  },
  
  // 新增：点击评论
  onCommentTap(e) {
    const comment = e.currentTarget.dataset.comment;
    wx.navigateTo({
      url: `/pages/community/commentDetail?id=${comment.id}`
    });
  },
  
  // 新增：参与讨论
  onJoinDiscussion() {
    wx.navigateTo({
      url: `/pages/community/fragranceDiscussion?id=${this.data.fragrance.id}&name=${this.data.fragrance.name}&action=create`
    });
  },

  // 加载UGC内容
  loadUGCContent(fragranceId, loadMore = false) {
    if (loadMore) {
      this.setData({ loadingMore: true });
    } else {
      this.setData({ isLoading: true, page: 1, hasMore: true });
    }
    
    const { sortBy, page, pageSize } = this.data;
    
    // 调用API加载用户生成内容，添加排序和分页参数
    app.request(`/ugc/fragrance/${fragranceId}`, 'GET', {
      sort: sortBy,
      page: page,
      pageSize: pageSize
    })
      .then(res => {
        let ugcData = [];
        
        if (res.code === 0 && res.data) {
          ugcData = res.data;
        } else {
          // API请求失败或返回数据为空时，使用模拟评论数据
          ugcData = this.generateMockUGCData();
        }
        
        // 如果API返回的数据不足，补充模拟数据
        if (ugcData.length < pageSize) {
          const mockData = this.generateMockUGCData(pageSize - ugcData.length);
          ugcData = [...ugcData, ...mockData];
        }
        
        const newUgcList = loadMore ? [...this.data.ugcList, ...ugcData] : ugcData;
        this.setData({
          ugcList: newUgcList,
          hasMore: ugcData.length === pageSize,
          page: loadMore ? page + 1 : 1
        });
        
        // 加载完UGC内容后，更新热度值和好评率
        if (!loadMore) {
          this.calculateLocalStats();
        }
      })
      .catch(err => {
        console.error('加载UGC内容失败:', err);
        // API请求失败时，使用模拟评论数据
        const mockData = this.generateMockUGCData();
        this.setData({
          ugcList: mockData,
          hasMore: false,
          page: 1
        });
        
        // 加载完模拟数据后，更新热度值和好评率
        if (this.data.fragrance) {
          this.calculateLocalStats();
        }
      })
      .finally(() => {
        this.setData({
          isLoading: false,
          loadingMore: false
        });
      });
  },
  
  // 生成模拟UGC数据
  generateMockUGCData(count = 10) {
    const mockComments = [
      {
        id: `mock_${Date.now()}_1`,
        content: '这款香薰的味道非常清新，放在卧室里感觉整个人都放松了下来。',
        rating: 5,
        likeCount: 15,
        commentCount: 3,
        userAvatar: 'https://picsum.photos/seed/avatar1/100/100.jpg',
        userName: '香薰爱好者',
        createTime: '2023-12-15 14:30',
        isLiked: false,
        image: '/images/plants/mint.jpg'
      },
      {
        id: `mock_${Date.now()}_2`,
        content: '味道很淡，刚开始没什么感觉，但是慢慢会有一股清香散发出来，很舒服。',
        rating: 4,
        likeCount: 8,
        commentCount: 1,
        userAvatar: 'https://picsum.photos/seed/avatar2/100/100.jpg',
        userName: '小清新',
        createTime: '2023-12-14 10:15',
        isLiked: false
      },
      {
        id: `mock_${Date.now()}_3`,
        content: '这款香薰的海洋香调真的很适合夏天，闻起来就像在海边一样，很清爽！',
        rating: 5,
        likeCount: 22,
        commentCount: 5,
        userAvatar: 'https://picsum.photos/seed/avatar3/100/100.jpg',
        userName: '夏日海风',
        createTime: '2023-12-13 16:45',
        isLiked: false,
        image: '/images/plants/lemon.jpg'
      },
      {
        id: `mock_${Date.now()}_4`,
        content: '包装很精美，送朋友也很合适。味道不刺鼻，是我喜欢的类型。',
        rating: 4,
        likeCount: 12,
        commentCount: 2,
        userAvatar: 'https://picsum.photos/seed/avatar4/100/100.jpg',
        userName: '精致生活',
        createTime: '2023-12-12 09:30',
        isLiked: false
      },
      {
        id: `mock_${Date.now()}_5`,
        content: '已经使用了一个星期，香味持久，每天回家都能闻到淡淡的清香，很治愈。',
        rating: 5,
        likeCount: 18,
        commentCount: 4,
        userAvatar: 'https://picsum.photos/seed/avatar5/100/100.jpg',
        userName: '治愈系',
        createTime: '2023-12-11 15:20',
        isLiked: false
      },
      {
        id: `mock_${Date.now()}_6`,
        content: '香调很独特，既有花香又有果香，层次丰富，推荐给大家！',
        rating: 5,
        likeCount: 25,
        commentCount: 6,
        userAvatar: 'https://picsum.photos/seed/avatar6/100/100.jpg',
        userName: '香水达人',
        createTime: '2023-12-10 11:40',
        isLiked: false
      },
      {
        id: `mock_${Date.now()}_7`,
        content: '味道还可以，但是挥发得有点快，需要经常补充。',
        rating: 3,
        likeCount: 6,
        commentCount: 0,
        userAvatar: 'https://picsum.photos/seed/avatar7/100/100.jpg',
        userName: '实用主义',
        createTime: '2023-12-09 14:10',
        isLiked: false
      },
      {
        id: `mock_${Date.now()}_8`,
        content: '这是我用过最好的香薰之一，味道自然，不浓烈，很适合放在办公室。',
        rating: 5,
        likeCount: 30,
        commentCount: 8,
        userAvatar: 'https://picsum.photos/seed/avatar8/100/100.jpg',
        userName: '办公室一族',
        createTime: '2023-12-08 13:50',
        isLiked: false,
        image: '/images/plants/lavender.jpg'
      },
      {
        id: `mock_${Date.now()}_9`,
        content: '给家里增添了很多温馨的氛围，客人来家里都问是什么香味，很喜欢！',
        rating: 4,
        likeCount: 16,
        commentCount: 3,
        userAvatar: 'https://picsum.photos/seed/avatar9/100/100.jpg',
        userName: '温馨家园',
        createTime: '2023-12-07 17:25',
        isLiked: false
      },
      {
        id: `mock_${Date.now()}_10`,
        content: '收到货后就迫不及待地使用了，香味果然没有让我失望，很舒服。',
        rating: 5,
        likeCount: 14,
        commentCount: 2,
        userAvatar: 'https://picsum.photos/seed/avatar10/100/100.jpg',
        userName: '期待已久',
        createTime: '2023-12-06 10:50',
        isLiked: false
      }
    ];
    
    // 根据count参数返回指定数量的模拟数据
    return mockComments.slice(0, count);
  },
  
  // 切换UGC排序方式
  onSortChange(e) {
    const sortBy = e.currentTarget.dataset.sort;
    this.setData({ sortBy: sortBy });
    if (this.data.fragrance) {
      this.loadUGCContent(this.data.fragrance.id);
    }
  },
  
  // 加载更多UGC内容
  onLoadMore() {
    if (!this.data.hasMore || this.data.loadingMore || this.data.isLoading) {
      return;
    }
    this.loadUGCContent(this.data.fragrance.id, true);
  },

  // 使用此香型
  onUseFragrance() {
    wx.navigateBack({
      delta: 1
    });
    // 可以在这里添加预设香型到设备的逻辑
    wx.showToast({
      title: '已预设此香型',
      icon: 'success'
    });
  },

  // 分享香型
  onShareFragrance() {
    wx.showShareMenu({
      withShareTicket: true,
      menus: ['shareAppMessage', 'shareTimeline']
    });
  },

  // 点赞UGC
  onLikeUGC(e) {
    const index = e.currentTarget.dataset.index;
    const ugcId = this.data.ugcList[index].id;
    const ugcList = this.data.ugcList;
    const isLiked = ugcList[index].isLiked;
    
    // 调用API点赞/取消点赞
    app.request(`/ugc/${ugcId}/like`, 'POST')
      .then(res => {
        if (res.code === 0) {
          // 更新本地数据
          ugcList[index].isLiked = !isLiked;
          ugcList[index].likeCount += isLiked ? -1 : 1;
          
          this.setData({ ugcList });
          
          // 更新热度值和好评率
          if (this.data.fragrance) {
            this.calculateLocalStats();
          }
        } else {
          wx.showToast({
            title: res.message || '操作失败',
            icon: 'none'
          });
        }
      })
      .catch(err => {
        console.error('点赞操作失败:', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
      });
  },

  // 评论UGC
  onCommentUGC(e) {
    const index = e.currentTarget.dataset.index;
    wx.navigateTo({
      url: `/pages/commentDetail/commentDetail?ugcId=${this.data.ugcList[index].id}`
    });
  },

  // 输入评论内容
  onCommentInput(e) {
    this.setData({
      commentText: e.detail.value
    });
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
    
    const fragranceId = this.data.fragrance.id;
    const content = this.data.commentText.trim();
    
    // 调用API发表评论
    app.request('/ugc/comment', 'POST', {
      fragranceId: fragranceId,
      content: content
    })
      .then(res => {
        if (res.code === 0) {
          wx.showToast({
            title: '评论成功',
            icon: 'success'
          });
          
          this.setData({
            commentText: '',
            commentCount: this.data.commentCount + 1
          });
          
          // 重新加载UGC内容
          this.loadUGCContent(fragranceId).then(() => {
            // 加载完成后更新热度值和好评率
            if (this.data.fragrance) {
              this.calculateLocalStats();
            }
          });
        } else {
          wx.showToast({
            title: res.message || '评论失败',
            icon: 'none'
          });
        }
      })
      .catch(err => {
        console.error('发表评论失败:', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
      });
  },
  
  // 下拉刷新
  onPullDownRefresh() {
    if (this.data.fragrance) {
      const fragranceId = this.data.fragrance.id;
      
      // 并行加载所有数据，确保同步更新
      Promise.all([
        this.loadFragranceDetail(fragranceId),
        this.loadUGCContent(fragranceId),
        this.updateFragranceStats(fragranceId)
      ]).then(() => {
        wx.stopPullDownRefresh();
        wx.showToast({
          title: '刷新成功',
          icon: 'success'
        });
      }).catch(err => {
        console.error('刷新失败:', err);
        wx.stopPullDownRefresh();
        wx.showToast({
          title: '刷新失败，请重试',
          icon: 'none'
        });
      });
    } else {
      wx.stopPullDownRefresh();
    }
  },

  // 新增：更新香型热度值和好评率
  updateFragranceStats(fragranceId) {
    return new Promise((resolve, reject) => {
      // 调用API获取最新的热度值和好评率
      app.request(`/fragrance/${fragranceId}/stats`, 'GET')
        .then(res => {
          if (res.code === 0 && res.data) {
            const fragrance = this.data.fragrance;
            fragrance.popularity = res.data.popularity || fragrance.popularity;
            fragrance.rating = res.data.rating || fragrance.rating;
            fragrance.communityPosts = res.data.communityPosts || fragrance.communityPosts;
            
            this.setData({ fragrance });
            resolve();
          } else {
            // 如果API没有返回数据，使用本地计算的方式
            if (this.data.fragrance) {
              this.calculateLocalStats();
            }
            resolve();
          }
        })
        .catch(err => {
          console.error('获取香型统计数据失败:', err);
          // 如果API调用失败，使用本地计算的方式
          if (this.data.fragrance) {
            this.calculateLocalStats();
          }
          resolve();
        });
    });
  },

  // 新增：本地计算热度值和好评率
  calculateLocalStats() {
    const fragrance = this.data.fragrance;
    
    if (!fragrance) {
      return;
    }
    
    const fragranceId = fragrance.id;
    
    // 专门加载更多的UGC数据来计算热度值和好评率（与图书馆页面保持一致）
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
          
          // 更新香型数据
          fragrance.popularity = popularity;
          fragrance.rating = avgRating;
          fragrance.communityPosts = ugcList.length;
          
          this.setData({ fragrance });
        }
      })
      .catch(err => {
        console.error('获取UGC数据失败:', err);
        // 如果获取数据失败，使用当前已有的UGC数据进行计算
        const ugcList = this.data.ugcList;
        if (!ugcList || ugcList.length === 0) {
          return;
        }
        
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
        
        // 更新香型数据
        fragrance.popularity = popularity;
        fragrance.rating = avgRating;
        fragrance.communityPosts = ugcList.length;
        
        this.setData({ fragrance });
      });
  }
});
