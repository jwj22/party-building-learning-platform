// pages/mine/mine.js
const { getStorage, removeStorage } = require('../../utils/storage');

Page({
  data: {
    userInfo: null
  },

  onLoad() {
    this.loadUserInfo();
  },

  onShow() {
    this.loadUserInfo();
  },

  /**
   * 加载用户信息
   */
  loadUserInfo() {
    const userInfo = getStorage('userInfo');
    if (!userInfo) {
      // 未登录，跳转到登录页
      wx.reLaunch({
        url: '/pages/login/login'
      });
      return;
    }
    this.setData({ userInfo: userInfo });
  },

  /**
   * 跳转到修改密码页面
   */
  navigateToChangePassword() {
    wx.navigateTo({
      url: '/pages/changePassword/changePassword'
    });
  },

  /**
   * 跳转到修改个人信息页面
   */
  navigateToChangeProfile() {
    wx.navigateTo({
      url: '/pages/changeProfile/changeProfile'
    });
  },

  /**
   * 跳转到板块一览页面
   */
  navigateToClubList() {
    wx.switchTab({
      url: '/pages/club/club'
    });
  },

  /**
   * 跳转到入团申请页面
   */
  navigateToClubApplication() {
    wx.navigateTo({
      url: '/pages/clubApplication/clubApplication'
    });
  },

  /**
   * 跳转到我的板块页面
   */
  navigateToMyClubs() {
    wx.navigateTo({
      url: '/pages/myClubs/myClubs'
    });
  },

  /**
   * 跳转到板块成立申请页面
   */
  navigateToClubEstablishment() {
    wx.navigateTo({
      url: '/pages/clubEstablishment/clubEstablishment'
    });
  },

  /**
   * 跳转到活动一览页面
   */
  navigateToActivityList() {
    wx.switchTab({
      url: '/pages/activity/activity'
    });
  },

  /**
   * 跳转到板块论坛页面
   */
  navigateToForum() {
    wx.navigateTo({
      url: '/pages/forum/forum'
    });
  },

  /**
   * 跳转到板块资讯页面
   */
  navigateToNews() {
    wx.navigateTo({
      url: '/pages/news/news'
    });
  },

  /**
   * 跳转到公告列表页面
   */
  navigateToAnnouncement() {
    wx.navigateTo({
      url: '/pages/announcement/announcement'
    });
  },

  /**
   * 跳转到我的评论页面
   */
  navigateToMyReplies() {
    wx.navigateTo({
      url: '/pages/myReplies/myReplies'
    });
  },

  /**
   * 安全退出
   */
  handleLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          // 清除用户信息
          removeStorage('userInfo');
          // 跳转到登录页
          wx.reLaunch({
            url: '/pages/login/login'
          });
          // 显示退出成功提示
          wx.showToast({
            title: '已退出登录',
            icon: 'success',
            duration: 1500
          });
        }
      }
    });
  }
});

