// pages/forum/forum.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    myClubs: [],
    selectedClubId: null,
    searchForm: {
      title: '',
      studentName: ''
    },
    posts: [],
    pageNumber: 1,
    pageSize: 10,
    total: 0,
    loading: false,
    publishDialogVisible: false,
    publishForm: {
      title: '',
      content: '',
      imageList: [],
      videoList: []
    },
    publishLoading: false
  },

  onLoad() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadMyClubs();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadPostList();
    wx.stopPullDownRefresh();
  },

  /**
   * 上拉加载更多
   */
  onReachBottom() {
    if (this.data.posts.length < this.data.total && !this.data.loading) {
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
   * 加载我的板块列表
   */
  loadMyClubs() {
    if (!this.data.userInfo || !this.data.userInfo.userId) return;

    api.getMyClubs(this.data.userInfo.userId).then(res => {
      if (res.success) {
        var myClubs = res.data || [];
        this.setData({
          myClubs: myClubs
        });
        if (myClubs.length > 0 && !this.data.selectedClubId) {
          this.setData({
            selectedClubId: myClubs[0].id
          });
          this.loadPostList();
        }
      } else {
        wx.showToast({
          title: res.message || '加载板块列表失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      console.error('加载板块列表失败:', err);
      wx.showToast({
        title: '加载板块列表异常',
        icon: 'none'
      });
    });
  },

  /**
   * 板块选择
   */
  handleClubTagClick(e) {
    var clubId = e.currentTarget.dataset.clubId;
    this.setData({
      selectedClubId: clubId,
      pageNumber: 1,
      posts: []
    });
    this.loadPostList();
  },

  /**
   * 加载帖子列表
   */
  loadPostList() {
    if (!this.data.selectedClubId || !this.data.userInfo || !this.data.userInfo.userId) return;

    this.setData({ loading: true });
    var params = {
      clubId: this.data.selectedClubId,
      studentId: this.data.userInfo.userId,
      pageNumber: this.data.pageNumber,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.title) {
      params.title = this.data.searchForm.title;
    }
    if (this.data.searchForm.studentName) {
      params.studentName = this.data.searchForm.studentName;
    }

    api.getForumPostList(params).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        var posts = (res.data.posts || []).map(function(post) {
          return {
            id: post.id,
            title: post.title,
            content: post.content,
            studentName: post.studentName,
            createTime: post.createTime,
            viewCount: post.viewCount,
            replyCount: post.replyCount,
            likeCount: post.likeCount,
            isLiked: post.isLiked,
            isFavorited: post.isFavorited,
            isTop: post.isTop,
            isEssence: post.isEssence,
            images: post.images,
            video: post.video,
            formattedCreateTime: this.formatDateTime(post.createTime),
            imageList: this.getPostImages(post.images)
          };
        }.bind(this));
        this.setData({
          posts: posts,
          total: res.data.total || 0
        });
      } else {
        wx.showToast({
          title: res.message || '加载帖子列表失败',
          icon: 'none'
        });
      }
    }).catch(err => {
      console.error('加载帖子列表失败:', err);
      this.setData({ loading: false });
      wx.showToast({
        title: '加载帖子列表异常',
        icon: 'none'
      });
    });
  },

  /**
   * 加载更多
   */
  loadMore() {
    if (this.data.posts.length >= this.data.total) {
      return;
    }
    var nextPage = this.data.pageNumber + 1;
    this.setData({
      pageNumber: nextPage,
      loading: true
    });

    var params = {
      clubId: this.data.selectedClubId,
      studentId: this.data.userInfo.userId,
      pageNumber: nextPage,
      pageSize: this.data.pageSize
    };
    if (this.data.searchForm.title) {
      params.title = this.data.searchForm.title;
    }
    if (this.data.searchForm.studentName) {
      params.studentName = this.data.searchForm.studentName;
    }

    api.getForumPostList(params).then(res => {
      this.setData({ loading: false });
      if (res.success) {
        var newPosts = (res.data.posts || []).map(function(post) {
          return {
            id: post.id,
            title: post.title,
            content: post.content,
            studentName: post.studentName,
            createTime: post.createTime,
            viewCount: post.viewCount,
            replyCount: post.replyCount,
            likeCount: post.likeCount,
            isLiked: post.isLiked,
            isFavorited: post.isFavorited,
            isTop: post.isTop,
            isEssence: post.isEssence,
            images: post.images,
            video: post.video,
            formattedCreateTime: this.formatDateTime(post.createTime),
            imageList: this.getPostImages(post.images)
          };
        }.bind(this));
        var currentPosts = this.data.posts || [];
        this.setData({
          posts: currentPosts.concat(newPosts),
          total: res.data.total || 0
        });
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
    var field = e.currentTarget.dataset.field;
    var searchForm = this.data.searchForm;
    if (field === 'title') {
      searchForm.title = e.detail.value;
    } else if (field === 'studentName') {
      searchForm.studentName = e.detail.value;
    }
    this.setData({
      searchForm: searchForm
    });
  },

  /**
   * 搜索
   */
  handleSearch() {
    this.setData({
      pageNumber: 1,
      posts: []
    });
    this.loadPostList();
  },

  /**
   * 重置
   */
  handleReset() {
    this.setData({
      searchForm: {
        title: '',
        studentName: ''
      },
      pageNumber: 1,
      posts: []
    });
    this.loadPostList();
  },

  /**
   * 查看详情
   */
  handleViewDetail(e) {
    var post = e.currentTarget.dataset.post;
    wx.navigateTo({
      url: '/pages/forumDetail/forumDetail?postId=' + post.id
    });
  },

  /**
   * 发布帖子
   */
  handlePublish() {
    if (!this.data.selectedClubId) {
      wx.showToast({
        title: '请先选择板块',
        icon: 'none'
      });
      return;
    }
    this.setData({
      publishDialogVisible: true,
      publishForm: {
        title: '',
        content: '',
        imageList: [],
        videoList: []
      }
    });
  },

  /**
   * 关闭发布对话框
   */
  handleClosePublishDialog() {
    this.setData({
      publishDialogVisible: false
    });
  },

  /**
   * 发布标题输入
   */
  onPublishTitleInput(e) {
    this.setData({
      'publishForm.title': e.detail.value
    });
  },

  /**
   * 发布内容输入
   */
  onPublishContentInput(e) {
    this.setData({
      'publishForm.content': e.detail.value
    });
  },

  /**
   * 选择图片
   */
  handleChooseImage() {
    var that = this;
    wx.chooseImage({
      count: 5 - this.data.publishForm.imageList.length,
      sizeType: ['original', 'compressed'],
      sourceType: ['album', 'camera'],
      success: function(res) {
        var tempFilePaths = res.tempFilePaths;
        var imageList = that.data.publishForm.imageList || [];
        imageList = imageList.concat(tempFilePaths);
        if (imageList.length > 5) {
          imageList = imageList.slice(0, 5);
          wx.showToast({
            title: '最多只能上传5张图片',
            icon: 'none'
          });
        }
        that.setData({
          'publishForm.imageList': imageList
        });
      }
    });
  },

  /**
   * 删除图片
   */
  handleDeleteImage(e) {
    var index = e.currentTarget.dataset.index;
    var imageList = this.data.publishForm.imageList || [];
    imageList.splice(index, 1);
    this.setData({
      'publishForm.imageList': imageList
    });
  },

  /**
   * 选择视频
   */
  handleChooseVideo() {
    var that = this;
    wx.chooseVideo({
      sourceType: ['album', 'camera'],
      maxDuration: 60,
      camera: 'back',
      success: function(res) {
        that.setData({
          'publishForm.videoList': [res.tempFilePath]
        });
      }
    });
  },

  /**
   * 删除视频
   */
  handleDeleteVideo() {
    this.setData({
      'publishForm.videoList': []
    });
  },

  /**
   * 提交发布
   */
  handlePublishSubmit() {
    var publishForm = this.data.publishForm;
    if (!publishForm.title || !publishForm.title.trim()) {
      wx.showToast({
        title: '请输入帖子标题',
        icon: 'none'
      });
      return;
    }
    if (!publishForm.content || !publishForm.content.trim()) {
      wx.showToast({
        title: '请输入帖子内容',
        icon: 'none'
      });
      return;
    }
    if (publishForm.title.length > 200) {
      wx.showToast({
        title: '标题长度不能超过200个字符',
        icon: 'none'
      });
      return;
    }
    if (publishForm.content.length > 5000) {
      wx.showToast({
        title: '内容长度不能超过5000个字符',
        icon: 'none'
      });
      return;
    }

    this.setData({ publishLoading: true });
    var that = this;
    this.uploadImagesAndVideo().then(function(result) {
      var images = result.images.length > 0 ? result.images.join(',') : null;
      var video = result.video || null;
      return api.publishForumPost(
        that.data.selectedClubId,
        that.data.userInfo.userId,
        publishForm.title,
        publishForm.content,
        images,
        video
      );
    }).then(function(res) {
      that.setData({ publishLoading: false });
      if (res.success) {
        wx.showToast({
          title: '发布成功',
          icon: 'success'
        });
        that.setData({
          publishDialogVisible: false,
          publishForm: {
            title: '',
            content: '',
            imageList: [],
            videoList: []
          }
        });
        that.loadPostList();
      } else {
        wx.showToast({
          title: res.message || '发布失败',
          icon: 'none'
        });
      }
    }).catch(function(err) {
      console.error('发布异常:', err);
      that.setData({ publishLoading: false });
      wx.showToast({
        title: err.message || '发布异常',
        icon: 'none'
      });
    });
  },

  /**
   * 上传图片和视频
   */
  uploadImagesAndVideo() {
    var that = this;
    return new Promise(function(resolve, reject) {
      var imageList = that.data.publishForm.imageList || [];
      var videoList = that.data.publishForm.videoList || [];
      var uploadedImages = [];
      var uploadedVideo = null;
      var uploadCount = 0;
      var totalCount = imageList.length + (videoList.length > 0 ? 1 : 0);

      if (totalCount === 0) {
        resolve({
          images: uploadedImages,
          video: uploadedVideo
        });
        return;
      }

      function checkComplete() {
        uploadCount++;
        if (uploadCount >= totalCount) {
          resolve({
            images: uploadedImages,
            video: uploadedVideo
          });
        }
      }

      // 上传图片
      for (var i = 0; i < imageList.length; i++) {
        (function(index) {
          api.uploadForumImage(imageList[index]).then(function(res) {
            if (res.success) {
              uploadedImages.push(res.data.imageUrl);
            } else {
              reject(new Error(res.message || '图片上传失败'));
              return;
            }
            checkComplete();
          }).catch(function(err) {
            reject(err);
          });
        })(i);
      }

      // 上传视频
      if (videoList.length > 0) {
        api.uploadForumVideo(videoList[0]).then(function(res) {
          if (res.success) {
            uploadedVideo = res.data.videoUrl;
          } else {
            reject(new Error(res.message || '视频上传失败'));
            return;
          }
          checkComplete();
        }).catch(function(err) {
          reject(err);
        });
      }
    });
  },

  /**
   * 点赞
   */
  handleLike(e) {
    var post = e.currentTarget.dataset.post;
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    api.toggleForumPostLike(post.id, this.data.userInfo.userId).then(function(res) {
      if (res.success) {
        post.isLiked = res.data.isLiked;
        this.loadPostList();
      } else {
        wx.showToast({
          title: res.message || '操作失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('操作异常:', err);
      wx.showToast({
        title: '操作异常',
        icon: 'none'
      });
    });
  },

  /**
   * 收藏
   */
  handleFavorite(e) {
    var post = e.currentTarget.dataset.post;
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      return;
    }

    api.toggleForumPostFavorite(post.id, this.data.userInfo.userId).then(function(res) {
      if (res.success) {
        post.isFavorited = res.data.isFavorited;
        wx.showToast({
          title: res.message || '操作成功',
          icon: 'success'
        });
      } else {
        wx.showToast({
          title: res.message || '操作失败',
          icon: 'none'
        });
      }
    }.bind(this)).catch(function(err) {
      console.error('操作异常:', err);
      wx.showToast({
        title: '操作异常',
        icon: 'none'
      });
    });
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
  },

  /**
   * 获取帖子图片列表
   */
  getPostImages(images) {
    if (!images || !images.trim()) {
      return [];
    }
    return images.split(',').filter(function(url) {
      return url && url.trim();
    });
  }
});
