// pages/announcementDetail/announcementDetail.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    announcementId: null,
    userInfo: null,
    announcement: {},
    loading: true
  },

  onLoad(options) {
    this.checkLogin();
    const announcementId = options.announcementId;
    if (!announcementId) {
      wx.showToast({
        title: '无效的公告ID',
        icon: 'none'
      });
      setTimeout(function() {
        wx.navigateBack();
      }, 1500);
      return;
    }
    this.setData({ announcementId: announcementId });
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
   * 加载公告详情数据
   */
  loadData() {
    if (!this.data.announcementId) return;

    this.setData({ loading: true });
    api.getAnnouncementDetail(this.data.announcementId).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const announcement = res.data || {};
        var imageList = this.getImageList(announcement.images || '');
        const formattedAnnouncement = {
          id: announcement.id,
          title: announcement.title,
          content: announcement.content,
          images: announcement.images || '',
          imageList: imageList,
          publishTime: announcement.publishTime,
          publisherId: announcement.publisherId,
          publisherName: announcement.publisherName,
          status: announcement.status,
          createTime: announcement.createTime
        };
        formattedAnnouncement.formattedPublishTime = this.formatDateTime(announcement.publishTime);
        formattedAnnouncement.formattedCreateTime = this.formatDateTime(announcement.createTime);
        
        this.setData({
          announcement: formattedAnnouncement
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
   * 预览图片
   */
  handlePreviewImage(e) {
    const imageUrl = e.currentTarget.dataset.image;
    const imageList = this.data.announcement.imageList || [];
    if (!imageUrl || !imageList || imageList.length === 0) return;
    wx.previewImage({
      urls: imageList,
      current: imageUrl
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
   * 获取图片列表
   */
  getImageList(images) {
    if (!images || images.trim() === '') {
      return [];
    }
    return images.split(',').filter(function(url) {
      return url.trim() !== '';
    });
  },

  /**
   * 返回上一页
   */
  navigateBack() {
    wx.navigateBack();
  }
});

