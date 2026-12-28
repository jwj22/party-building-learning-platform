// pages/announcement/announcement.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    searchForm: {
      title: ''
    },
    announcementList: [],
    pageNumber: 1,
    pageSize: 10,
    total: 0,
    loading: false
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadAnnouncementList();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadAnnouncementList();
    wx.stopPullDownRefresh();
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.announcementList.length < this.data.total && !this.data.loading) {
      this.loadMore();
    }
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
   * 加载公告列表
   */
  loadAnnouncementList() {
    this.setData({ loading: true });
    const params = {
      pageNumber: this.data.pageNumber,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.title) {
      params.title = this.data.searchForm.title;
    }

    api.getAnnouncementList(params).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const announcementList = (res.data.announcementList || []).map(function(announcement) {
          var imageList = this.getImageList(announcement.images || '');
          return {
            id: announcement.id,
            title: announcement.title,
            content: announcement.content,
            images: announcement.images || '',
            imageList: imageList,
            firstImage: imageList.length > 0 ? imageList[0] : null,
            publishTime: announcement.publishTime,
            publisherId: announcement.publisherId,
            publisherName: announcement.publisherName,
            status: announcement.status,
            formattedPublishTime: this.formatDateTime(announcement.publishTime)
          };
        }.bind(this));
        this.setData({
          announcementList: announcementList,
          total: res.data.total || 0
        });
      } else {
        wx.showToast({
          title: res.message || '加载失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('加载公告列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 加载更多
   */
  loadMore() {
    if (this.data.announcementList.length >= this.data.total) {
      return;
    }
    const nextPage = this.data.pageNumber + 1;
    this.setData({ pageNumber: nextPage, loading: true });
    
    const params = {
      pageNumber: nextPage,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.title) {
      params.title = this.data.searchForm.title;
    }

    api.getAnnouncementList(params).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const newAnnouncementList = (res.data.announcementList || []).map(function(announcement) {
          var imageList = this.getImageList(announcement.images || '');
          return {
            id: announcement.id,
            title: announcement.title,
            content: announcement.content,
            images: announcement.images || '',
            imageList: imageList,
            firstImage: imageList.length > 0 ? imageList[0] : null,
            publishTime: announcement.publishTime,
            publisherId: announcement.publisherId,
            publisherName: announcement.publisherName,
            status: announcement.status,
            formattedPublishTime: this.formatDateTime(announcement.publishTime)
          };
        }.bind(this));
        const currentAnnouncementList = this.data.announcementList || [];
        this.setData({
          announcementList: currentAnnouncementList.concat(newAnnouncementList),
          total: res.data.total || 0
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('加载更多失败:', err);
      this.setData({ loading: false });
    }.bind(this));
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    const searchForm = this.data.searchForm;
    searchForm.title = e.detail.value;
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 搜索
   */
  handleSearch() {
    this.setData({ 
      pageNumber: 1,
      announcementList: []
    });
    this.loadAnnouncementList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        title: ''
      },
      pageNumber: 1,
      announcementList: []
    });
    this.loadAnnouncementList();
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    const announcement = e.currentTarget.dataset.announcement;
    wx.navigateTo({
      url: '/pages/announcementDetail/announcementDetail?announcementId=' + announcement.id
    });
  },

  /**
   * 预览图片
   */
  handlePreviewImage(e) {
    const imageUrl = e.currentTarget.dataset.image;
    const imageList = e.currentTarget.dataset.imageList;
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
   * 截断文本
   */
  truncateText(text, length) {
    if (!text) return '';
    return text.length > length ? text.substring(0, length) + '...' : text;
  }
});

