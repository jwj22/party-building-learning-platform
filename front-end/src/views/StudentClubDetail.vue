<template>
  <div class="club-detail-page" v-loading="loading">
    <div class="detail-wrapper" v-if="club.id">
      <!-- 头部信息 -->
      <div class="detail-header">
        <div class="header-background" :style="{ backgroundImage: `url(${club.logo || defaultLogo})` }"></div>
        <div class="header-content">
          <img :src="club.logo || defaultLogo" :alt="club.clubName" class="club-logo">
          <div class="header-info">
            <h1>{{ club.clubName }}</h1>
            <div class="header-meta">
              <span class="meta-item">
                <i class="el-icon-tag"></i>{{ club.categoryName }}
              </span>
              <span class="meta-item">
                <i class="el-icon-user"></i>负责人：{{ club.presidentName }}
              </span>
              <span class="meta-item">
                <i class="el-icon-phone"></i>{{ club.presidentPhone }}
              </span>
              <span class="meta-item">
                <i class="el-icon-date"></i>成立于 {{ formatDate(club.foundingTime) }}
              </span>
            </div>
            <div class="header-actions">
              <el-button
                type="primary"
                size="medium"
                @click="handleApply"
                :disabled="isAlreadyApplied()"
                icon="el-icon-plus"
              >
                {{ isAlreadyApplied() ? '已申请' : '申请加入' }}
              </el-button>
              <el-button size="medium" @click="$router.back()" icon="el-icon-arrow-left">返回</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="detail-body">
        <!-- 社团简介 -->
        <div class="section">
          <h2><i class="el-icon-document"></i>社团简介</h2>
          <div class="section-content">
            <p class="description-text">{{ club.description }}</p>
          </div>
        </div>

        <!-- 社团成员 -->
        <div class="section">
          <h2><i class="el-icon-user-solid"></i>社团成员</h2>
          <div class="section-content">
            <div v-if="members.length === 0" class="empty-state">
              <p>暂无成员信息</p>
            </div>
            <div v-else class="members-grid">
              <div v-for="member in members" :key="member.id" class="member-card">
                <img :src="member.avatar || defaultAvatar" :alt="member.realName" class="member-avatar">
                <p class="member-name">{{ member.realName }}</p>
                <p class="member-class">{{ member.className || '-' }}</p>
                <p class="member-major">{{ member.major || '-' }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 近期活动 -->
        <div class="section">
          <h2><i class="el-icon-calendar"></i>近期活动</h2>
          <div class="section-content">
            <div v-if="activities.length === 0" class="empty-state">
              <p>暂无近期活动</p>
            </div>
            <div v-else class="activities-container">
              <div v-for="activity in activities" :key="activity.id" class="activity-card">
                <!-- 活动海报 -->
                <div v-if="activity.posters && getPosterList(activity.posters).length > 0" class="activity-posters">
                  <div class="posters-preview" @click="handleViewPosters(activity.posters)">
                    <img
                      v-for="(poster, index) in getPosterList(activity.posters).slice(0, 3)"
                      :key="index"
                      :src="poster"
                      :alt="activity.activityName"
                      :style="{ zIndex: 3 - index, marginLeft: index * 15 + 'px' }"
                      class="poster-item"
                    />
                  </div>
                </div>
                <div class="activity-top">
                  <h3>{{ activity.activityName }}</h3>
                  <div class="activity-tags">
                    <el-tag :type="getActivityStatusType(activity.status)" size="small">
                      {{ activity.status }}
                    </el-tag>
                    <el-tag v-if="activity.activityType" type="info" size="small">
                      {{ activity.activityType }}
                    </el-tag>
                  </div>
                </div>
                <div class="activity-info-grid">
                  <p class="activity-detail">
                    <i class="el-icon-time"></i>
                    <span class="label">开始时间：</span>
                    <span>{{ formatDateTime(activity.startTime) }}</span>
                  </p>
                  <p class="activity-detail" v-if="activity.endTime">
                    <i class="el-icon-time"></i>
                    <span class="label">结束时间：</span>
                    <span>{{ formatDateTime(activity.endTime) }}</span>
                  </p>
                  <p class="activity-detail">
                    <i class="el-icon-location"></i>
                    <span class="label">活动地点：</span>
                    <span>{{ activity.location || '-' }}</span>
                  </p>
                  <p class="activity-detail" v-if="activity.participantLimit">
                    <i class="el-icon-user"></i>
                    <span class="label">参与人数限制：</span>
                    <span>{{ activity.participantLimit }}人</span>
                  </p>
                </div>
                <p class="activity-desc" v-if="activity.description">{{ activity.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载失败 -->
    <div v-else class="load-error">
      <i class="el-icon-warning"></i>
      <p>社团不存在或已下线</p>
      <el-button type="primary" @click="$router.back()">返回</el-button>
    </div>

    <!-- 海报查看对话框 -->
    <el-dialog
      title="活动海报"
      :visible.sync="posterViewerVisible"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="poster-viewer">
        <div class="poster-viewer-content">
          <img :src="currentPosters[currentPosterIndex]" alt="活动海报" class="poster-viewer-image">
        </div>
        <div class="poster-viewer-controls" v-if="currentPosters.length > 1">
          <el-button icon="el-icon-arrow-left" @click="handlePrevPoster">上一张</el-button>
          <span class="poster-index">{{ currentPosterIndex + 1 }} / {{ currentPosters.length }}</span>
          <el-button icon="el-icon-arrow-right" @click="handleNextPoster">下一张</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getClubDetail, applyForClub, getMyApplications } from '@/api/studentClub'

export default {
  name: 'StudentClubDetail',
  data() {
    return {
      club: {},
      activities: [],
      members: [],
      loading: true,
      userInfo: {},
      myApplications: [],
      defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E社团logo%3C/text%3E%3C/svg%3E',
      defaultAvatar: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 100 100%22%3E%3Ccircle cx=%2250%22 cy=%2250%22 r=%2250%22 fill=%22%23e0e0e0%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E%E5%A4%B4%E5%83%8F%3C/text%3E%3C/svg%3E',
      posterViewerVisible: false,
      currentPosters: [],
      currentPosterIndex: 0
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadData()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
        this.loadMyApplications()
      }
    },
    loadData() {
      const clubId = this.$route.params.clubId
      if (!clubId) {
        this.$message.error('无效的社团ID')
        this.$router.back()
        return
      }

      this.loading = true
      getClubDetail(clubId)
        .then(response => {
          if (response.data.success) {
            this.club = response.data.data.club || {}
            this.activities = response.data.data.activities || []
            this.members = response.data.data.members || []
          } else {
            this.$message.error(response.data.message || '加载详情失败')
            this.$router.back()
          }
        })
        .catch(error => {
          this.$message.error('加载详情异常')
          console.error(error)
          this.$router.back()
        })
        .finally(() => {
          this.loading = false
        })
    },
    loadMyApplications() {
      if (!this.userInfo.userId) return

      getMyApplications(this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.myApplications = response.data.data || []
          }
        })
        .catch(error => {
          console.error('加载申请列表失败:', error)
        })
    },
    handleApply() {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }

      this.$confirm('确定要申请加入此社团吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      })
        .then(() => {
          this.submitApplication()
        })
        .catch(() => {})
    },
    submitApplication() {
      applyForClub(this.club.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.$message.success('申请提交成功，请等待负责人审核')
            this.loadMyApplications()
          } else {
            this.$message.error(response.data.message || '申请提交失败')
          }
        })
        .catch(error => {
          this.$message.error('申请提交异常')
          console.error(error)
        })
    },
    isAlreadyApplied() {
      return this.myApplications.some(app => app.clubId === this.club.id && app.status !== '已拒绝')
    },
    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0')
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      const d = new Date(dateTime)
      return (
        d.getFullYear() +
        '-' +
        String(d.getMonth() + 1).padStart(2, '0') +
        '-' +
        String(d.getDate()).padStart(2, '0') +
        ' ' +
        String(d.getHours()).padStart(2, '0') +
        ':' +
        String(d.getMinutes()).padStart(2, '0')
      )
    },
    getActivityStatusType(status) {
      const statusMap = {
        '待审核': 'info',
        '进行中': 'success',
        '已结束': 'warning',
        '已取消': 'danger'
      }
      return statusMap[status] || 'info'
    },
    getPosterList(posters) {
      if (!posters) return []
      return posters.split(',').filter(url => url && url.trim())
    },
    handleViewPosters(posters) {
      this.currentPosters = this.getPosterList(posters)
      this.currentPosterIndex = 0
      this.posterViewerVisible = true
    },
    handlePrevPoster() {
      if (this.currentPosterIndex > 0) {
        this.currentPosterIndex--
      } else {
        this.currentPosterIndex = this.currentPosters.length - 1
      }
    },
    handleNextPoster() {
      if (this.currentPosterIndex < this.currentPosters.length - 1) {
        this.currentPosterIndex++
      } else {
        this.currentPosterIndex = 0
      }
    }
  }
}
</script>

