// pages/register/register.js
const { register } = require('../../utils/api');

Page({
  data: {
    registerForm: {
      username: '',
      password: '',
      confirmPassword: ''
    },
    isLoading: false,
    errorMessage: ''
  },

  onLoad() {
    // 检查是否已登录
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo && userInfo.userId) {
      // 已登录，直接跳转到首页
      wx.redirectTo({
        url: '/pages/index/index'
      });
    }
  },

  /**
   * 用户名输入处理
   */
  handleUsernameInput(e) {
    this.setData({
      'registerForm.username': e.detail.value
    });
  },

  /**
   * 密码输入处理
   */
  handlePasswordInput(e) {
    this.setData({
      'registerForm.password': e.detail.value
    });
  },

  /**
   * 确认密码输入处理
   */
  handleConfirmPasswordInput(e) {
    this.setData({
      'registerForm.confirmPassword': e.detail.value
    });
  },

  /**
   * 处理注册
   */
  handleRegister(e) {
    const { username, password, confirmPassword } = this.data.registerForm;

    // 表单验证
    if (!username || !password || !confirmPassword) {
      this.setData({ errorMessage: '请填写所有字段' });
      setTimeout(() => {
        this.setData({ errorMessage: '' });
      }, 3000);
      return;
    }

    if (username.length < 3) {
      this.setData({ errorMessage: '用户名至少3个字符' });
      setTimeout(() => {
        this.setData({ errorMessage: '' });
      }, 3000);
      return;
    }

    if (password.length < 6) {
      this.setData({ errorMessage: '密码至少6个字符' });
      setTimeout(() => {
        this.setData({ errorMessage: '' });
      }, 3000);
      return;
    }

    if (password !== confirmPassword) {
      this.setData({ errorMessage: '两次输入的密码不一致' });
      setTimeout(() => {
        this.setData({ errorMessage: '' });
      }, 3000);
      return;
    }

    // 发送注册请求
    this.setData({ isLoading: true });
    
    register(username, password)
      .then(res => {
        this.setData({ isLoading: false });
        
        if (res.success && res.data) {
          // 显示成功提示
          wx.showToast({
            title: '注册成功，请登录',
            icon: 'success',
            duration: 1500
          });

          // 延迟跳转到登录页
          setTimeout(() => {
            wx.redirectTo({
              url: '/pages/login/login'
            });
          }, 500);
        } else {
          this.setData({ errorMessage: res.message || '注册失败' });
          setTimeout(() => {
            this.setData({ errorMessage: '' });
          }, 3000);
        }
      })
      .catch(err => {
        this.setData({ isLoading: false });
        console.error('注册错误:', err);
        this.setData({ errorMessage: '网络错误，请检查连接' });
        setTimeout(() => {
          this.setData({ errorMessage: '' });
        }, 3000);
      });
  },

  /**
   * 跳转到登录页面
   */
  goToLogin() {
    wx.navigateTo({
      url: '/pages/login/login'
    });
  }
});

