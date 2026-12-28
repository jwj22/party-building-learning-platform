// pages/clubApplication/clubApplication.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    searchForm: {
      clubName: '',
      status: ''
    },
    applicationList: [],
    allApplicationList: [],
    loading: false,
    statusOptions: ['待审核', '已通过', '已拒绝']
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadApplicationList();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadApplicationList();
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
   * 加载申请列表
   */
  loadApplicationList() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      return;
    }

    this.setData({ loading: true });
    api.getMyApplications(this.data.userInfo.userId).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        var applications = res.data || [];
        // 格式化数据
        applications = applications.map(function(application) {
          return {
            id: application.id,
            clubId: application.clubId,
            studentId: application.studentId,
            status: application.status,
            applyTime: application.applyTime,
            reviewTime: application.reviewTime,
            reviewerId: application.reviewerId,
            clubName: application.clubName,
            studentName: application.studentName,
            studentIdNo: application.studentIdNo,
            formattedApplyTime: this.formatDateTime(application.applyTime),
            formattedReviewTime: application.reviewTime ? this.formatDateTime(application.reviewTime) : '-',
            statusType: this.getStatusType(application.status)
          };
        }.bind(this));
        this.setData({
          allApplicationList: applications
        });
        this.filterApplicationList();
      } else {
        wx.showToast({
          title: res.message || '加载失败',
          icon: 'none'
        });
      }
    }).catch(function(err) {
      console.error('加载申请列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
    }.bind(this));
  },

  /**
   * 筛选申请列表
   */
  filterApplicationList() {
    var applications = this.data.allApplicationList;
    var searchForm = this.data.searchForm;

    // 按板块名称筛选
    if (searchForm.clubName) {
      applications = applications.filter(function(app) {
        return app.clubName && app.clubName.indexOf(searchForm.clubName) !== -1;
      });
    }

    // 按状态筛选
    if (searchForm.status) {
      applications = applications.filter(function(app) {
        return app.status === searchForm.status;
      });
    }

    this.setData({
      applicationList: applications
    });
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    var searchForm = this.data.searchForm;
    searchForm.clubName = e.detail.value;
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 状态选择
   */
  onStatusSelect(e) {
    var status = e.currentTarget.dataset.status;
    var searchForm = this.data.searchForm;
    if (status === '') {
      searchForm.status = '';
    } else {
      searchForm.status = status;
    }
    this.setData({
      searchForm: searchForm
    });
    this.filterApplicationList();
  },

  /**
   * 搜索
   */
  handleSearch() {
    this.filterApplicationList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        clubName: '',
        status: ''
      }
    });
    this.filterApplicationList();
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    var application = e.currentTarget.dataset.application;
    wx.navigateTo({
      url: '/pages/clubDetail/clubDetail?clubId=' + application.clubId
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
  },

  /**
   * 获取状态类型
   */
  getStatusType(status) {
    var statusMap = {
      '待审核': 'warning',
      '已通过': 'success',
      '已拒绝': 'danger'
    };
    return statusMap[status] || 'info';
  }
});