<style scoped>
.club-detail-page {
  min-height: calc(100vh - 70px);
  background: #f5f7fa;
}

.detail-wrapper {
  display: flex;
  flex-direction: column;
}

/* 头部 */
.detail-header {
  position: relative;
  background: white;
  margin-bottom: 30px;
  overflow: hidden;
  display: flex;
  justify-content: center;
}

.header-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 300px;
  background-size: cover;
  background-position: center;
  filter: blur(8px);
  opacity: 0.3;
  z-index: 0;
}

.header-content {
  position: relative;
  z-index: 1;
  padding: 40px;
  display: flex;
  gap: 40px;
  align-items: flex-start;
  max-width: 1200px;
  width: 100%;
}

.club-logo {
  width: 200px;
  height: 200px;
  border-radius: 12px;
  object-fit: cover;
  flex-shrink: 0;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.header-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  padding-top: 20px;
}

.header-info h1 {
  margin: 0 0 20px 0;
  font-size: 36px;
  color: #1f2937;
  font-weight: 700;
}

.header-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 25px;
  margin-bottom: 25px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #6b7280;
}

.meta-item i {
  color: #3b82f6;
  font-size: 16px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 内容区域 */
.detail-body {
  padding: 0 40px 40px 40px;
  width: 100%;
}

.section {
  background: white;
  padding: 30px;
  border-radius: 12px;
  margin-bottom: 25px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  width: 100%;
}

.section h2 {
  margin: 0 0 25px 0;
  font-size: 20px;
  color: #1f2937;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 3px solid #3b82f6;
  padding-bottom: 12px;
}

.section h2 i {
  color: #3b82f6;
  font-size: 22px;
}

.section-content {
  display: flex;
  flex-direction: column;
}

/* 描述文本 */
.description-text {
  font-size: 15px;
  color: #6b7280;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  margin: 0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #9ca3af;
}

.empty-state p {
  font-size: 16px;
  margin: 0;
}

/* 成员网格 */
.members-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 20px;
  width: 100%;
}

