<template>
  <div class="activity-detail-page" v-loading="loading">
    <div class="detail-wrapper" v-if="activity.id">
      <!-- 头部信息 -->
      <div class="detail-header">
        <div class="header-background" v-if="posters.length > 0" :style="{ backgroundImage: `url(${posters[0]})` }"></div>
        <div class="header-content">
          <div class="poster-section" v-if="posters.length > 0">
            <img :src="posters[0]" :alt="activity.activityName" class="activity-poster" @click="handleViewPosters">
          </div>
          <div class="header-info">
            <h1>{{ activity.activityName }}</h1>
            <div class="header-meta">
              <span class="meta-item">
                <i class="el-icon-office-building"></i>{{ activity.clubName }}
              </span>
              <span class="meta-item" v-if="activity.activityType">
                <i class="el-icon-tag"></i>{{ activity.activityType }}
              </span>
              <span class="meta-item">
                <el-tag :type="getActivityStatusType(activity.status)" size="small">
                  {{ activity.status }}
                </el-tag>
              </span>
            </div>
            <div class="header-actions">
              <el-button
                type="primary"
                size="medium"
                @click="handleApply"
                :disabled="isParticipant"
                icon="el-icon-plus"
              >
                {{ isParticipant ? '已报名' : '报名参加' }}
              </el-button>
              <el-button size="medium" @click="$router.back()" icon="el-icon-arrow-left">返回</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="detail-body">
        <!-- 活动详情 -->
        <div class="section">
          <h2><i class="el-icon-info"></i>活动详情</h2>
          <div class="section-content">
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">开始时间：</span>
                <span class="info-value">{{ formatDateTime(activity.startTime) }}</span>
              </div>
              <div class="info-item" v-if="activity.endTime">
                <span class="info-label">结束时间：</span>
                <span class="info-value">{{ formatDateTime(activity.endTime) }}</span>
              </div>
              <div class="info-item" v-if="activity.location">
                <span class="info-label">活动地点：</span>
                <span class="info-value">{{ activity.location }}</span>
              </div>
              <div class="info-item" v-if="activity.participantLimit">
                <span class="info-label">参与人数限制：</span>
                <span class="info-value">{{ activity.participantLimit }}人</span>
              </div>
              <div class="info-item" v-if="participantCount !== null">
                <span class="info-label">已报名人数：</span>
                <span class="info-value">{{ participantCount }}人</span>
              </div>
            </div>
            <div class="description-section" v-if="activity.description">
              <h3>活动简介</h3>
              <p class="description-text">{{ activity.description }}</p>
            </div>
          </div>
        </div>

        <!-- 活动海报 -->
        <div class="section" v-if="posters.length > 0">
          <h2><i class="el-icon-picture"></i>活动海报</h2>
          <div class="section-content">
            <div class="posters-grid">
              <div
                v-for="(poster, index) in posters"
                :key="index"
                class="poster-item"
                @click="handleViewPosters"
              >
                <img :src="poster" :alt="activity.activityName" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载失败 -->
    <div v-else class="load-error">
      <i class="el-icon-warning"></i>
      <p>活动不存在或已下线</p>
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
import { getStudentActivityDetail, applyForActivity, checkActivityParticipant, getActivityParticipantCount } from '@/api/activity'

export default {
  name: 'StudentActivityDetail',
  data() {
    return {
      activity: {},
      loading: true,
      userInfo: {},
      isParticipant: false,
      participantCount: null,
      posterViewerVisible: false,
      currentPosters: [],
      currentPosterIndex: 0
    }
  },
  computed: {
    posters() {
      if (!this.activity.posters) return []
      return this.activity.posters.split(',').filter(url => url && url.trim())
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
      } else {
        this.$router.push('/')
      }
    },
    loadData() {
      const activityId = this.$route.params.activityId
      if (!activityId) {
        this.$message.error('无效的活动ID')
        this.$router.back()
        return
      }

      this.loading = true
      getStudentActivityDetail(activityId)
        .then(response => {
          if (response.data.success) {
            this.activity = response.data.data || {}
            this.checkParticipant()
            this.loadParticipantCount()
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
    checkParticipant() {
      if (!this.userInfo.userId || !this.activity.id) return
      checkActivityParticipant(this.activity.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.isParticipant = response.data.data.isParticipant
          }
        })
        .catch(error => {
          console.error('检查报名状态失败:', error)
        })
    },
    loadParticipantCount() {
      if (!this.activity.id) return
      getActivityParticipantCount(this.activity.id)
        .then(response => {
          if (response.data.success) {
            this.participantCount = response.data.data.count
          }
        })
        .catch(error => {
          console.error('获取报名人数失败:', error)
        })
    },
    handleApply() {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }

      this.$confirm('确定要报名参加此活动吗？', '提示', {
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
      applyForActivity(this.activity.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.$message.success('报名成功')
            this.isParticipant = true
            this.loadParticipantCount()
          } else {
            this.$message.error(response.data.message || '报名失败')
          }
        })
        .catch(error => {
          this.$message.error('报名异常')
          console.error(error)
        })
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
        '已通过': 'success',
        '进行中': 'success',
        '已结束': 'warning',
        '已取消': 'danger',
        '已拒绝': 'danger'
      }
      return statusMap[status] || 'info'
    },
    handleViewPosters() {
      this.currentPosters = this.posters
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
.activity-detail-page {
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

.poster-section {
  flex-shrink: 0;
}

.activity-poster {
  width: 300px;
  height: 300px;
  border-radius: 12px;
  object-fit: cover;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  cursor: pointer;
  transition: transform 0.3s ease;
}

.activity-poster:hover {
  transform: scale(1.02);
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
  align-items: center;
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
  max-width: 1200px;
  margin: 0 auto;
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

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
}

.info-label {
  font-weight: 600;
  color: #4b5563;
  min-width: 120px;
}

.info-value {
  color: #6b7280;
}

.description-section {
  margin-top: 20px;
}

.description-section h3 {
  margin: 0 0 15px 0;
  font-size: 18px;
  color: #1f2937;
  font-weight: 600;
}

.description-text {
  font-size: 15px;
  color: #6b7280;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  margin: 0;
}

/* 海报网格 */
.posters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.poster-item {
  cursor: pointer;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.poster-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.poster-item img {
  width: 100%;
  height: 200px;
  object-fit: cover;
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

  .activity-poster {
    width: 250px;
    height: 250px;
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

  .activity-poster {
    width: 200px;
    height: 200px;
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

  .info-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .info-label {
    min-width: 100px;
  }

  .posters-grid {
    grid-template-columns: 1fr;
  }
}
</style>

