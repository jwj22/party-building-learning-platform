// pages/newsDetail/newsDetail.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    newsId: null,
    userInfo: null,
    news: {},
    loading: true,
    defaultCover: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E资讯封面%3C/text%3E%3C/svg%3E'
  },

  onLoad(options) {
    this.checkLogin();
    const newsId = options.newsId;
    if (!newsId) {
      wx.showToast({
        title: '无效的资讯ID',
        icon: 'none'
      });
      setTimeout(function() {
        wx.navigateBack();
      }, 1500);
      return;
    }
    this.setData({ newsId: newsId });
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
   * 加载资讯详情数据
   */
  loadData() {
    if (!this.data.newsId) return;

    this.setData({ loading: true });
    api.getNewsDetail(this.data.newsId).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const news = res.data || {};
        const formattedNews = {
          id: news.id,
          title: news.title,
          content: news.content,
          coverImage: news.coverImage,
          publishTime: news.publishTime,
          publisherId: news.publisherId,
          publisherName: news.publisherName,
          status: news.status,
          clubId: news.clubId,
          clubName: news.clubName,
          createTime: news.createTime
        };
        formattedNews.formattedPublishTime = this.formatDateTime(news.publishTime);
        formattedNews.formattedCreateTime = this.formatDateTime(news.createTime);
        formattedNews.statusType = this.getStatusTagType(news.status);
        
        this.setData({
          news: formattedNews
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
   * 预览封面图片
   */
  handlePreviewCover() {
    if (!this.data.news.coverImage) return;
    wx.previewImage({
      urls: [this.data.news.coverImage],
      current: this.data.news.coverImage
    });
  },

  /**
   * 格式化日期时间
   */
  formatDateTime(dateTime) {
    if (!dateTime) return '-';
    const d = new Date(dateTime);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const hours = String(d.getHours()).padStart(2, '0');
    const minutes = String(d.getMinutes()).padStart(2, '0');
    return year + '-' + month + '-' + day + ' ' + hours + ':' + minutes;
  },

  /**
   * 获取状态标签类型
   */
  getStatusTagType(status) {
    const statusMap = {
      '草稿': 'info',
      '已发布': 'success'
    };
    return statusMap[status] || 'info';
  },

  /**
   * 返回上一页
   */
  navigateBack() {
    wx.navigateBack();
  }
});