.member-card {
  text-align: center;
  padding: 15px 10px;
  border-radius: 8px;
  background: #f9fafb;
  transition: all 0.3s ease;
  min-height: 180px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.member-card:hover {
  background: #f0f4ff;
  transform: translateY(-4px);
}

.member-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin: 0 auto 12px;
  border: 3px solid #e5e7eb;
}

.member-name {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.member-class {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #6b7280;
}

.member-major {
  margin: 0;
  font-size: 12px;
  color: #9ca3af;
}

/* 活动容器 */
.activities-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
  width: 100%;
}

.activity-card {
  padding: 20px;
  background: #f9fafb;
  border-radius: 8px;
  transition: all 0.3s ease;
  width: 100%;
}

.activity-card:hover {
  background: #f0f4ff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.activity-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  gap: 12px;
}

.activity-card h3 {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
  flex: 1;
}

.activity-detail {
  margin: 10px 0;
  font-size: 14px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 8px;
}

.activity-detail i {
  color: #3b82f6;
  min-width: 20px;
}

.activity-desc {
  margin: 12px 0 0 0;
  font-size: 14px;
  color: #9ca3af;
  line-height: 1.6;
}

/* 活动海报 */
.activity-posters {
  margin-bottom: 15px;
}

.posters-preview {
  display: flex;
  align-items: center;
  cursor: pointer;
  height: 120px;
}

.poster-item {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  border: 2px solid #e5e7eb;
  position: relative;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.poster-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.activity-tags {
  display: flex;
  gap: 8px;
  align-items: center;
}

.activity-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin: 15px 0;
}

.activity-detail .label {
  font-weight: 600;
  color: #4b5563;
  margin-right: 4px;
}

/* 海报查看器 */
.poster-viewer {
  text-align: center;
}

.poster-viewer-content {
  margin-bottom: 20px;
}

.poster-viewer-image {
  max-width: 100%;
  max-height: 500px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.poster-viewer-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
}

.poster-index {
  font-size: 14px;
  color: #6b7280;
  min-width: 80px;
}

/* 加载错误 */
.load-error {
  text-align: center;
  padding: 100px 20px;
  color: #9ca3af;
}

.load-error i {
  font-size: 48px;
  margin-bottom: 15px;
  opacity: 0.5;
}

.load-error p {
  font-size: 16px;
  margin-bottom: 20px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .detail-body {
    padding: 0 20px 30px 20px;
  }

  .header-content {
    padding: 30px 20px;
    gap: 25px;
  }

  .club-logo {
    width: 150px;
    height: 150px;
  }

  .header-info h1 {
    font-size: 28px;
  }

  .header-meta {
    gap: 15px;
  }
}

@media (max-width: 768px) {
  .detail-header {
    margin-bottom: 20px;
  }

  .header-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 20px;
    gap: 20px;
  }

  .club-logo {
    width: 120px;
    height: 120px;
  }

  .header-info h1 {
    font-size: 22px;
    margin-bottom: 15px;
  }

  .header-meta {
    flex-direction: column;
    gap: 10px;
    align-items: center;
  }

  .detail-body {
    padding: 0 15px 20px 15px;
  }

  .section {
    padding: 20px;
    margin-bottom: 15px;
  }

  .section h2 {
    font-size: 18px;
    margin-bottom: 15px;
  }

  .members-grid {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 15px;
  }

  .member-avatar {
    width: 70px;
    height: 70px;
  }

  .activity-info-grid {
    grid-template-columns: 1fr;
  }
}
</style>

