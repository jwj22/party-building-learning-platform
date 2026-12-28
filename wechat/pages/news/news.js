// pages/news/news.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    clubList: [],
    selectedClubId: null,
    searchForm: {
      title: ''
    },
    newsList: [],
    pageNumber: 1,
    pageSize: 10,
    total: 0,
    loading: false,
    defaultCover: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E资讯封面%3C/text%3E%3C/svg%3E'
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadClubList();
    this.loadNewsList();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadNewsList();
    wx.stopPullDownRefresh();
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.newsList.length < this.data.total && !this.data.loading) {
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
   * 加载板块列表
   */
  loadClubList() {
    if (!this.data.userInfo || !this.data.userInfo.userId) return;
    
    api.getMyClubs(this.data.userInfo.userId).then(function(res) {
      if (res.success) {
        this.setData({
          clubList: res.data || []
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('加载板块列表失败:', err);
    }.bind(this));
  },

  /**
   * 板块tag点击
   */
  handleClubTagClick(e) {
    const clubId = e.currentTarget.dataset.clubId;
    this.setData({
      selectedClubId: clubId === 'null' ? null : clubId,
      pageNumber: 1,
      newsList: []
    });
    this.loadNewsList();
  },

  /**
   * 加载资讯列表
   */
  loadNewsList() {
    this.setData({ loading: true });
    const params = {
      pageNumber: this.data.pageNumber,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.title) {
      params.title = this.data.searchForm.title;
    }
    if (this.data.selectedClubId) {
      params.clubId = this.data.selectedClubId;
    }

    api.getNewsList(params).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const newsList = (res.data.newsList || []).map(function(news) {
          return {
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
            formattedPublishTime: this.formatDateTime(news.publishTime),
            statusType: this.getStatusTagType(news.status)
          };
        }.bind(this));
        this.setData({
          newsList: newsList,
          total: res.data.total || 0
        });
      } else {
        wx.showToast({
          title: res.message || '加载失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('加载资讯列表失败:', err);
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
    if (this.data.newsList.length >= this.data.total) {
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
    if (this.data.selectedClubId) {
      params.clubId = this.data.selectedClubId;
    }

    api.getNewsList(params).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const newNewsList = (res.data.newsList || []).map(function(news) {
          return {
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
            formattedPublishTime: this.formatDateTime(news.publishTime),
            statusType: this.getStatusTagType(news.status)
          };
        }.bind(this));
        const currentNewsList = this.data.newsList || [];
        this.setData({
          newsList: currentNewsList.concat(newNewsList),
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
      newsList: []
    });
    this.loadNewsList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        title: ''
      },
      selectedClubId: null,
      pageNumber: 1,
      newsList: []
    });
    this.loadNewsList();
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    const news = e.currentTarget.dataset.news;
    wx.navigateTo({
      url: '/pages/newsDetail/newsDetail?newsId=' + news.id
    });
  },

  /**
   * 预览封面图片
   */
  handlePreviewCover(e) {
    const coverImage = e.currentTarget.dataset.coverImage;
    if (!coverImage) return;
    wx.previewImage({
      urls: [coverImage],
      current: coverImage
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
   * 截断文本
   */
  truncateText(text, length) {
    if (!text) return '';
    return text.length > length ? text.substring(0, length) + '...' : text;
  }
});
