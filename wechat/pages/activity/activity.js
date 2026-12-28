// pages/activity/activity.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    searchForm: {
      activityName: '',
      activityType: '',
      clubName: ''
    },
    activities: [],
    pageNumber: 1,
    pageSize: 12,
    total: 0,
    loading: false,
    activityTypes: ['竞赛类', '讲座类', '培训类', '演出类', '体育类', '展示类'],
    defaultPoster: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E活动海报%3C/text%3E%3C/svg%3E'
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadActivityList();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadActivityList();
    wx.stopPullDownRefresh();
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.activities.length < this.data.total && !this.data.loading) {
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
   * 加载活动列表
   */
  loadActivityList() {
    if (!this.data.userInfo || !this.data.userInfo.userId) return;

    this.setData({ loading: true });
    const params = {
      studentId: this.data.userInfo.userId,
      pageNumber: this.data.pageNumber,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.activityName) {
      params.activityName = this.data.searchForm.activityName;
    }
    if (this.data.searchForm.activityType) {
      params.activityType = this.data.searchForm.activityType;
    }
    if (this.data.searchForm.clubName) {
      params.clubName = this.data.searchForm.clubName;
    }

    api.getActivityList(params).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        const activities = (res.data.activities || []).map(activity => {
          return {
            id: activity.id,
            activityName: activity.activityName,
            description: activity.description,
            startTime: activity.startTime,
            location: activity.location,
            status: activity.status,
            activityType: activity.activityType,
            posters: activity.posters,
            clubId: activity.clubId,
            clubName: activity.clubName,
            isParticipant: false,
            formattedStartTime: this.formatDateTime(activity.startTime),
            posterList: this.getPosterList(activity.posters),
            statusType: this.getActivityStatusType(activity.status)
          };
        });
        this.setData({
          activities: activities,
          total: res.data.total || 0
        });
        this.checkParticipants();
      } else {
        wx.showToast({
          title: res.message || '加载失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      console.error('加载活动列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      });
    });
  },

  /**
   * 检查报名状态
   */
  checkParticipants() {
    if (!this.data.userInfo || !this.data.userInfo.userId) return;
    const activities = this.data.activities;
    for (let i = 0; i < activities.length; i++) {
      const activity = activities[i];
      api.checkActivityParticipant(activity.id, this.data.userInfo.userId).then(res => {
        if (res.success) {
          activities[i].isParticipant = res.data.isParticipant || false;
          this.setData({ activities: activities });
        }
      }).catch(err => {
        console.error('检查报名状态失败:', err);
      });
    }
  },

  /**
   * 加载更多
   */
  loadMore() {
    if (this.data.activities.length >= this.data.total) {
      return;
    }
    const nextPage = this.data.pageNumber + 1;
    this.setData({ pageNumber: nextPage, loading: true });
    
    const params = {
      studentId: this.data.userInfo.userId,
      pageNumber: nextPage,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.activityName) {
      params.activityName = this.data.searchForm.activityName;
    }
    if (this.data.searchForm.activityType) {
      params.activityType = this.data.searchForm.activityType;
    }
    if (this.data.searchForm.clubName) {
      params.clubName = this.data.searchForm.clubName;
    }

    api.getActivityList(params).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        const newActivities = (res.data.activities || []).map(activity => {
          return {
            id: activity.id,
            activityName: activity.activityName,
            description: activity.description,
            startTime: activity.startTime,
            location: activity.location,
            status: activity.status,
            activityType: activity.activityType,
            posters: activity.posters,
            clubId: activity.clubId,
            clubName: activity.clubName,
            isParticipant: false,
            formattedStartTime: this.formatDateTime(activity.startTime),
            posterList: this.getPosterList(activity.posters),
            statusType: this.getActivityStatusType(activity.status)
          };
        });
        const currentActivities = this.data.activities || [];
        this.setData({
          activities: currentActivities.concat(newActivities),
          total: res.data.total || 0
        });
        this.checkParticipants();
      }
    }).catch(err => {
      console.error('加载更多失败:', err);
      this.setData({ loading: false });
    });
  },

  /**
   * 搜索输入
   */
  onSearchInput(e) {
    const field = e.currentTarget.dataset.field;
    const searchForm = this.data.searchForm;
    if (field === 'activityName') {
      searchForm.activityName = e.detail.value;
    } else if (field === 'clubName') {
      searchForm.clubName = e.detail.value;
    }
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 活动类型选择
   */
  onActivityTypeSelect(e) {
    const activityType = e.currentTarget.dataset.activityType;
    const searchForm = this.data.searchForm;
    if (activityType === '') {
      searchForm.activityType = '';
    } else {
      searchForm.activityType = activityType;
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
      activities: []
    });
    this.loadActivityList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        activityName: '',
        activityType: '',
        clubName: ''
      },
      pageNumber: 1,
      activities: []
    });
    this.loadActivityList();
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    const activity = e.currentTarget.dataset.activity;
    wx.navigateTo({
      url: '/pages/activityDetail/activityDetail?activityId=' + activity.id
    });
  },

  /**
   * 报名参加
   */
  handleApply(e) {
    const activity = e.currentTarget.dataset.activity;
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    if (activity.isParticipant) {
      wx.showToast({
        title: '您已报名此活动',
        icon: 'none'
      });
      return;
    }

    var that = this;
    wx.showModal({
      title: '提示',
      content: '确定要报名参加此活动吗？',
      success: function(res) {
        if (res.confirm) {
          that.submitApplication(activity.id);
        }
      }
    });
  },

  /**
   * 提交报名
   */
  submitApplication(activityId) {
    wx.showLoading({
      title: '提交中...'
    });

    api.applyForActivity(activityId, this.data.userInfo.userId).then(res => {
      wx.hideLoading();
      if (res.success) {
        wx.showToast({
          title: '报名成功',
          icon: 'success'
        });
        this.loadActivityList();
      } else {
        wx.showToast({
          title: res.message || '报名失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      wx.hideLoading();
      console.error('报名提交异常:', err);
      wx.showToast({
        title: '报名提交异常',
        icon: 'none'
      });
    });
  },

  /**
   * 预览海报
   */
  handlePreviewPoster(e) {
    const posters = e.currentTarget.dataset.posters;
    const posterList = this.getPosterList(posters);
    if (posterList.length === 0) {
      return;
    }
    wx.previewImage({
      urls: posterList,
      current: posterList[0]
    });
  },

  /**
   * 获取海报列表
   */
  getPosterList(posters) {
    if (!posters) return [];
    return posters.split(',').filter(function(url) {
      return url && url.trim();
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
   * 获取活动状态类型
   */
  getActivityStatusType(status) {
    const statusMap = {
      '待审核': 'info',
      '已通过': 'success',
      '进行中': 'success',
      '已结束': 'warning',
      '已取消': 'danger',
      '已拒绝': 'danger'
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
