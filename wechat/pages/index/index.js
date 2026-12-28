// pages/index/index.js
const { getStorage } = require('../../utils/storage');
const api = require('../../utils/api');

Page({
  data: {
    userInfo: null,
    currentDate: '',
    carouselItems: [],
    clubs: [],
    activities: [],
    newsList: [],
    announcements: [],
    clubsPreview: [],
    activitiesPreview: [],
    newsPreview: [],
    announcementsPreview: [],
    loadingClubs: false,
    loadingActivities: false,
    loadingNews: false,
    loadingAnnouncements: false
  },

  onLoad() {
    this.loadUserInfo();
    this.setCurrentDate();
    this.loadCarouselImages();
    this.loadClubs();
    this.loadActivities();
    this.loadNews();
    this.loadAnnouncements();
  },

  onShow() {
    this.loadUserInfo();
  },

  /**
   * 下拉刷新
   */
  onPullDownRefresh() {
    this.loadCarouselImages();
    this.loadClubs();
    this.loadActivities();
    this.loadNews();
    this.loadAnnouncements();
    wx.stopPullDownRefresh();
  },

  /**
   * 加载用户信息
   */
  loadUserInfo() {
    const userInfo = getStorage('userInfo');
    if (!userInfo) {
      wx.reLaunch({
        url: '/pages/login/login'
      });
      return;
    }
    this.setData({ userInfo });
  },

  /**
   * 设置当前日期和时间
   */
  setCurrentDate() {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
    const weekDay = weekDays[now.getDay()];
    const date = `${year}年${month}月${day}日 ${weekDay}`;
    this.setData({ currentDate: date });
  },

  /**
   * 加载轮播图配置
   */
  loadCarouselImages() {
    api.getCarouselImages().then(res => {
      if (res.success) {
        try {
          const carouselData = JSON.parse(res.data || '[]');
          // 过滤掉没有url的项，并确保每个项都有title和description字段（兼容旧数据）
          const filtered = carouselData
            .filter(item => item.url && item.url.trim() !== '')
            .map(item => ({
              url: item.url || '',
              link: item.link || '',
              title: item.title || '',
              description: item.description || ''
            }));
          this.setData({ carouselItems: filtered });
        } catch (e) {
          console.error('解析轮播图配置失败:', e);
          this.setData({ carouselItems: [] });
        }
      }
    }).catch(err => {
      console.error('加载轮播图配置失败:', err);
    });
  },

  /**
   * 加载板块列表
   */
  loadClubs() {
    console.log('1231231111');
    this.setData({ loadingClubs: true });
    api.getClubList({
      pageNumber: 1,
      pageSize: 4
    }).then(res => {
      this.setData({ loadingClubs: false });
      if (res.success) {
        const clubs = res.data.clubs || [];
        this.setData({
          clubs: clubs,
          clubsPreview: clubs.slice(0, 4)
        });
      }
    }).catch(err => {
      console.error('加载板块列表失败:', err);
      this.setData({ loadingClubs: false });
    });
  },

  /**
   * 加载活动列表
   */
  loadActivities() {
    const userInfo = getStorage('userInfo');
    if (!userInfo) return;

    this.setData({ loadingActivities: true });
    api.getActivityList({
      studentId: userInfo.userId,
      pageNumber: 1,
      pageSize: 4
    }).then(res => {
      this.setData({ loadingActivities: false });
      if (res.success) {
        const activities = res.data.activities || [];
        this.setData({
          activities: activities,
          activitiesPreview: activities.slice(0, 4)
        });
      }
    }).catch(err => {
      console.error('加载活动列表失败:', err);
      this.setData({ loadingActivities: false });
    });
  },

  /**
   * 加载资讯列表
   */
  loadNews() {
    this.setData({ loadingNews: true });
    api.getNewsList({
      pageNumber: 1,
      pageSize: 4
    }).then(res => {
      this.setData({ loadingNews: false });
      if (res.success) {
        const newsList = res.data.newsList || [];
        this.setData({
          newsList: newsList,
          newsPreview: newsList.slice(0, 4)
        });
      }
    }).catch(err => {
      console.error('加载资讯列表失败:', err);
      this.setData({ loadingNews: false });
    });
  },

  /**
   * 加载公告列表
   */
  loadAnnouncements() {
    this.setData({ loadingAnnouncements: true });
    api.getAnnouncementList({
      pageNumber: 1,
      pageSize: 4
    }).then(res => {
      this.setData({ loadingAnnouncements: false });
      if (res.success) {
        const announcements = res.data.announcementList || [];
        const announcementsPreview = announcements.slice(0, 4).map(item => {
          let firstImage = '';
          if (item.images) {
            const imageArray = item.images.split(',');
            firstImage = imageArray[0] || '';
          }
          item.firstImage = firstImage;
          return item;
        });
        this.setData({
          announcements: announcements,
          announcementsPreview: announcementsPreview
        });
      }
    }).catch(err => {
      console.error('加载公告列表失败:', err);
      this.setData({ loadingAnnouncements: false });
    });
  },

  /**
   * 获取第一张海报
   */
  getFirstPoster(posters) {
    if (!posters) return '';
    const posterArray = posters.split(',');
    return posterArray[0] || '';
  },

  /**
   * 获取第一张公告图片
   */
  getFirstAnnouncementImage(images) {
    console.log(images);
    if (!images) return '';
    const imageArray = images.split(',');
    return imageArray[0] || '';
  },

  /**
   * 格式化日期
   */
  formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  /**
   * 处理轮播图点击
   */
  handleCarouselClick(e) {
    const item = e.currentTarget.dataset.item;
    if (item && item.link && item.link.trim() !== '') {
      if (item.link.startsWith('http://') || item.link.startsWith('https://')) {
        wx.openDocument({
          filePath: item.link,
          showMenu: true
        });
      }
    }
  },

  /**
   * 页面导航
   */
  navigateTo(e) {
    const url = e.currentTarget.dataset.url;
    if (url) {
      wx.navigateTo({
        url: url,
        fail: () => {
          wx.showToast({
            title: '该页面暂未开放',
            icon: 'none'
          });
        }
      });
    }
  },

  /**
   * 查看板块详情
   */
  handleViewClub(e) {
    const club = e.currentTarget.dataset.club;
    wx.navigateTo({
      url: `/pages/club/club?clubId=${club.id}`
    });
  },

  /**
   * 查看活动详情
   */
  handleViewActivity(e) {
    const activity = e.currentTarget.dataset.activity;
    wx.navigateTo({
      url: `/pages/activity/activity?activityId=${activity.id}`
    });
  },

  /**
   * 查看资讯详情
   */
  handleViewNews(e) {
    const news = e.currentTarget.dataset.news;
    wx.navigateTo({
      url: `/pages/news/news?newsId=${news.id}`
    });
  },
  // 模块导航点击跳转（根据你的 app.json 1:1 匹配）
navigateModule(e) {
  const type = e.currentTarget.dataset.type;
  let url = "";

  // 你的 tabBar 页面：必须用 switchTab
  const tabPages = [
    "/pages/index/index",
    "/pages/club/club",
    "/pages/activity/activity",
    "/pages/qindex/qindex",
    "/pages/mine/mine"
  ];

  switch (type) {
    case "clubList":
      url = "/pages/club/club";
      break;
    case "clubApplication":
      url = "/pages/clubApplication/clubApplication";
      break;
    case "myClubs":
      url = "/pages/myClubs/myClubs";
      break;
    case "clubEstablishment":
      url = "/pages/clubEstablishment/clubEstablishment";
      break;
    case "activityList":
      url = "/pages/activity/activity";
      break;
    case "forum":
      url = "/pages/forum/forum";
      break;
    case "news":
      url = "/pages/news/news";
      break;
    case "announcement":
      url = "/pages/announcement/announcement";
      break;
    case "myReplies":
      url = "/pages/myReplies/myReplies";
      break;
    default:
      wx.showToast({ title: "功能开发中", icon: "none" });
      return;
  }

  // 自动判断：tab页用switchTab，普通页用navigateTo
  if (tabPages.includes(url)) {
    wx.switchTab({ url });
  } else {
    wx.navigateTo({ url });
  }
},

  /**
   * 查看公告详情
   */
  handleViewAnnouncement(e) {
    const announcement = e.currentTarget.dataset.announcement;
    wx.navigateTo({
      url: `/pages/announcementDetail/announcementDetail?announcementId=${announcement.id}`
    });
  }
});
