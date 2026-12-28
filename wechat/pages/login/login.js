// pages/login/login.js
const { login } = require('../../utils/api');

Page({
  data: {
    loginForm: {
      username: '',
      password: ''
    },
    isLoading: false,
    errorMessage: ''
  },

  onLoad() {
    // 检查是否已登录
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo && userInfo.userId) {
      // 已登录，直接跳转到首页
      wx.switchTab({
        url: '/pages/index/index'
      });
    }
  },

  /**
   * 用户名输入处理
   */
  handleUsernameInput(e) {
    this.setData({
      'loginForm.username': e.detail.value
    });
  },

  /**
   * 密码输入处理
   */
  handlePasswordInput(e) {
    this.setData({
      'loginForm.password': e.detail.value
    });
  },

  /**
   * 处理登录
   */
  handleLogin(e) {
    const { username, password } = this.data.loginForm;

    // 表单验证
    if (!username || !password) {
      this.setData({ errorMessage: '请填写用户名和密码' });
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

    // 发送登录请求
    this.setData({ isLoading: true });
    
    login(username, password)
      .then(res => {
        
        this.setData({ isLoading: false });
        
        if (res.success && res.data) {
          // 保存用户信息
          wx.setStorageSync('userInfo', res.data);
          if (res.data.token) {
            wx.setStorageSync('token', res.data.token);  // 存储 token
        }
          // 显示成功提示
          wx.showToast({
            title: '登录成功',
            icon: 'success',
            duration: 1500
          });

          // 延迟跳转到首页（TabBar页面使用switchTab）
          setTimeout(() => {
            wx.switchTab({
              url: '/pages/index/index'
            });
          }, 500);
        } else {
          this.setData({ errorMessage: res.message || '登录失败' });
          setTimeout(() => {
            this.setData({ errorMessage: '' });
          }, 3000);
        }
      })
      .catch(err => {
        this.setData({ isLoading: false });
        console.error('登录错误:', err);
        this.setData({ errorMessage: '网络错误，请检查连接' });
        setTimeout(() => {
          this.setData({ errorMessage: '' });
        }, 3000);
      });
  },

  /**
   * 跳转到注册页面
   */
  goToRegister() {
    wx.navigateTo({
      url: '/pages/register/register'
    });
  }
});

