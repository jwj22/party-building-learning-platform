// pages/club/club.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    searchForm: {
      clubName: '',
      categoryId: null,
      presidentName: ''
    },
    clubs: [],
    categories: [],
    pageNumber: 1,
    pageSize: 12,
    total: 0,
    loading: false,
    myApplications: [],
    defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E'
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadCategories();
    this.loadClubList();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadClubList();
    this.loadMyApplications();
    wx.stopPullDownRefresh();
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.clubs.length < this.data.total && !this.data.loading) {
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
      this.loadMyApplications();
    }
  },

  /**
   * 加载分类列表
   */
  loadCategories() {
    api.getAllClubCategories().then(res => {
      if (res.success) {
        this.setData({
          categories: res.data || []
        });
      }
    }).catch(err => {
      console.error('加载分类失败:', err);
    });
  },

  /**
   * 加载板块列表
   */
  loadClubList() {
    this.setData({ loading: true });
    const params = {};
    if (this.data.searchForm.clubName) {
      params.clubName = this.data.searchForm.clubName;
    }
    if (this.data.searchForm.categoryId) {
      params.categoryId = this.data.searchForm.categoryId;
    }
    if (this.data.searchForm.presidentName) {
      params.presidentName = this.data.searchForm.presidentName;
    }
    params.pageNumber = this.data.pageNumber;
    params.pageSize = this.data.pageSize;

    api.getClubList(params).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        this.setData({
          clubs: res.data.clubs || [],
          total: res.data.total || 0
        });
      } else {
        wx.showToast({
          title: res.message || '加载失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      console.error('加载板块列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
    });
  },

  /**
   * 加载更多
   */
  loadMore() {
    if (this.data.clubs.length >= this.data.total) {
      return;
    }
    const nextPage = this.data.pageNumber + 1;
    this.setData({ pageNumber: nextPage, loading: true });
    
    const params = {};
    if (this.data.searchForm.clubName) {
      params.clubName = this.data.searchForm.clubName;
    }
    if (this.data.searchForm.categoryId) {
      params.categoryId = this.data.searchForm.categoryId;
    }
    if (this.data.searchForm.presidentName) {
      params.presidentName = this.data.searchForm.presidentName;
    }
    params.pageNumber = nextPage;
    params.pageSize = this.data.pageSize;

    api.getClubList(params).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        const newClubs = res.data.clubs || [];
        const currentClubs = this.data.clubs || [];
        this.setData({
          clubs: currentClubs.concat(newClubs),
          total: res.data.total || 0
        });
      }
    }).catch(err => {
      console.error('加载更多失败:', err);
      this.setData({ loading: false });
    });
  },

  /**
   * 加载我的申请列表
   */
  loadMyApplications() {
    if (!this.data.userInfo || !this.data.userInfo.userId) return;

    api.getMyApplications(this.data.userInfo.userId).then(res => {
      if (res.success) {
        this.setData({
          myApplications: res.data || []
        });
      }
    }).catch(err => {
      console.error('加载申请列表失败:', err);
    });
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    const field = e.currentTarget.dataset.field;
    const searchForm = this.data.searchForm;
    if (field === 'clubName') {
      searchForm.clubName = e.detail.value;
    } else if (field === 'presidentName') {
      searchForm.presidentName = e.detail.value;
    }
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 分类选择
   */
  onCategorySelect(e) {
    const categoryId = e.currentTarget.dataset.categoryId;
    const searchForm = this.data.searchForm;
    if (categoryId === '') {
      searchForm.categoryId = null;
    } else {
      searchForm.categoryId = categoryId;
    }
    this.setData({
      searchForm: searchForm
    });
    // 自动触发搜索
    this.handleSearch();
  },

  /**
   * 搜索
   */
  handleSearch() {
    this.setData({ 
      pageNumber: 1,
      clubs: []
    });
    this.loadClubList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        clubName: '',
        categoryId: null,
        presidentName: ''
      },
      pageNumber: 1,
      clubs: []
    });
    this.loadClubList();
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    const club = e.currentTarget.dataset.club;
    wx.navigateTo({
      url: `/pages/clubDetail/clubDetail?clubId=${club.id}`
    });
  },

  /**
   * 申请加入
   */
  handleApply(e) {
    const club = e.currentTarget.dataset.club;
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    if (this.isAlreadyApplied(club.id)) {
      wx.showToast({
        title: '您已申请过此板块',
        icon: 'none'
      });
      return;
    }

    wx.showModal({
      title: '提示',
      content: '确定要申请加入此板块吗？',
      success: (res) => {
        if (res.confirm) {
          this.submitApplication(club.id);
        }
      }
    });
  },

  /**
   * 提交申请
   */
  submitApplication(clubId) {
    wx.showLoading({
      title: '提交中...'
    });

    api.applyForClub(clubId, this.data.userInfo.userId).then(res => {
      wx.hideLoading();
      if (res.success) {
        wx.showToast({
          title: '申请提交成功',
          icon: 'success'
        });
        this.loadMyApplications();
        this.loadClubList();
      } else {
        wx.showToast({
          title: res.message || '申请失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      wx.hideLoading();
      console.error('申请提交异常:', err);
      wx.showToast({
        title: '申请提交异常',
        icon: 'none'
      });
    });
  },

  /**
   * 检查是否已申请
   */
  isAlreadyApplied(clubId) {
    return this.data.myApplications.some(app => 
      app.clubId === clubId && app.status !== '已拒绝'
    );
  },

  /**
   * 截断文本
   */
  truncateText(text, length) {
    if (!text) return '';
    return text.length > length ? text.substring(0, length) + '...' : text;
  }
});
