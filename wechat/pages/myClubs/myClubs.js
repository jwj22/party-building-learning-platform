// pages/myClubs/myClubs.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    searchForm: {
      clubName: '',
      status: ''
    },
    clubs: [],
    filteredClubs: [],
    loading: false,
    statusOptions: [
      { label: '全部', value: '' },
      { label: '正常', value: '正常' },
      { label: '暂停', value: '暂停' },
      { label: '注销', value: '注销' }
    ],
    statusIndex: 0,
    defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E'
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadMyClubs();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadMyClubs();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadMyClubs();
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
   * 加载我的板块列表
   */
  loadMyClubs() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      return;
    }

    this.setData({ loading: true });
    api.getMyClubs(this.data.userInfo.userId).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        var clubs = res.data || [];
        clubs = this.processClubs(clubs);
        this.setData({
          clubs: clubs
        });
        this.filterClubs();
      } else {
        wx.showToast({
          title: res.message || '加载失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      console.error('加载我的板块列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
    });
  },

  /**
   * 处理板块数据，添加预处理属性
   */
  processClubs(clubs) {
    var self = this;
    return clubs.map(function(club) {
      club.statusType = self.getStatusTypeValue(club.status);
      club.isPresidentFlag = self.isPresident(club);
      club.formattedJoinTime = self.formatDateTime(club.joinTime);
      club.roleText = club.isPresidentFlag ? '负责人' : '普通成员';
      club.roleClass = club.isPresidentFlag ? 'president' : 'member';
      return club;
    });
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    var field = e.currentTarget.dataset.field;
    var searchForm = this.data.searchForm;
    if (field === 'clubName') {
      searchForm.clubName = e.detail.value;
    }
    this.setData({
      searchForm: searchForm
    });
    this.filterClubs();
  },

  /**
   * 状态选择
   */
  onStatusChange(e) {
    var index = parseInt(e.detail.value);
    var statusOptions = this.data.statusOptions;
    var status = statusOptions[index].value;
    var searchForm = this.data.searchForm;
    searchForm.status = status;
    this.setData({
      statusIndex: index,
      searchForm: searchForm
    });
    this.filterClubs();
  },

  /**
   * 搜索
   */
  handleSearch() {
    this.filterClubs();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        clubName: '',
        status: ''
      },
      statusIndex: 0
    });
    this.filterClubs();
  },

  /**
   * 筛选板块
   */
  filterClubs() {
    var clubs = this.data.clubs || [];
    var searchForm = this.data.searchForm;
    var filteredClubs = clubs;

    if (searchForm.clubName) {
      filteredClubs = filteredClubs.filter(function(club) {
        return club.clubName && club.clubName.indexOf(searchForm.clubName) !== -1;
      });
    }

    if (searchForm.status) {
      filteredClubs = filteredClubs.filter(function(club) {
        return club.status === searchForm.status;
      });
    }

    this.setData({
      filteredClubs: filteredClubs
    });
  },

  /**
   * 获取状态类型值（用于wxml）
   */
  getStatusTypeValue(status) {
    var statusMap = {
      '正常': 'success',
      '暂停': 'warning',
      '注销': 'danger',
      '审核中': 'info'
    };
    return statusMap[status] || 'info';
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    const club = e.currentTarget.dataset.club;
    wx.navigateTo({
      url: '/pages/clubDetail/clubDetail?clubId=' + club.id
    });
  },

  /**
   * 管理入口
   */
  handleManage(e) {
    wx.showToast({
      title: '管理功能开发中',
      icon: 'none'
    });
  },

  /**
   * 退出板块
   */
  handleQuit(e) {
    const club = e.currentTarget.dataset.club;
    wx.showModal({
      title: '提示',
      content: '确定要退出此板块吗？退出后将无法参与该板块的活动。',
      success: (res) => {
        if (res.confirm) {
          this.quitClub(club.id);
        }
      }
    });
  },

  /**
   * 退出板块请求
   */
  quitClub(clubId) {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      return;
    }

    wx.showLoading({
      title: '退出中...'
    });

    api.quitClub(clubId, this.data.userInfo.userId).then(res => {
      wx.hideLoading();
      if (res.success) {
        wx.showToast({
          title: '退出板块成功',
          icon: 'success'
        });
        this.loadMyClubs();
      } else {
        wx.showToast({
          title: res.message || '退出板块失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      wx.hideLoading();
      console.error('退出板块异常:', err);
      wx.showToast({
        title: '退出板块异常',
        icon: 'none'
      });
    });
  },

  /**
   * 判断是否是负责人
   */
  isPresident(club) {
    if (!club || !club.presidentId || !this.data.userInfo) {
      return false;
    }
    return club.presidentId === this.data.userInfo.userId;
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
