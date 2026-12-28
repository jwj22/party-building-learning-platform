// pages/myReplies/myReplies.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    searchForm: {
      postTitle: '',
      createTimeBegin: '',
      createTimeEnd: '',
      createTimeBeginDate: '',
      createTimeEndDate: ''
    },
    replies: [],
    pageNumber: 1,
    pageSize: 10,
    total: 0,
    totalPages: 0,
    loading: false,
    imageList: [],
    currentImageIndex: 0
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadReplyList();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadReplyList();
    wx.stopPullDownRefresh();
  },

  /**
   * 检查登录状态
   */
  checkLogin() {
    const userInfo = getStorage('userInfo');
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
    const userInfo = getStorage('userInfo');
    if (userInfo) {
      this.setData({ userInfo: userInfo });
    }
  },

  /**
   * 加载评论列表
   */
  loadReplyList() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      return;
    }

    this.setData({ loading: true });
    var params = {
      studentId: this.data.userInfo.userId,
      pageNumber: this.data.pageNumber,
      pageSize: this.data.pageSize
    };

    if (this.data.searchForm.postTitle) {
      params.postTitle = this.data.searchForm.postTitle;
    }
    if (this.data.searchForm.createTimeBegin) {
      params.createTimeBegin = this.data.searchForm.createTimeBegin;
    }
    if (this.data.searchForm.createTimeEnd) {
      params.createTimeEnd = this.data.searchForm.createTimeEnd;
    }

    api.getMyReplyList(params).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        var replies = res.data.replies || [];
        replies = this.processReplies(replies);
        var total = res.data.total || 0;
        var pageSize = res.data.pageSize || 10;
        var totalPages = Math.ceil(total / pageSize);
        this.setData({
          replies: replies,
          total: total,
          pageNumber: res.data.pageNumber || 1,
          pageSize: pageSize,
          totalPages: totalPages
        });
      } else {
        wx.showToast({
          title: res.message || '获取评论列表失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('获取评论列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '获取评论列表失败',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 处理评论数据
   */
  processReplies(replies) {
    var self = this;
    return replies.map(function(reply) {
      reply.formattedCreateTime = self.formatDateTime(reply.createTime);
      reply.postImageList = self.getPostImages(reply.postImages);
      return reply;
    });
  },

  /**
   * 获取帖子图片列表（最多3张）
   */
  getPostImages(imagesStr) {
    if (!imagesStr) {
      return [];
    }
    var images = imagesStr.split(',').filter(function(img) {
      return img && img.trim();
    });
    return images.slice(0, 3);
  },

  /**
   * 搜索输入
   */
  onPostTitleInput(e) {
    var searchForm = this.data.searchForm;
    searchForm.postTitle = e.detail.value;
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 开始时间选择
   */
  onStartTimeChange(e) {
    var searchForm = this.data.searchForm;
    var dateValue = e.detail.value;
    searchForm.createTimeBeginDate = dateValue;
    if (dateValue) {
      searchForm.createTimeBegin = dateValue + ' 00:00:00';
    } else {
      searchForm.createTimeBegin = '';
    }
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 结束时间选择
   */
  onEndTimeChange(e) {
    var searchForm = this.data.searchForm;
    var dateValue = e.detail.value;
    searchForm.createTimeEndDate = dateValue;
    if (dateValue) {
      searchForm.createTimeEnd = dateValue + ' 23:59:59';
    } else {
      searchForm.createTimeEnd = '';
    }
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 搜索
   */
  handleSearch() {
    this.setData({
      pageNumber: 1
    });
    this.loadReplyList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        postTitle: '',
        createTimeBegin: '',
        createTimeEnd: '',
        createTimeBeginDate: '',
        createTimeEndDate: ''
      },
      pageNumber: 1
    });
    this.loadReplyList();
  },

  /**
   * 上一页
   */
  handlePrevPage() {
    if (this.data.pageNumber > 1) {
      this.setData({
        pageNumber: this.data.pageNumber - 1
      });
      this.loadReplyList();
    }
  },

  /**
   * 下一页
   */
  handleNextPage() {
    if (this.data.pageNumber < this.data.totalPages) {
      this.setData({
        pageNumber: this.data.pageNumber + 1
      });
      this.loadReplyList();
    }
  },

  /**
   * 查看帖子详情
   */
  handleViewPost(e) {
    var postId = e.currentTarget.dataset.postId;
    wx.navigateTo({
      url: '/pages/forumDetail/forumDetail?postId=' + postId
    });
  },

  /**
   * 删除评论
   */
  handleDelete(e) {
    var reply = e.currentTarget.dataset.reply;
    var self = this;
    wx.showModal({
      title: '提示',
      content: '确定要删除这条评论吗？',
      success: function(res) {
        if (res.confirm) {
          self.deleteReply(reply.id);
        }
      }
    });
  },

  /**
   * 删除评论请求
   */
  deleteReply(replyId) {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '用户信息不存在',
        icon: 'none'
      });
      return;
    }

    wx.showLoading({
      title: '删除中...'
    });

    api.deleteMyReply(replyId, this.data.userInfo.userId).then(function(res) {
      wx.hideLoading();
      if (res.success) {
        wx.showToast({
          title: '删除评论成功',
          icon: 'success'
        });
        this.loadReplyList();
      } else {
        wx.showToast({
          title: res.message || '删除评论失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      wx.hideLoading();
      console.error('删除评论失败:', err);
      wx.showToast({
        title: '删除评论失败',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 预览帖子图片
   */
  handlePreviewPostImages(e) {
    var imagesStr = e.currentTarget.dataset.images;
    var startIndex = parseInt(e.currentTarget.dataset.index) || 0;
    if (!imagesStr) {
      return;
    }
    var imageList = imagesStr.split(',').filter(function(img) {
      return img && img.trim();
    });
    if (imageList.length === 0) {
      return;
    }
    var currentIndex = Math.min(startIndex, imageList.length - 1);
    wx.previewImage({
      urls: imageList,
      current: imageList[currentIndex] || imageList[0]
    });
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
  }
});
