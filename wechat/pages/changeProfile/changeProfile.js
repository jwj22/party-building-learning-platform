// pages/changeProfile/changeProfile.js
const { getStorage } = require('../../utils/storage');
const { getUserProfile, updateUserProfile, uploadAvatar } = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    profileForm: {
      realName: '',
      studentId: '',
      className: '',
      major: '',
      phone: '',
      email: '',
      avatar: '',
      bio: ''
    },
    originalForm: {},
    isLoading: false,
    errorMessage: '',
    bioLength: 0,
    avatarFile: null
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadProfileData();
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
   * 加载用户信息
   */
  loadUserInfo() {
    const userInfo = getStorage('userInfo');
    if (userInfo) {
      this.setData({
        userInfo: userInfo
      });
    }
  },

  /**
   * 加载个人信息数据
   */
  loadProfileData() {
    const userInfo = this.data.userInfo;
    if (!userInfo || !userInfo.userId) {
      this.setData({ errorMessage: '用户信息不存在' });
      return;
    }

    wx.showLoading({
      title: '加载中...',
      mask: true
    });

    getUserProfile(userInfo.userId)
      .then(function(res) {
        wx.hideLoading();
        
        if (res.success && res.data) {
          var data = res.data;
          var profileForm = {
            realName: data.realName || '',
            studentId: data.studentId || '',
            className: data.className || '',
            major: data.major || '',
            phone: data.phone || '',
            email: data.email || '',
            avatar: data.avatar || '',
            bio: data.bio || ''
          };
          
          this.setData({
            profileForm: profileForm,
            originalForm: JSON.parse(JSON.stringify(profileForm)),
            bioLength: (data.bio || '').length
          });
        } else {
          this.setData({ errorMessage: res.message || '获取个人信息失败' });
          setTimeout(function() {
            this.setData({ errorMessage: '' });
          }.bind(this), 3000);
        }
      }.bind(this))
      .catch(function(err) {
        wx.hideLoading();
        console.error('获取个人信息错误:', err);
        this.setData({ errorMessage: '获取个人信息出错' });
        setTimeout(function() {
          this.setData({ errorMessage: '' });
        }.bind(this), 3000);
      }.bind(this));
  },

  /**
   * 选择头像
   */
  handleChooseAvatar() {
    var that = this;
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: function(res) {
        var tempFilePath = res.tempFilePaths[0];
        
        // 检查文件大小（5MB）
        wx.getFileInfo({
          filePath: tempFilePath,
          success: function(fileInfo) {
            if (fileInfo.size > 5 * 1024 * 1024) {
              that.setData({ errorMessage: '文件大小不能超过5MB' });
              setTimeout(function() {
                that.setData({ errorMessage: '' });
              }, 3000);
              return;
            }
            
            // 上传头像
            that.uploadAvatarFile(tempFilePath);
          },
          fail: function() {
            that.setData({ errorMessage: '获取文件信息失败' });
            setTimeout(function() {
              that.setData({ errorMessage: '' });
            }, 3000);
          }
        });
      },
      fail: function(err) {
        console.error('选择图片失败:', err);
      }
    });
  },

  /**
   * 上传头像文件
   */
  uploadAvatarFile(filePath) {
    var userInfo = this.data.userInfo;
    if (!userInfo || !userInfo.userId) {
      this.setData({ errorMessage: '用户信息不存在' });
      return;
    }

    wx.showLoading({
      title: '上传中...',
      mask: true
    });

    uploadAvatar(userInfo.userId, filePath)
      .then(function(res) {
        wx.hideLoading();
        
        if (res.success && res.data) {
          this.setData({
            'profileForm.avatar': res.data.avatarUrl,
            avatarFile: null
          });
          wx.showToast({
            title: '头像上传成功',
            icon: 'success',
            duration: 1500
          });
        } else {
          this.setData({ errorMessage: res.message || '头像上传失败' });
          setTimeout(function() {
            this.setData({ errorMessage: '' });
          }.bind(this), 3000);
        }
      }.bind(this))
      .catch(function(err) {
        wx.hideLoading();
        console.error('上传头像错误:', err);
        this.setData({ errorMessage: '头像上传出错' });
        setTimeout(function() {
          this.setData({ errorMessage: '' });
        }.bind(this), 3000);
      }.bind(this));
  },

  /**
   * 删除头像
   */
  handleRemoveAvatar() {
    var that = this;
    wx.showModal({
      title: '提示',
      content: '确定要删除头像吗？',
      success: function(res) {
        if (res.confirm) {
          that.setData({
            'profileForm.avatar': '',
            avatarFile: null
          });
          wx.showToast({
            title: '头像已删除',
            icon: 'success',
            duration: 1500
          });
        }
      }
    });
  },

  /**
   * 姓名输入处理
   */
  handleRealNameInput(e) {
    this.setData({
      'profileForm.realName': e.detail.value
    });
  },

  /**
   * 学号输入处理
   */
  handleStudentIdInput(e) {
    this.setData({
      'profileForm.studentId': e.detail.value
    });
  },

  /**
   * 班级输入处理
   */
  handleClassNameInput(e) {
    this.setData({
      'profileForm.className': e.detail.value
    });
  },

  /**
   * 专业输入处理
   */
  handleMajorInput(e) {
    this.setData({
      'profileForm.major': e.detail.value
    });
  },

  /**
   * 电话输入处理
   */
  handlePhoneInput(e) {
    this.setData({
      'profileForm.phone': e.detail.value
    });
  },

  /**
   * 邮箱输入处理
   */
  handleEmailInput(e) {
    this.setData({
      'profileForm.email': e.detail.value
    });
  },

  /**
   * 个人介绍输入处理
   */
  handleBioInput(e) {
    var value = e.detail.value;
    this.setData({
      'profileForm.bio': value,
      bioLength: value.length
    });
  },

  /**
   * 处理提交
   */
  handleSubmit(e) {
    var userInfo = this.data.userInfo;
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

    updateUserProfile(userInfo.userId, this.data.profileForm)
      .then(function(res) {
        this.setData({ isLoading: false });
        
        if (res.success) {
          this.setData({
            originalForm: JSON.parse(JSON.stringify(this.data.profileForm))
          });
          
          wx.showToast({
            title: '个人信息更新成功',
            icon: 'success',
            duration: 1500
          });

          setTimeout(function() {
            wx.navigateBack();
          }, 1500);
        } else {
          this.setData({ errorMessage: res.message || '更新失败' });
          setTimeout(function() {
            this.setData({ errorMessage: '' });
          }.bind(this), 3000);
        }
      }.bind(this))
      .catch(function(err) {
        this.setData({ isLoading: false });
        console.error('更新个人信息错误:', err);
        this.setData({ errorMessage: '更新出错' });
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
      profileForm: JSON.parse(JSON.stringify(this.data.originalForm)),
      bioLength: (this.data.originalForm.bio || '').length,
      errorMessage: ''
    });
    wx.showToast({
      title: '已重置为上次保存的内容',
      icon: 'none',
      duration: 1500
    });
  }
});

