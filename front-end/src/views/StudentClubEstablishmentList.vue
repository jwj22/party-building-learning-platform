<template>
  <div class="club-establishment-list">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          板块成立申请
        </h2>
        <p class="header-description">
          查看您提交的所有板块成立申请记录，包括申请状态、审核时间等信息。您可以查看申请详情，了解审核进度，或提交新的板块成立申请。
        </p>
      </div>
    </div>

    <!-- 顶部操作栏 -->
    <div class="action-bar">
      <el-button type="primary" icon="el-icon-plus" @click="handleNewApplication">新建申请</el-button>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="板块名称">
          <el-input v-model="searchForm.clubName" placeholder="请输入板块名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="申请状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="审核中" value="审核中"></el-option>
            <el-option label="已通过" value="已通过"></el-option>
            <el-option label="已拒绝" value="已拒绝"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 申请列表 - 卡片网格 -->
    <div class="application-grid" v-loading="isLoading">
      <div v-if="applicationList.length === 0 && !isLoading" class="no-data">
        <i class="el-icon-document"></i>
        <p>暂无申请记录</p>
      </div>
      <div v-for="application in applicationList" :key="application.id" class="application-card">
        <div class="card-header">
          <img 
            :src="application.logo || defaultLogo" 
            :alt="application.clubName" 
            class="club-logo"
            @click="handleViewLogo(application.logo)"
          >
          <div class="status-badge">
            <el-tag :type="getStatusTagType(application.status)" size="small">
              {{ application.status }}
            </el-tag>
          </div>
        </div>
        <div class="card-body">
          <h3 class="club-name">{{ application.clubName }}</h3>
          <p class="club-category">
            <i class="el-icon-tag"></i>
            {{ application.categoryName || '-' }}
          </p>
          <p class="club-description" v-if="application.description">
            {{ truncateText(application.description, 60) }}
          </p>
          <div class="info-list">
            <div class="info-item" v-if="application.foundingTime">
              <i class="el-icon-date"></i>
              <span>成立时间：{{ formatDate(application.foundingTime) }}</span>
            </div>
            <div class="info-item" v-if="application.presidentPhone">
              <i class="el-icon-phone"></i>
              <span>联系电话：{{ application.presidentPhone }}</span>
            </div>
            <div class="info-item">
              <i class="el-icon-time"></i>
              <span>申请时间：{{ formatDateTime(application.applyTime) }}</span>
            </div>
            <div class="info-item" v-if="application.reviewTime">
              <i class="el-icon-check"></i>
              <span>审核时间：{{ formatDateTime(application.reviewTime) }}</span>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <el-button type="primary" size="small" @click="handleViewDetail(application)">
            <i class="el-icon-info"></i>查看详情
          </el-button>
        </div>
      </div>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      title="申请详情"
      :visible.sync="detailDialogVisible"
      width="800px"
      :before-close="handleCloseDetail">
      <div v-if="currentApplication" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="申请ID">{{ currentApplication.id }}</el-descriptions-item>
          <el-descriptions-item label="申请状态">
            <el-tag :type="getStatusTagType(currentApplication.status)">
              {{ currentApplication.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="板块名称" :span="2">{{ currentApplication.clubName }}</el-descriptions-item>
          <el-descriptions-item label="板块分类">{{ currentApplication.categoryName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="申请时间">{{ formatDateTime(currentApplication.applyTime) }}</el-descriptions-item>
          <el-descriptions-item label="板块logo" :span="2">
            <img 
              v-if="currentApplication.logo" 
              :src="currentApplication.logo" 
              alt="logo" 
              class="detail-logo"
              @click="handleViewLogo(currentApplication.logo)"
            >
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="板块简介" :span="2">
            <div class="detail-text">{{ currentApplication.description || '-' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="成立时间">{{ currentApplication.foundingTime ? formatDate(currentApplication.foundingTime) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="板块长电话">{{ currentApplication.presidentPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核时间" :span="2">
            {{ currentApplication.reviewTime ? formatDateTime(currentApplication.reviewTime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="拒绝原因" :span="2" v-if="currentApplication.status === '已拒绝'">
            <div class="detail-text reject-reason">{{ currentApplication.rejectReason || '-' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="板块宗旨" :span="2">
            <div class="detail-text">{{ currentApplication.purpose || '-' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="板块章程" :span="2">
            <div class="detail-text">{{ currentApplication.constitution || '-' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="发起人信息" :span="2">
            <div class="detail-text">{{ currentApplication.founderInfo || '-' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="指导老师信息" :span="2">
            <div class="detail-text">{{ currentApplication.advisorInfo || '-' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="板块活动计划" :span="2">
            <div class="detail-text">{{ currentApplication.activityPlan || '-' }}</div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getMyClubEstablishmentApplications } from '@/api/clubEstablishment'

export default {
  name: 'StudentClubEstablishmentList',
  data() {
    return {
      searchForm: {
        clubName: '',
        status: ''
      },
      applicationList: [],
      allApplicationList: [],
      isLoading: false,
      userInfo: {},
      detailDialogVisible: false,
      currentApplication: null,
      defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E'
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadApplicationList()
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
    loadApplicationList() {
      if (!this.userInfo.userId) {
        return
      }

      this.isLoading = true
      getMyClubEstablishmentApplications(this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.allApplicationList = response.data.data || []
            this.handleSearch()
          } else {
            this.$message.error('加载申请列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载申请列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    handleSearch() {
      let applications = [...this.allApplicationList]
      
      if (this.searchForm.clubName) {
        applications = applications.filter(app => 
          app.clubName && app.clubName.includes(this.searchForm.clubName)
        )
      }
      if (this.searchForm.status) {
        applications = applications.filter(app => 
          app.status === this.searchForm.status
        )
      }
      
      this.applicationList = applications
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        status: ''
      }
      this.handleSearch()
    },
    handleNewApplication() {
      this.$router.push('/student/newClubApplication')
    },
    handleViewDetail(row) {
      this.currentApplication = row
      this.detailDialogVisible = true
    },
    handleCloseDetail() {
      this.detailDialogVisible = false
      this.currentApplication = null
    },
    getStatusTagType(status) {
      const statusMap = {
        '审核中': 'warning',
        '已通过': 'success',
        '已拒绝': 'danger'
      }
      return statusMap[status] || 'info'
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
    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      return (
        d.getFullYear() +
        '-' +
        String(d.getMonth() + 1).padStart(2, '0') +
        '-' +
        String(d.getDate()).padStart(2, '0')
      )
    },
    truncateText(text, maxLength) {
      if (!text) return '-'
      if (text.length <= maxLength) return text
      return text.substring(0, maxLength) + '...'
    },
    handleViewLogo(logoUrl) {
      if (logoUrl) {
        window.open(logoUrl, '_blank')
      }
    }
  }
}
</script>

<style scoped>
.club-establishment-list {
  background: #f5f7fa;
  padding: 30px 20px;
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

.action-bar {
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-form-wrapper {
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-form {
  margin: 0;
}

.search-form >>> .el-form-item {
  margin-bottom: 0;
}

.search-form >>> .el-input,
.search-form >>> .el-select {
  width: 200px;
}

/* 申请卡片网格 */
.application-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.no-data {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
  background: white;
  border-radius: 12px;
  grid-column: 1 / -1;
}

.no-data i {
  font-size: 64px;
  margin-bottom: 20px;
  opacity: 0.4;
  display: block;
}

.no-data p {
  font-size: 16px;
  color: #606266;
}

/* 申请卡片 */
.application-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.application-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  position: relative;
  height: 180px;
  background: #f5f7fa;
  overflow: hidden;
}

.club-logo {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
  cursor: pointer;
}

.application-card:hover .club-logo {
  transform: scale(1.05);
}

.status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
}

.card-body {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.club-name {
  margin: 0 0 12px 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.club-category {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 6px;
}

.club-category i {
  color: #3b82f6;
}

.club-description {
  margin: 0 0 16px 0;
  font-size: 13px;
  color: #9ca3af;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.info-list {
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.info-item {
  margin: 8px 0;
  font-size: 12px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 6px;
}

.info-item i {
  color: #3b82f6;
  font-size: 14px;
}

.card-footer {
  padding: 15px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 10px;
}

.card-footer >>> .el-button {
  flex: 1;
  font-size: 13px;
}

.detail-content {
  padding: 10px 0;
}

.detail-text {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.6;
}

.detail-logo {
  width: 150px;
  height: 150px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  transition: transform 0.3s ease;
}

.detail-logo:hover {
  transform: scale(1.05);
}

.reject-reason {
  color: #f56c6c;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .club-establishment-list {
    padding: 15px 10px;
  }

  .action-bar,
  .search-form-wrapper {
    padding: 15px 10px;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form >>> .el-input,
  .search-form >>> .el-select {
    width: 100%;
  }

  .application-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
}

@media (min-width: 769px) and (max-width: 1200px) {
  .application-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (min-width: 1201px) {
  .application-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>

