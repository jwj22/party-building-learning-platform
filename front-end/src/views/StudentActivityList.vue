<template>
  <div class="activity-list-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          活动一览
        </h2>
        <p class="header-description">
          浏览和搜索所有活动，支持按活动名称、类型、和时间范围筛选。您可以查看活动详情并报名参加感兴趣的活动。
        </p>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-section">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item>
          <el-input
            v-model="searchForm.activityName"
            placeholder="搜索活动名称..."
            clearable
            @keyup.enter="handleSearch"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-select
            v-model="searchForm.activityType"
            placeholder="活动类型"
            clearable
          >
            <el-option label="竞赛类" value="竞赛类"></el-option>
            <el-option label="讲座类" value="讲座类"></el-option>
            <el-option label="培训类" value="培训类"></el-option>
            <el-option label="演出类" value="演出类"></el-option>
            <el-option label="体育类" value="体育类"></el-option>
            <el-option label="展示类" value="展示类"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="searchForm.clubName"
            placeholder="搜索板块名称..."
            clearable
            @keyup.enter="handleSearch"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-date-picker
            v-model="timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="yyyy-MM-dd HH:mm"
            value-format="yyyy-MM-dd HH:mm:ss"
            @change="handleTimeRangeChange"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
          <el-button @click="handleReset" icon="el-icon-refresh">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 活动卡片网格 -->
    <div class="activity-grid" v-loading="loading">
      <div v-if="activities.length === 0" class="no-data">
        <i class="el-icon-search"></i>
        <p>暂无活动数据</p>
      </div>
      <div v-for="activity in activities" :key="activity.id" class="activity-card">
        <div class="card-header">
          <div v-if="activity.posters && getPosterList(activity.posters).length > 0" class="activity-posters">
            <img
              :src="getPosterList(activity.posters)[0]"
              :alt="activity.activityName"
              class="activity-poster"
              @click="handleViewPosters(activity.posters)"
            />
          </div>
          <div v-else class="activity-poster-placeholder">
            <i class="el-icon-picture-outline"></i>
          </div>
          <div class="activity-status">
            <el-tag :type="getActivityStatusType(activity.status)" size="small">
              {{ activity.status }}
            </el-tag>
          </div>
        </div>
        <div class="card-body">
          <h3 class="activity-name">{{ activity.activityName }}</h3>
          <p class="activity-club">
            <i class="el-icon-office-building"></i>
            {{ activity.clubName }}
          </p>
          <p class="activity-type" v-if="activity.activityType">
            <i class="el-icon-tag"></i>
            {{ activity.activityType }}
          </p>
          <p class="activity-time">
            <i class="el-icon-time"></i>
            {{ formatDateTime(activity.startTime) }}
          </p>
          <p class="activity-location" v-if="activity.location">
            <i class="el-icon-location"></i>
            {{ activity.location }}
          </p>
          <p class="activity-description">{{ truncateText(activity.description, 60) }}</p>
        </div>
        <div class="card-footer">
          <el-button type="primary" size="small" @click="handleViewDetail(activity)">
            <i class="el-icon-info"></i>查看详情
          </el-button>
          <el-button
            type="success"
            size="small"
            @click="handleApply(activity)"
            :disabled="activity.isParticipant"
          >
            <i class="el-icon-plus"></i>
            {{ activity.isParticipant ? '已报名' : '报名参加' }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="activities.length > 0">
      <el-pagination
        @size-change="handlePageSizeChange"
        @current-change="handlePageChange"
        :current-page.sync="pageNumber"
        :page-sizes="[12, 24, 36, 48]"
        :page-size.sync="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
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
import { getStudentActivityList, applyForActivity, checkActivityParticipant } from '@/api/activity'

export default {
  name: 'StudentActivityList',
  data() {
    return {
      searchForm: {
        activityName: '',
        activityType: '',
        clubName: '',
        startTimeBegin: '',
        startTimeEnd: ''
      },
      timeRange: null,
      activities: [],
      pageNumber: 1,
      pageSize: 12,
      total: 0,
      loading: false,
      userInfo: {},
      posterViewerVisible: false,
      currentPosters: [],
      currentPosterIndex: 0
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadActivityList()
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
    loadActivityList() {
      if (!this.userInfo.userId) return

      this.loading = true
      const params = {
        studentId: this.userInfo.userId,
        activityName: this.searchForm.activityName || null,
        activityType: this.searchForm.activityType || null,
        clubName: this.searchForm.clubName || null,
        startTimeBegin: this.searchForm.startTimeBegin || null,
        startTimeEnd: this.searchForm.startTimeEnd || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getStudentActivityList(params)
        .then(response => {
          if (response.data.success) {
            this.activities = response.data.data.activities || []
            this.total = response.data.data.total || 0
            this.checkParticipants()
          } else {
            this.$message.error(response.data.message || '加载活动列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载活动列表异常')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    checkParticipants() {
      if (!this.userInfo.userId) return
      this.activities.forEach(activity => {
        checkActivityParticipant(activity.id, this.userInfo.userId)
          .then(response => {
            if (response.data.success) {
              this.$set(activity, 'isParticipant', response.data.data.isParticipant)
            }
          })
          .catch(error => {
            console.error('检查报名状态失败:', error)
          })
      })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadActivityList()
    },
    handleReset() {
      this.searchForm = {
        activityName: '',
        activityType: '',
        clubName: '',
        startTimeBegin: '',
        startTimeEnd: ''
      }
      this.timeRange = null
      this.pageNumber = 1
      this.loadActivityList()
    },
    handleTimeRangeChange(value) {
      if (value && value.length === 2) {
        this.searchForm.startTimeBegin = value[0]
        this.searchForm.startTimeEnd = value[1]
      } else {
        this.searchForm.startTimeBegin = ''
        this.searchForm.startTimeEnd = ''
      }
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadActivityList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadActivityList()
    },
    handleViewDetail(activity) {
      this.$router.push({
        name: 'StudentActivityDetail',
        params: { activityId: activity.id }
      })
    },
    handleApply(activity) {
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
          this.submitApplication(activity.id)
        })
        .catch(() => {})
    },
    submitApplication(activityId) {
      applyForActivity(activityId, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.$message.success('报名成功')
            this.loadActivityList()
          } else {
            this.$message.error(response.data.message || '报名失败')
          }
        })
        .catch(error => {
          this.$message.error('报名异常')
          console.error(error)
        })
    },
    truncateText(text, length) {
      if (!text) return ''
      return text.length > length ? text.substring(0, length) + '...' : text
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
.activity-list-container {
  padding: 30px 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
}

/* 功能介绍Header */
.page-header {
  background: white;
  border-radius: 12px;
  padding: 30px 40px;
  margin-bottom: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.header-content {
  max-width: 1200px;
}

.header-title {
  font-size: 28px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #1e3a8a;
}

.header-description {
  font-size: 15px;
  margin: 0;
  color: #666;
  line-height: 1.6;
}

/* 搜索表单 */
.search-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
}

.search-form >>> .el-form-item {
  margin-bottom: 0;
}

.search-form >>> .el-input,
.search-form >>> .el-select {
  width: 200px;
}

.search-form >>> .el-date-picker {
  width: 350px;
}

/* 活动网格 */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 25px;
  margin-bottom: 40px;
}

.no-data {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.no-data i {
  font-size: 48px;
  margin-bottom: 15px;
  opacity: 0.5;
}

.no-data p {
  font-size: 16px;
}

/* 活动卡片 */
.activity-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.activity-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  position: relative;
  height: 200px;
  background: #f5f7fa;
  overflow: hidden;
}

.activity-poster {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
  cursor: pointer;
}

.activity-card:hover .activity-poster {
  transform: scale(1.05);
}

.activity-poster-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  color: #999;
}

.activity-poster-placeholder i {
  font-size: 48px;
}

.activity-status {
  position: absolute;
  top: 10px;
  right: 10px;
}

.card-body {
  padding: 15px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.activity-name {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.activity-club,
.activity-type,
.activity-time,
.activity-location {
  margin: 6px 0;
  font-size: 13px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 6px;
}

.activity-club i,
.activity-type i,
.activity-time i,
.activity-location i {
  color: #3b82f6;
}

.activity-description {
  margin: 12px 0 0 0;
  font-size: 13px;
  color: #9ca3af;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-footer {
  padding: 12px 15px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 10px;
}

.card-footer >>> .el-button {
  flex: 1;
  font-size: 12px;
}

/* 分页 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
  margin-top: 20px;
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

/* 响应式设计 */
@media (max-width: 1200px) {
  .activity-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .activity-list-container {
    padding: 15px 10px;
  }

  .search-section {
    padding: 15px 10px;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form >>> .el-input,
  .search-form >>> .el-select,
  .search-form >>> .el-date-picker {
    width: 100%;
  }

  .activity-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }

  .activity-card {
    border-radius: 8px;
  }

  .card-header {
    height: 180px;
  }

  .card-body {
    padding: 12px;
  }

  .activity-name {
    font-size: 14px;
    margin-bottom: 8px;
  }

  .activity-club,
  .activity-type,
  .activity-time,
  .activity-location {
    font-size: 12px;
    margin: 4px 0;
  }

  .activity-description {
    font-size: 12px;
    -webkit-line-clamp: 1;
  }

  .card-footer {
    padding: 10px 12px;
    flex-wrap: wrap;
  }

  .card-footer >>> .el-button {
    flex: 1;
    min-width: 80px;
    font-size: 11px;
  }
}
</style>

