<template>
  <div class="home-container">
    <!-- 轮播图 -->
    <div class="carousel-section" v-if="carouselItems.length > 0">
      <el-carousel :interval="5000" :height="carouselHeight" indicator-position="outside" arrow="hover">
        <el-carousel-item v-for="(item, index) in carouselItems" :key="index">
          <div 
            class="carousel-item" 
            :style="{ backgroundImage: `url(${item.url})` }"
            @click="handleCarouselClick(item)"
            :class="{ 'carousel-clickable': item.link }"
          >
            <div class="carousel-overlay"></div>
            <div class="carousel-content" v-if="item.title || item.description">
              <div class="carousel-badge" v-if="item.badge">
                <span>{{ item.badge }}</span>
              </div>
              <h3 v-if="item.title" class="carousel-title">{{ item.title }}</h3>
              <p v-if="item.description" class="carousel-description">{{ item.description }}</p>
              <div v-if="item.link" class="carousel-action">
                <span>了解更多</span>
                <i class="el-icon-arrow-right"></i>
              </div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">
          <i class="el-icon-user"></i>
          欢迎回来，{{ userInfo.realName || userInfo.username }}！
        </h1>
        <p class="welcome-subtitle">今天是 {{ currentDate }}，祝您使用愉快</p>
      </div>
    </div>

    <!-- 我成立的社团一览 -->
    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">
          <i class="el-icon-folder-opened"></i>
          我成立的社团
        </h3>
        <el-button type="text" @click="goTo('/clubManager/myClubs')">
          更多 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>
      <div class="section-body">
        <div v-if="loadingClubs" class="loading-wrapper">
          <i class="el-icon-loading"></i>
          <span>加载中...</span>
        </div>
        <div v-else-if="clubs.length === 0" class="empty-wrapper">
          <i class="el-icon-folder-opened"></i>
          <span>暂无社团</span>
        </div>
        <div v-else class="card-grid">
          <div
            v-for="club in clubs.slice(0, 4)"
            :key="club.id"
            class="preview-card"
            @click="handleViewClub(club)"
          >
            <div class="card-image">
              <img :src="club.logo || defaultLogo" :alt="club.clubName" />
            </div>
            <div class="card-info">
              <h4 class="card-name">{{ club.clubName }}</h4>
              <p class="card-meta">
                <i class="el-icon-tag"></i> {{ club.categoryName }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 活动一览 -->
    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">
          <i class="el-icon-tickets"></i>
          活动一览
        </h3>
        <el-button type="text" @click="goTo('/clubManager/activityManagement')">
          更多 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>
      <div class="section-body">
        <div v-if="loadingActivities" class="loading-wrapper">
          <i class="el-icon-loading"></i>
          <span>加载中...</span>
        </div>
        <div v-else-if="activities.length === 0" class="empty-wrapper">
          <i class="el-icon-tickets"></i>
          <span>暂无活动</span>
        </div>
        <div v-else class="card-grid">
          <div
            v-for="activity in activities.slice(0, 4)"
            :key="activity.id"
            class="preview-card"
            @click="handleViewActivity(activity)"
          >
            <div class="card-image">
              <img
                v-if="activity.posters"
                :src="getFirstPoster(activity.posters)"
                :alt="activity.activityName"
              />
              <div v-else class="no-image">
                <i class="el-icon-tickets"></i>
              </div>
            </div>
            <div class="card-info">
              <h4 class="card-name">{{ activity.activityName }}</h4>
              <p class="card-meta">
                <i class="el-icon-office-building"></i> {{ activity.clubName }}
              </p>
              <p class="card-meta">
                <i class="el-icon-time"></i> {{ formatDate(activity.startTime) }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 资讯一览 -->
    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">
          <i class="el-icon-document"></i>
          资讯一览
        </h3>
        <el-button type="text" @click="goTo('/clubManager/newsManagement')">
          更多 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>
      <div class="section-body">
        <div v-if="loadingNews" class="loading-wrapper">
          <i class="el-icon-loading"></i>
          <span>加载中...</span>
        </div>
        <div v-else-if="newsList.length === 0" class="empty-wrapper">
          <i class="el-icon-document"></i>
          <span>暂无资讯</span>
        </div>
        <div v-else class="card-grid">
          <div
            v-for="news in newsList.slice(0, 4)"
            :key="news.id"
            class="preview-card"
            @click="handleViewNews(news)"
          >
            <div class="card-image">
              <img
                v-if="news.coverImage"
                :src="news.coverImage"
                :alt="news.title"
              />
              <div v-else class="no-image">
                <i class="el-icon-document"></i>
              </div>
            </div>
            <div class="card-info">
              <h4 class="card-name">{{ news.title }}</h4>
              <p class="card-meta">
                <i class="el-icon-office-building"></i> {{ news.clubName || '未知社团' }}
              </p>
              <p class="card-meta">
                <i class="el-icon-time"></i> {{ formatDate(news.publishTime) }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 公告一览 -->
    <div class="section-card">
      <div class="section-header">
        <h3 class="section-title">
          <i class="el-icon-bell"></i>
          公告一览
        </h3>
        <el-button type="text" @click="goTo('/clubManager/announcementList')">
          更多 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>
      <div class="section-body">
        <div v-if="loadingAnnouncements" class="loading-wrapper">
          <i class="el-icon-loading"></i>
          <span>加载中...</span>
        </div>
        <div v-else-if="announcements.length === 0" class="empty-wrapper">
          <i class="el-icon-bell"></i>
          <span>暂无公告</span>
        </div>
        <div v-else class="card-grid">
          <div
            v-for="announcement in announcements.slice(0, 4)"
            :key="announcement.id"
            class="preview-card"
            @click="handleViewAnnouncement(announcement)"
          >
            <div class="card-image">
              <img
                v-if="getFirstAnnouncementImage(announcement.images)"
                :src="getFirstAnnouncementImage(announcement.images)"
                :alt="announcement.title"
              />
              <div v-else class="no-image">
                <i class="el-icon-bell"></i>
              </div>
            </div>
            <div class="card-info">
              <h4 class="card-name">{{ announcement.title }}</h4>
              <p class="card-meta">
                <i class="el-icon-user"></i> {{ announcement.publisherName }}
              </p>
              <p class="card-meta">
                <i class="el-icon-time"></i> {{ formatDate(announcement.publishTime) }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getMyClubs } from '../api/club'
import { getActivityList } from '../api/activity'
import { getClubManagerNewsList } from '../api/news'
import { getStudentAnnouncementList } from '../api/announcement'
import { getUserProfile } from '../api/user'
import { getClubManagerCarouselImages } from '../api/system'

export default {
  name: 'ClubManagerHome',
  data() {
    return {
      userInfo: {},
      carouselItems: [],
      clubs: [],
      activities: [],
      newsList: [],
      announcements: [],
      loadingClubs: false,
      loadingActivities: false,
      loadingNews: false,
      loadingAnnouncements: false,
      currentDate: '',
      defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E社团logo%3C/text%3E%3C/svg%3E',
      carouselHeight: '450px'
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadClubs()
    this.loadActivities()
    this.loadNews()
    this.loadAnnouncements()
    this.loadCarouselImages()
    this.updateDate()
    this.updateCarouselHeight()
    window.addEventListener('resize', this.updateCarouselHeight)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.updateCarouselHeight)
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
        // 获取完整用户信息
        if (this.userInfo.userId) {
          getUserProfile(this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.userInfo = { ...this.userInfo, ...response.data.data }
              }
            })
            .catch(() => {})
        }
      }
    },
    loadClubs() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (!userInfoStr) return

      this.loadingClubs = true
      const userInfo = JSON.parse(userInfoStr)
      getMyClubs({
        userId: userInfo.userId,
        pageNumber: 1,
        pageSize: 4
      })
        .then(response => {
          this.loadingClubs = false
          if (response.data.success) {
            this.clubs = response.data.data.clubs || []
          }
        })
        .catch(() => {
          this.loadingClubs = false
        })
    },
    loadActivities() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (!userInfoStr) return

      this.loadingActivities = true
      const userInfo = JSON.parse(userInfoStr)
      getActivityList({
        userId: userInfo.userId,
        pageNumber: 1,
        pageSize: 4
      })
        .then(response => {
          this.loadingActivities = false
          if (response.data.success) {
            this.activities = response.data.data.activities || []
          }
        })
        .catch(() => {
          this.loadingActivities = false
        })
    },
    loadNews() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (!userInfoStr) return

      this.loadingNews = true
      const userInfo = JSON.parse(userInfoStr)
      // 先获取第一个社团，然后查询该社团的资讯
      getMyClubs({
        userId: userInfo.userId,
        pageNumber: 1,
        pageSize: 1
      })
        .then(response => {
          if (response.data.success && response.data.data.clubs && response.data.data.clubs.length > 0) {
            const firstClub = response.data.data.clubs[0]
            return getClubManagerNewsList({
              publisherId: userInfo.userId,
              clubId: firstClub.id,
              pageNumber: 1,
              pageSize: 4
            })
          } else {
            this.loadingNews = false
            return Promise.resolve({ data: { success: true, data: { newsList: [] } } })
          }
        })
        .then(response => {
          this.loadingNews = false
          if (response && response.data && response.data.success) {
            this.newsList = response.data.data.newsList || []
          }
        })
        .catch(() => {
          this.loadingNews = false
        })
    },
    loadAnnouncements() {
      this.loadingAnnouncements = true
      getStudentAnnouncementList({
        pageNumber: 1,
        pageSize: 4
      })
        .then(response => {
          this.loadingAnnouncements = false
          if (response.data.success) {
            this.announcements = response.data.data.announcementList || []
          }
        })
        .catch(() => {
          this.loadingAnnouncements = false
        })
    },
    updateDate() {
      const now = new Date()
      const year = now.getFullYear()
      const month = String(now.getMonth() + 1).padStart(2, '0')
      const day = String(now.getDate()).padStart(2, '0')
      const weekdays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
      const weekday = weekdays[now.getDay()]
      this.currentDate = `${year}年${month}月${day}日 ${weekday}`
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    getFirstPoster(posters) {
      if (!posters) return ''
      const posterArray = posters.split(',')
      return posterArray[0] || ''
    },
    getFirstAnnouncementImage(images) {
      if (!images) return ''
      const imageArray = images.split(',')
      return imageArray[0] || ''
    },
    goTo(path) {
      this.$router.push(path)
    },
    handleViewClub(club) {
      this.$router.push(`/clubManager/clubDetail/${club.id}`)
    },
    handleViewActivity(activity) {
      // 社团长端没有活动详情页，跳转到活动管理页面
      this.$router.push('/clubManager/activityManagement')
    },
    handleViewNews(news) {
      // 社团长端没有资讯详情页，跳转到资讯管理页面
      this.$router.push('/clubManager/newsManagement')
    },
    handleViewAnnouncement(announcement) {
      // 跳转到公告列表页面
      this.$router.push('/clubManager/announcementList')
    },
    loadCarouselImages() {
      getClubManagerCarouselImages()
        .then(response => {
          const result = response.data
          if (result.success) {
            try {
              const carouselData = JSON.parse(result.data || '[]')
              // 过滤掉没有url的项
              this.carouselItems = carouselData.filter(item => item.url && item.url.trim() !== '')
            } catch (e) {
              console.error('解析轮播图配置失败:', e)
              this.carouselItems = []
            }
          }
        })
        .catch(error => {
          console.error('加载轮播图配置失败:', error)
          this.carouselItems = []
        })
    },
    handleCarouselClick(item) {
      if (item.link && item.link.trim() !== '') {
        if (item.link.startsWith('http://') || item.link.startsWith('https://')) {
          window.open(item.link, '_blank')
        } else {
          this.$router.push(item.link)
        }
      }
    },
    updateCarouselHeight() {
      if (window.innerWidth <= 768) {
        this.carouselHeight = '280px'
      } else if (window.innerWidth <= 1200) {
        this.carouselHeight = '380px'
      } else {
        this.carouselHeight = '450px'
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  padding: 0;
}

/* 轮播图 */
.carousel-section {
  margin-bottom: 30px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(30, 58, 138, 0.15);
  position: relative;
}

.carousel-section >>> .el-carousel__container {
  border-radius: 16px;
}

.carousel-section >>> .el-carousel__indicators {
  bottom: 20px;
}

.carousel-section >>> .el-carousel__indicator {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  margin: 0 6px;
  transition: all 0.3s;
}

.carousel-section >>> .el-carousel__indicator.is-active {
  background: white;
  width: 24px;
  border-radius: 5px;
}

.carousel-section >>> .el-carousel__arrow {
  background: rgba(255, 255, 255, 0.9);
  color: #1e3a8a;
  border: none;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  transition: all 0.3s;
}

.carousel-section >>> .el-carousel__arrow:hover {
  background: white;
  box-shadow: 0 4px 15px rgba(30, 58, 138, 0.3);
  transform: scale(1.1);
}

.carousel-section >>> .el-carousel__arrow i {
  font-size: 20px;
  font-weight: bold;
}

.carousel-item {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  transition: transform 0.5s ease;
}

.carousel-item:hover {
  transform: scale(1.02);
}

.carousel-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(
    135deg,
    rgba(30, 58, 138, 0.4) 0%,
    rgba(59, 130, 246, 0.3) 50%,
    rgba(0, 0, 0, 0.6) 100%
  );
  transition: opacity 0.3s;
}

.carousel-item:hover .carousel-overlay {
  opacity: 0.9;
}

.carousel-content {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 50px 60px;
  color: white;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.carousel-badge {
  display: inline-block;
  padding: 6px 16px;
  background: rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  width: fit-content;
  border: 1px solid rgba(255, 255, 255, 0.3);
  margin-bottom: 5px;
}

.carousel-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0;
  line-height: 1.3;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  letter-spacing: -0.5px;
}

.carousel-description {
  font-size: 18px;
  margin: 0;
  opacity: 0.95;
  line-height: 1.6;
  text-shadow: 0 1px 5px rgba(0, 0, 0, 0.2);
  max-width: 70%;
}

.carousel-action {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: 30px;
  font-size: 15px;
  font-weight: 600;
  width: fit-content;
  border: 1px solid rgba(255, 255, 255, 0.4);
  transition: all 0.3s;
  cursor: pointer;
}

.carousel-action:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateX(5px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.carousel-action i {
  transition: transform 0.3s;
}

.carousel-action:hover i {
  transform: translateX(3px);
}

.carousel-clickable {
  cursor: pointer;
}

/* 欢迎区域 */
.welcome-section {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  border-radius: 12px;
  padding: 40px 50px;
  margin-bottom: 30px;
  color: white;
  box-shadow: 0 4px 15px rgba(30, 58, 138, 0.2);
}

.welcome-title {
  font-size: 32px;
  font-weight: 600;
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.welcome-title i {
  font-size: 36px;
}

.welcome-subtitle {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

/* 卡片展示区域 */
.section-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  margin-bottom: 30px;
  overflow: hidden;
}

.section-header {
  padding: 20px 25px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-title i {
  color: #1e3a8a;
  font-size: 22px;
}

.section-body {
  padding: 25px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.preview-card {
  background: #f8f9fa;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  flex-direction: column;
}

.preview-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}

.card-image {
  width: 100%;
  height: 180px;
  overflow: hidden;
  background: #f0f0f0;
  position: relative;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.preview-card:hover .card-image img {
  transform: scale(1.1);
}

.no-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  color: white;
}

.no-image i {
  font-size: 48px;
  opacity: 0.5;
}

.card-info {
  padding: 15px;
  flex: 1;
}

.card-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.card-meta {
  font-size: 13px;
  color: #666;
  margin: 6px 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.card-meta i {
  color: #1e3a8a;
  font-size: 14px;
}

.loading-wrapper,
.empty-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
  gap: 10px;
}

.loading-wrapper i,
.empty-wrapper i {
  font-size: 48px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .card-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .welcome-section {
    padding: 30px 25px;
  }

  .welcome-title {
    font-size: 24px;
  }

  .card-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .carousel-section {
    margin-bottom: 20px;
  }

  .carousel-content {
    padding: 30px 25px;
  }

  .carousel-title {
    font-size: 24px;
  }

  .carousel-description {
    font-size: 14px;
    max-width: 90%;
  }

  .carousel-action {
    padding: 10px 20px;
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .card-grid {
    grid-template-columns: 1fr;
  }

  .carousel-section {
    margin-bottom: 15px;
  }

  .carousel-content {
    padding: 25px 20px;
    gap: 10px;
  }

  .carousel-title {
    font-size: 20px;
  }

  .carousel-description {
    font-size: 13px;
    max-width: 100%;
  }

  .carousel-action {
    padding: 8px 16px;
    font-size: 13px;
  }
}
</style>

