// pages/clubEstablishment/clubEstablishment.js
var storage = require('../../utils/storage');
var api = require('../../utils/api');
var getStorage = storage.getStorage || storage;
var submitClubEstablishmentApplication = api.submitClubEstablishmentApplication;
var getAllClubCategories = api.getAllClubCategories;
var uploadClubLogo = api.uploadClubLogo;

Page({
  data: {
    userInfo: null,
    form: {
      clubName: '',
      categoryId: null,
      logo: '',
      description: '',
      foundingTime: '',
      presidentPhone: '',
      purpose: '',
      constitution: '',
      founderInfo: '',
      advisorInfo: '',
      activityPlan: ''
    },
    categoryList: [],
    isSubmitting: false,
    logoUploading: false,
    errors: {}
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadCategoryList();
  },

  /**
   * 检查登录状态
   */
  checkLogin() {
    var userInfo = getStorage('userInfo');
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
    var userInfo = getStorage('userInfo');
    if (userInfo) {
      this.setData({ userInfo: userInfo });
    }
  },

  /**
   * 加载板块分类列表
   */
  loadCategoryList() {
    var that = this;
    getAllClubCategories().then(function(res) {
      if (res.success) {
        that.setData({
          categoryList: res.data || []
        });
      } else {
        wx.showToast({
          title: res.message || '加载分类列表失败',
          icon: 'none'
        });
      }
    }).catch(function(err) {
      console.error('加载分类列表失败:', err);
      wx.showToast({
        title: '加载分类列表异常',
        icon: 'none'
      });
    });
  },

  /**
   * 板块名称输入
   */
  onClubNameInput(e) {
    this.setData({
      'form.clubName': e.detail.value
    });
    this.clearError('clubName');
  },

  /**
   * 板块分类选择
   */
  onCategorySelect(e) {
    var categoryId = e.currentTarget.dataset.categoryId;
    if (categoryId) {
      this.setData({
        'form.categoryId': parseInt(categoryId)
      });
      this.clearError('categoryId');
    }
  },

  /**
   * 选择logo图片
   */
  handleChooseLogo() {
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
              wx.showToast({
                title: '文件大小不能超过5MB',
                icon: 'none'
              });
              return;
            }
            
            // 上传logo
            that.uploadLogoFile(tempFilePath);
          },
          fail: function() {
            wx.showToast({
              title: '获取文件信息失败',
              icon: 'none'
            });
          }
        });
      },
      fail: function(err) {
        console.error('选择图片失败:', err);
      }
    });
  },

  /**
   * 上传logo文件
   */
  uploadLogoFile(filePath) {
    var that = this;
    this.setData({ logoUploading: true });

    uploadClubLogo(filePath)
      .then(function(res) {
        that.setData({ logoUploading: false });
        
        if (res.success && res.data) {
          that.setData({
            'form.logo': res.data.logoUrl
          });
          wx.showToast({
            title: 'logo上传成功',
            icon: 'success',
            duration: 1500
          });
        } else {
          wx.showToast({
            title: res.message || 'logo上传失败',
            icon: 'none'
          });
        }
      })
      .catch(function(err) {
        that.setData({ logoUploading: false });
        console.error('上传logo错误:', err);
        wx.showToast({
          title: 'logo上传异常',
          icon: 'none'
        });
      });
  },

  /**
   * 删除logo
   */
  handleRemoveLogo() {
    var that = this;
    wx.showModal({
      title: '提示',
      content: '确定要删除logo吗？',
      success: function(res) {
        if (res.confirm) {
          that.setData({
            'form.logo': ''
          });
        }
      }
    });
  },

  /**
   * 板块简介输入
   */
  onDescriptionInput(e) {
    this.setData({
      'form.description': e.detail.value
    });
    this.clearError('description');
  },

  /**
   * 成立时间选择
   */
  onFoundingTimeChange(e) {
    this.setData({
      'form.foundingTime': e.detail.value
    });
    this.clearError('foundingTime');
  },

  /**
   * 负责人联系电话输入
   */
  onPresidentPhoneInput(e) {
    this.setData({
      'form.presidentPhone': e.detail.value
    });
    this.clearError('presidentPhone');
  },

  /**
   * 板块宗旨输入
   */
  onPurposeInput(e) {
    this.setData({
      'form.purpose': e.detail.value
    });
    this.clearError('purpose');
  },

  /**
   * 板块章程输入
   */
  onConstitutionInput(e) {
    this.setData({
      'form.constitution': e.detail.value
    });
    this.clearError('constitution');
  },

  /**
   * 发起人信息输入
   */
  onFounderInfoInput(e) {
    this.setData({
      'form.founderInfo': e.detail.value
    });
    this.clearError('founderInfo');
  },

  /**
   * 指导老师信息输入
   */
  onAdvisorInfoInput(e) {
    this.setData({
      'form.advisorInfo': e.detail.value
    });
    this.clearError('advisorInfo');
  },

  /**
   * 板块活动计划输入
   */
  onActivityPlanInput(e) {
    this.setData({
      'form.activityPlan': e.detail.value
    });
    this.clearError('activityPlan');
  },

  /**
   * 清除错误信息
   */
  clearError(field) {
    var errors = this.data.errors;
    if (errors[field]) {
      delete errors[field];
      this.setData({ errors: errors });
    }
  },

  /**
   * 表单验证
   */
  validateForm() {
    var form = this.data.form;
    var errors = {};

    if (!form.clubName || form.clubName.trim() === '') {
      errors.clubName = '请输入板块名称';
    }

    if (!form.categoryId) {
      errors.categoryId = '请选择板块分类';
    }

    if (!form.description || form.description.trim() === '') {
      errors.description = '请输入板块简介';
    }

    if (!form.foundingTime || form.foundingTime.trim() === '') {
      errors.foundingTime = '请选择成立时间';
    }

    if (!form.presidentPhone || form.presidentPhone.trim() === '') {
      errors.presidentPhone = '请输入负责人联系电话';
    } else {
      var phonePattern = /^1[3-9]\d{9}$/;
      if (!phonePattern.test(form.presidentPhone)) {
        errors.presidentPhone = '请输入正确的手机号码';
      }
    }

    if (!form.purpose || form.purpose.trim() === '') {
      errors.purpose = '请输入板块宗旨';
    }

    if (!form.constitution || form.constitution.trim() === '') {
      errors.constitution = '请输入板块章程';
    }

    if (!form.founderInfo || form.founderInfo.trim() === '') {
      errors.founderInfo = '请输入发起人信息';
    }

    if (!form.advisorInfo || form.advisorInfo.trim() === '') {
      errors.advisorInfo = '请输入指导老师信息';
    }

    if (!form.activityPlan || form.activityPlan.trim() === '') {
      errors.activityPlan = '请输入板块活动计划';
    }

    var errorKeys = Object.keys(errors);
    if (errorKeys.length > 0) {
      this.setData({ errors: errors });
      var firstError = errors[errorKeys[0]];
      wx.showToast({
        title: firstError,
        icon: 'none'
      });
      return false;
    }

    return true;
  },

  /**
   * 提交申请
   */
  handleSubmit() {
    if (!this.validateForm()) {
      return;
    }

    var userInfo = this.data.userInfo;
    if (!userInfo || !userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    this.setData({ isSubmitting: true });

    var params = {
      studentId: userInfo.userId,
      clubName: this.data.form.clubName,
      categoryId: this.data.form.categoryId,
      logo: this.data.form.logo || '',
      description: this.data.form.description,
      foundingTime: this.data.form.foundingTime,
      presidentPhone: this.data.form.presidentPhone,
      purpose: this.data.form.purpose,
      constitution: this.data.form.constitution,
      founderInfo: this.data.form.founderInfo,
      advisorInfo: this.data.form.advisorInfo,
      activityPlan: this.data.form.activityPlan
    };

    var that = this;
    submitClubEstablishmentApplication(params)
      .then(function(res) {
        that.setData({ isSubmitting: false });
        
        if (res.success) {
          wx.showToast({
            title: '申请提交成功，请等待管理员审核',
            icon: 'success',
            duration: 2000
          });
          
          setTimeout(function() {
            wx.navigateBack();
          }, 2000);
        } else {
          wx.showToast({
            title: res.message || '申请提交失败',
            icon: 'none'
          });
        }
      })
      .catch(function(err) {
        that.setData({ isSubmitting: false });
        console.error('申请提交异常:', err);
        wx.showToast({
          title: '申请提交异常',
          icon: 'none'
        });
      });
  },

  /**
   * 重置表单
   */
  handleReset() {
    var that = this;
    wx.showModal({
      title: '提示',
      content: '确定要重置表单吗？',
      success: function(res) {
        if (res.confirm) {
          that.setData({
            form: {
              clubName: '',
              categoryId: null,
              logo: '',
              description: '',
              foundingTime: '',
              presidentPhone: '',
              purpose: '',
              constitution: '',
              founderInfo: '',
              advisorInfo: '',
              activityPlan: ''
            },
            errors: {}
          });
          wx.showToast({
            title: '表单已重置',
            icon: 'success',
            duration: 1500
          });
        }
      }
    });
  },

  /**
   * 取消
   */
  handleCancel() {
    wx.navigateBack();
  }
});
