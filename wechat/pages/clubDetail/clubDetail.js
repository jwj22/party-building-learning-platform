// pages/clubDetail/clubDetail.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    clubId: null,
    userInfo: null,
    club: {},
    activities: [],
    members: [],
    myApplications: [],
    loading: true,
    isApplied: false,
    defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E',
    defaultAvatar: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 100 100%22%3E%3Ccircle cx=%2250%22 cy=%2250%22 r=%2250%22 fill=%22%23e0e0e0%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E%E5%A4%B4%E5%83%8F%3C/text%3E%3C/svg%3E'
  },

  onLoad(options) {
    this.checkLogin();
    const clubId = options.clubId;
    if (!clubId) {
      wx.showToast({
        title: '无效的板块ID',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
      return;
    }
    this.setData({ clubId: clubId });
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
    this.loadMyApplications();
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
      this.loadMyApplications();
    }
  },

  /**
   * 加载板块详情数据
   */
  loadData() {
    if (!this.data.clubId) return;

    this.setData({ loading: true });
    api.getClubDetail(this.data.clubId).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        const club = res.data.club || {};
        const activities = (res.data.activities || []).map(activity => {
          // 格式化活动数据
          const formattedActivity = {
            id: activity.id,
            activityName: activity.activityName,
            description: activity.description,
            startTime: activity.startTime,
            endTime: activity.endTime,
            location: activity.location,
            participantLimit: activity.participantLimit,
            status: activity.status,
            activityType: activity.activityType,
            posters: activity.posters,
            clubId: activity.clubId,
            clubName: activity.clubName
          };
          formattedActivity.formattedStartTime = this.formatDateTime(activity.startTime);
          formattedActivity.formattedEndTime = this.formatDateTime(activity.endTime);
          formattedActivity.posterList = this.getPosterList(activity.posters);
          formattedActivity.statusType = this.getActivityStatusType(activity.status);
          return formattedActivity;
        });
        
        const formattedClub = {
          id: club.id,
          clubName: club.clubName,
          categoryName: club.categoryName,
          presidentName: club.presidentName,
          presidentPhone: club.presidentPhone,
          foundingTime: club.foundingTime,
          description: club.description,
          logo: club.logo,
          status: club.status
        };
        formattedClub.formattedFoundingTime = this.formatDate(club.foundingTime);
        
        this.setData({
          club: formattedClub,
          activities: activities,
          members: res.data.members || []
        });
      } else {
        wx.showToast({
          title: res.message || '加载详情失败',
          icon: 'none'
        });
        setTimeout(() => {
          wx.navigateBack();
        }, 1500);
      }
    }).catch(err => {
      console.error('加载详情失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载详情异常',
        icon: 'none'
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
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
        // 更新申请状态
        this.updateApplyStatus();
      }
    }).catch(err => {
      console.error('加载申请列表失败:', err);
    });
  },

  /**
   * 更新申请状态
   */
  updateApplyStatus() {
    const isApplied = this.isAlreadyApplied();
    this.setData({
      isApplied: isApplied
    });
  },

  /**
   * 申请加入
   */
  handleApply() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    if (this.isAlreadyApplied()) {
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
          this.submitApplication();
        }
      }
    });
  },

  /**
   * 提交申请
   */
  submitApplication() {
    wx.showLoading({
      title: '提交中...'
    });

    api.applyForClub(this.data.club.id, this.data.userInfo.userId).then(res => {
      wx.hideLoading();
      if (res.success) {
        wx.showToast({
          title: '申请提交成功',
          icon: 'success'
        });
        this.loadMyApplications();
        this.setData({
          isApplied: true
        });
      } else {
        wx.showToast({
          title: res.message || '申请提交失败',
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
  isAlreadyApplied() {
    if (!this.data.club || !this.data.club.id) return false;
    return this.data.myApplications.some(app => 
      app.clubId === this.data.club.id && app.status !== '已拒绝'
    );
  },

  /**
   * 格式化日期
   */
  formatDate(date) {
    if (!date) return '-';
    const d = new Date(date);
    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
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
    return `${year}-${month}-${day} ${hours}:${minutes}`;
  },

  /**
   * 获取活动状态类型
   */
  getActivityStatusType(status) {
    const statusMap = {
      '待审核': 'info',
      '进行中': 'success',
      '已结束': 'warning',
      '已取消': 'danger'
    };
    return statusMap[status] || 'info';
  },

  /**
   * 获取海报列表
   */
  getPosterList(posters) {
    if (!posters) return [];
    return posters.split(',').filter(url => url && url.trim());
  },

  /**
   * 预览海报
   */
  handlePreviewPoster(e) {
    const posters = e.currentTarget.dataset.posters;
    const posterList = this.getPosterList(posters);
    if (posterList.length === 0) return;
    
    wx.previewImage({
      urls: posterList,
      current: posterList[0]
    });
  },

  /**
   * 返回上一页
   */
  navigateBack() {
    wx.navigateBack();
  }
});

