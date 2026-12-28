// pages/forumDetail/forumDetail.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    postId: null,
    userInfo: null,
    post: {},
    replies: [],
    loading: true,
    replyForm: {
      content: ''
    },
    replyLoading: false,
    likeLoading: false,
    favoriteLoading: false,
    imageList: [],
    defaultAvatar: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 100 100%22%3E%3Ccircle cx=%2250%22 cy=%2250%22 r=%2250%22 fill=%22%23e0e0e0%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E%E5%A4%B4%E5%83%8F%3C/text%3E%3C/svg%3E'
  },

  onLoad(options) {
    this.checkLogin();
    var postId = options.postId;
    if (!postId) {
      wx.showToast({
        title: '无效的帖子ID',
        icon: 'none'
      });
      setTimeout(function() {
        wx.navigateBack();
      }, 1500);
      return;
    }
    this.setData({ postId: postId });
    this.loadUserInfo();
    this.loadData();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadData();
    wx.stopPullDownRefresh();
  },

  /**
   * 检查登录状态
   */
  checkLogin() {
    var userInfo = getStorage('userInfo');
    if (!userInfo) {
      wx.reLaunch({
        url: '/pages/login/login'
      });
      return;
    }
  },

  /**
   * 加载用户信息
   */
  loadUserInfo() {
    var userInfo = getStorage('userInfo');
    if (userInfo) {
      this.setData({ userInfo: userInfo });
    }
  },

  /**
   * 加载帖子详情数据
   */
  loadData() {
    if (!this.data.postId || !this.data.userInfo || !this.data.userInfo.userId) return;

    this.setData({ loading: true });
    api.getForumPostDetail(this.data.postId, this.data.userInfo.userId).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        var post = res.data || {};
        var replies = res.data.replies || [];
        var imageList = [];
        if (post.images) {
          imageList = post.images.split(',').filter(function(url) {
            return url && url.trim();
          });
        }
        this.setData({
          post: post,
          replies: replies,
          imageList: imageList
        });
      } else {
        wx.showToast({
          title: res.message || '加载详情失败',
          icon: 'none'
        });
        setTimeout(function() {
          wx.navigateBack();
        }, 1500);
      }
    }.bind(this)).catch(function(err) {
      console.error('加载详情失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载详情异常',
        icon: 'none'
      });
      setTimeout(function() {
        wx.navigateBack();
      }, 1500);
    }.bind(this));
  },

  /**
   * 点赞
   */
  handleLike() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }
    this.setData({ likeLoading: true });
    api.toggleForumPostLike(this.data.post.id, this.data.userInfo.userId).then(function(res) {
      this.setData({ likeLoading: false });
      if (res.success) {
        this.data.post.isLiked = res.data.isLiked;
        this.loadData();
      } else {
        wx.showToast({
          title: res.message || '操作失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('操作异常:', err);
      this.setData({ likeLoading: false });
      wx.showToast({
        title: '操作异常',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 收藏
   */
  handleFavorite() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }
    this.setData({ favoriteLoading: true });
    api.toggleForumPostFavorite(this.data.post.id, this.data.userInfo.userId).then(function(res) {
      this.setData({ favoriteLoading: false });
      if (res.success) {
        this.data.post.isFavorited = res.data.isFavorited;
        wx.showToast({
          title: res.message || '操作成功',
          icon: 'success'
        });
      } else {
        wx.showToast({
          title: res.message || '操作失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('操作异常:', err);
      this.setData({ favoriteLoading: false });
      wx.showToast({
        title: '操作异常',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 回复内容输入
   */
  onReplyContentInput(e) {
    this.setData({
      'replyForm.content': e.detail.value
    });
  },

  /**
   * 提交回复
   */
  handleReplySubmit() {
    var content = this.data.replyForm.content;
    if (!content || !content.trim()) {
      wx.showToast({
        title: '请输入回复内容',
        icon: 'none'
      });
      return;
    }
    if (content.length > 2000) {
      wx.showToast({
        title: '回复内容长度不能超过2000个字符',
        icon: 'none'
      });
      return;
    }

    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    this.setData({ replyLoading: true });
    api.replyForumPost(this.data.post.id, this.data.userInfo.userId, content).then(function(res) {
      this.setData({ replyLoading: false });
      if (res.success) {
        wx.showToast({
          title: '回复成功',
          icon: 'success'
        });
        this.setData({
          'replyForm.content': ''
        });
        this.loadData();
      } else {
        wx.showToast({
          title: res.message || '回复失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('回复异常:', err);
      this.setData({ replyLoading: false });
      wx.showToast({
        title: '回复异常',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 格式化日期时间
   */
  formatDateTime(dateTime) {
    if (!dateTime) return '-';
    var d = new Date(dateTime);
    var year = d.getFullYear();
    var month = String(d.getMonth() + 1).padStart(2, '0');
    var day = String(d.getDate()).padStart(2, '0');
    var hours = String(d.getHours()).padStart(2, '0');
    var minutes = String(d.getMinutes()).padStart(2, '0');
    return year + '-' + month + '-' + day + ' ' + hours + ':' + minutes;
  },

  /**
   * 预览图片
   */
  handlePreviewImage(e) {
    var index = e.currentTarget.dataset.index;
    var imageList = this.data.imageList;
    wx.previewImage({
      urls: imageList,
      current: imageList[index]
    });
  },

  /**
   * 返回上一页
   */
  navigateBack() {
    wx.navigateBack();
  }
});

