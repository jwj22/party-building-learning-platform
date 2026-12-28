// pages/changePassword/changePassword.js
const { getStorage } = require('../../utils/storage');
const { changePassword } = require('../../utils/api');

Page({
  data: {
    formData: {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    },
    isLoading: false,
    errorMessage: ''
  },

  onLoad() {
    this.checkLogin();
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
    }
  },

  /**
   * 原密码输入处理
   */
  handleOldPasswordInput(e) {
    this.setData({
      'formData.oldPassword': e.detail.value
    });
  },

  /**
   * 新密码输入处理
   */
  handleNewPasswordInput(e) {
    this.setData({
      'formData.newPassword': e.detail.value
    });
  },

  /**
   * 确认密码输入处理
   */
  handleConfirmPasswordInput(e) {
    this.setData({
      'formData.confirmPassword': e.detail.value
    });
  },

  /**
   * 表单验证
   */
  validateForm() {
    const { oldPassword, newPassword, confirmPassword } = this.data.formData;

    if (!oldPassword) {
      this.setData({ errorMessage: '请输入原密码' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
      }.bind(this), 3000);
      return false;
    }

    if (!newPassword) {
      this.setData({ errorMessage: '请输入新密码' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
      }.bind(this), 3000);
      return false;
    }

    if (newPassword.length < 6) {
      this.setData({ errorMessage: '密码长度不少于6位' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
      }.bind(this), 3000);
      return false;
    }

    if (!confirmPassword) {
      this.setData({ errorMessage: '请确认新密码' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
      }.bind(this), 3000);
      return false;
    }

    if (newPassword !== confirmPassword) {
      this.setData({ errorMessage: '两次输入密码不一致' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
      }.bind(this), 3000);
      return false;
    }

    if (oldPassword === newPassword) {
      this.setData({ errorMessage: '新密码不能与原密码相同' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
      }.bind(this), 3000);
      return false;
    }

    return true;
  },

  /**
   * 处理提交
   */
  handleSubmit(e) {
    if (!this.validateForm()) {
      return;
    }

    const userInfo = getStorage('userInfo');
    if (!userInfo || !userInfo.userId) {
      this.setData({ errorMessage: '用户信息不存在，请重新登录' });
      setTimeout(function() {
        this.setData({ errorMessage: '' });
        wx.reLaunch({
          url: '/pages/login/login'
        });
      }.bind(this), 2000);
      return;
    }

    this.setData({ isLoading: true });

    changePassword(userInfo.userId, this.data.formData.oldPassword, this.data.formData.newPassword)
      .then(function(res) {
        this.setData({ isLoading: false });
        
        if (res.success) {
          wx.showToast({
            title: '密码修改成功',
            icon: 'success',
            duration: 1500
          });

          setTimeout(function() {
            this.handleReset();
            wx.navigateBack();
          }.bind(this), 1500);
        } else {
          this.setData({ errorMessage: res.message || '密码修改失败' });
          setTimeout(function() {
            this.setData({ errorMessage: '' });
          }.bind(this), 3000);
        }
      }.bind(this))
      .catch(function(err) {
        this.setData({ isLoading: false });
        console.error('修改密码错误:', err);
        this.setData({ errorMessage: '网络错误，请检查连接' });
        setTimeout(function() {
          this.setData({ errorMessage: '' });
        }.bind(this), 3000);
      }.bind(this));
  },

  /**
   * 重置表单
   */
  handleReset() {
    this.setData({
      formData: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      errorMessage: ''
    });
  }
});

