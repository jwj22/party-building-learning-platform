// pages/activityDetail/activityDetail.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    activityId: null,
    userInfo: null,
    activity: {},
    loading: true,
    isParticipant: false,
    participantCount: null,
    defaultPoster: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E活动海报%3C/text%3E%3C/svg%3E'
  },

  onLoad(options) {
    this.checkLogin();
    const activityId = options.activityId;
    if (!activityId) {
      wx.showToast({
        title: '无效的活动ID',
        icon: 'none'
      });
      setTimeout(function() {
        wx.navigateBack();
      }, 1500);
      return;
    }
    this.setData({ activityId: activityId });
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
   * 加载活动详情数据
   */
  loadData() {
    if (!this.data.activityId) return;

    this.setData({ loading: true });
    api.getActivityDetail(this.data.activityId).then(function(res) {
      this.setData({ loading: false });
      if (res.success) {
        const activity = res.data || {};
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
        
        this.setData({
          activity: formattedActivity
        });
        this.checkParticipant();
        this.loadParticipantCount();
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
   * 检查报名状态
   */
  checkParticipant() {
    if (!this.data.userInfo || !this.data.userInfo.userId || !this.data.activity.id) return;
    
    api.checkActivityParticipant(this.data.activity.id, this.data.userInfo.userId).then(function(res) {
      if (res.success) {
        this.setData({
          isParticipant: res.data.isParticipant || false
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('检查报名状态失败:', err);
    }.bind(this));
  },

  /**
   * 加载报名人数
   */
  loadParticipantCount() {
    if (!this.data.activity.id) return;
    
    api.getActivityParticipantCount(this.data.activity.id).then(function(res) {
      if (res.success) {
        this.setData({
          participantCount: res.data.count || 0
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('获取报名人数失败:', err);
    }.bind(this));
  },

  /**
   * 报名参加
   */
  handleApply() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    if (this.data.isParticipant) {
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
          that.submitApplication();
        }
      }
    });
  },

  /**
   * 提交报名
   */
  submitApplication() {
    wx.showLoading({
      title: '提交中...'
    });

    var that = this;
    api.applyForActivity(this.data.activity.id, this.data.userInfo.userId).then(function(res) {
      wx.hideLoading();
      if (res.success) {
        wx.showToast({
          title: '报名成功',
          icon: 'success'
        });
        that.setData({
          isParticipant: true
        });
        that.loadParticipantCount();
      } else {
        wx.showToast({
          title: res.message || '报名失败',
          icon: 'none'
        });
      }
    }).catch(function(err) {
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
    if (posterList.length === 0) return;
    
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
   * 返回上一页
   */
  navigateBack() {
    wx.navigateBack();
  }
});

