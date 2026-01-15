const app = getApp();
const { formatTime } = require('../../utils/util');

Page({
  data: {
    content: '',
    selectedFragrance: null,
    fragranceList: [],
    showFragranceSelector: false,
    images: [],
    maxImages: 9,
    submitting: false
  },

  onLoad() {
    // 加载香型列表
    this.loadFragranceList();
  },

  // 加载香型列表
  loadFragranceList() {
    // 使用模拟数据，实际项目中应该从API获取
    const fragranceList = [
      { id: 1, name: '薰衣草', category: '花香型', image: '/images/plants/lavender.jpg' },
      { id: 2, name: '海洋', category: '海洋型', image: '/images/plants/sea.jpg' },
      { id: 3, name: '檀香', category: '木质型', image: '/images/plants/sandalwood.jpg' },
      { id: 4, name: '玫瑰', category: '花香型', image: '/images/plants/rose.jpg' },
      { id: 5, name: '柠檬', category: '果香型', image: '/images/plants/lemon.jpg' },
      { id: 6, name: '薄荷', category: '草本型', image: '/images/plants/mint.jpg' }
    ];
    
    this.setData({ fragranceList });
  },

  // 输入内容
  onContentInput(e) {
    this.setData({ content: e.detail.value });
  },

  // 显示香型选择器
  showFragranceSelector() {
    this.setData({ showFragranceSelector: true });
  },

  // 隐藏香型选择器
  hideFragranceSelector() {
    this.setData({ showFragranceSelector: false });
  },

  // 选择香型
  selectFragrance(e) {
    const fragrance = e.currentTarget.dataset.fragrance;
    this.setData({ 
      selectedFragrance: fragrance,
      showFragranceSelector: false
    });
  },

  // 选择图片
  chooseImage() {
    const remainingCount = this.data.maxImages - this.data.images.length;
    
    wx.chooseImage({
      count: remainingCount,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const images = [...this.data.images, ...res.tempFilePaths];
        this.setData({ images });
      }
    });
  },

  // 预览图片
  previewImage(e) {
    const index = e.currentTarget.dataset.index;
    wx.previewImage({
      current: this.data.images[index],
      urls: this.data.images
    });
  },

  // 删除图片
  deleteImage(e) {
    const index = e.currentTarget.dataset.index;
    const images = [...this.data.images];
    images.splice(index, 1);
    this.setData({ images });
  },

  // 发布帖子
  submitPost() {
    if (!this.data.content.trim()) {
      wx.showToast({
        title: '请输入内容',
        icon: 'none'
      });
      return;
    }

    this.setData({ submitting: true });
    wx.showLoading({
      title: '发布中...'
    });

    // 构建帖子数据
    const postData = {
      content: this.data.content.trim(),
      fragranceId: this.data.selectedFragrance ? this.data.selectedFragrance.id : null,
      images: this.data.images
    };

    // 调用后端API发布帖子
    app.request('/community/posts', 'POST', postData)
      .then(res => {
        wx.hideLoading();
        this.setData({ submitting: false });
        
        if (res.code === 0) {
          wx.showToast({
            title: '发布成功',
            icon: 'success'
          });
          
          // 延迟返回，让用户看到成功提示
          setTimeout(() => {
            wx.navigateBack();
          }, 1500);
        } else {
          wx.showToast({
            title: res.message || '发布失败',
            icon: 'none'
          });
        }
      })
      .catch(err => {
        wx.hideLoading();
        this.setData({ submitting: false });
        console.error('发布帖子失败:', err);
        wx.showToast({
          title: '网络错误，请重试',
          icon: 'none'
        });
      });
  }
});