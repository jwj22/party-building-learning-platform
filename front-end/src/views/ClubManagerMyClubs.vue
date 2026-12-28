<template>
  <div class="my-clubs-container">
    <!-- 页面Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          我成立的板块
        </h2>
        <p class="header-description">
          查看和管理您成立的所有板块。您可以查看板块详情，包括板块信息、成员列表、活动列表等。每个板块都有独立的管理权限。
        </p>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-section">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item>
          <el-input
            v-model="searchForm.clubName"
            placeholder="搜索板块名称..."
            clearable
            @keyup.enter="handleSearch"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-select
            v-model="searchForm.status"
            placeholder="板块状态"
            clearable
          >
            <el-option label="审核中" value="审核中"></el-option>
            <el-option label="正常" value="正常"></el-option>
            <el-option label="暂停" value="暂停"></el-option>
            <el-option label="注销" value="注销"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
          <el-button @click="handleReset" icon="el-icon-refresh">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 板块卡片网格 -->
    <div class="club-grid" v-loading="loading">
      <div v-if="clubs.length === 0" class="no-data">
        <i class="el-icon-folder-opened"></i>
        <p>暂无成立的板块</p>
      </div>
      <div v-for="club in clubs" :key="club.id" class="club-card">
        <div class="card-header">
          <img :src="club.logo || defaultLogo" :alt="club.clubName" class="club-logo" @click="handleViewLogo(club.logo)">
          <div class="club-status">
            <el-tag :type="getStatusTagType(club.status)" size="small">{{ club.status }}</el-tag>
          </div>
        </div>
        <div class="card-body">
          <h3 class="club-name">{{ club.clubName }}</h3>
          <p class="club-category">
            <i class="el-icon-tag"></i>
            {{ club.categoryName }}
          </p>
          <p class="club-description">
            <i class="el-icon-document"></i>
            {{ club.description || '暂无简介' }}
          </p>
          <p class="club-founding-time">
            <i class="el-icon-time"></i>
            成立时间：{{ formatDate(club.foundingTime) }}
          </p>
          <p class="club-create-time">
            <i class="el-icon-calendar"></i>
            创建时间：{{ formatDateTime(club.createTime) }}
          </p>
        </div>
        <div class="card-footer">
          <el-button type="primary" size="small" @click="handleViewDetail(club)">
            <i class="el-icon-info"></i>查看详情
          </el-button>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="clubs.length > 0">
      <el-pagination
        @size-change="handlePageSizeChange"
        @current-change="handlePageChange"
        :current-page.sync="pageNumber"
        :page-sizes="[10, 20, 30, 50]"
        :page-size.sync="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>

    <!-- 查看logo大图对话框 -->
    <el-dialog
      title="板块Logo"
      :visible.sync="logoDialogVisible"
      width="600px"
      center
    >
      <div style="text-align: center;">
        <img :src="currentLogo" alt="板块Logo" style="max-width: 100%; max-height: 500px;">
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMyClubs } from '@/api/club'

export default {
  name: 'ClubManagerMyClubs',
  data() {
    return {
      searchForm: {
        clubName: '',
        status: ''
      },
      clubs: [],
      loading: false,
      userInfo: {},
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E',
      logoDialogVisible: false,
      currentLogo: ''
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadMyClubs()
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
    loadMyClubs() {
      if (!this.userInfo.userId) {
        return
      }

      this.loading = true
      const params = {
        userId: this.userInfo.userId,
        clubName: this.searchForm.clubName || null,
        status: this.searchForm.status || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getMyClubs(params)
        .then(response => {
          if (response.data.success) {
            this.clubs = response.data.data.clubs || []
            this.total = response.data.data.total || 0
          } else {
            this.$message.error('加载我成立的板块列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载我成立的板块列表异常')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadMyClubs()
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        status: ''
      }
      this.pageNumber = 1
      this.loadMyClubs()
    },
    handlePageChange() {
      this.loadMyClubs()
    },
    handlePageSizeChange() {
      this.pageNumber = 1
      this.loadMyClubs()
    },
    handleViewDetail(club) {
      this.$router.push(`/clubManager/clubDetail/${club.id}`)
    },
    handleViewLogo(logo) {
      if (logo) {
        this.currentLogo = logo
        this.logoDialogVisible = true
      }
    },
    getStatusTagType(status) {
      const statusMap = {
        '正常': 'success',
        '暂停': 'warning',
        '注销': 'danger',
        '审核中': 'info'
      }
      return statusMap[status] || 'info'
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
    }
  }
}
</script>

<style scoped>
.my-clubs-container {
  padding: 30px 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
}

.page-header {
  background: white;
  border-radius: 12px;
  padding: 30px 40px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.header-content {
  max-width: 100%;
}

.header-title {
  font-size: 28px;
  font-weight: 600;
  color: #1e3a8a;
  margin: 0 0 12px 0;
}

.header-description {
  font-size: 15px;
  color: #666;
  line-height: 1.8;
  margin: 0;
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

/* 板块网格 */
.club-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 25px;
}

.no-data {
  grid-column: 1 / -1;
  text-align: center;
  padding: 60px 20px;
  color: #909399;
  background: white;
  border-radius: 12px;
}

.no-data i {
  font-size: 48px;
  margin-bottom: 15px;
  opacity: 0.5;
}

.no-data p {
  font-size: 16px;
}

/* 板块卡片 */
.club-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.club-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-header {
  position: relative;
  height: 160px;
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

.club-card:hover .club-logo {
  transform: scale(1.05);
}

.club-status {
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

.club-name {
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

.club-category,
.club-description,
.club-founding-time,
.club-create-time {
  margin: 8px 0;
  font-size: 13px;
  color: #6b7280;
  display: flex;
  align-items: flex-start;
  gap: 6px;
}

.club-description {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.club-category i,
.club-description i,
.club-founding-time i,
.club-create-time i {
  color: #3b82f6;
  margin-top: 2px;
  flex-shrink: 0;
}

.card-footer {
  padding: 12px 15px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.card-footer >>> .el-button {
  flex: 1;
  font-size: 12px;
  min-width: 80px;
}

/* 分页 */
.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .club-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .my-clubs-container {
    padding: 15px 10px;
  }

  .search-section {
    padding: 15px 10px;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form >>> .el-input,
  .search-form >>> .el-select {
    width: 100%;
  }

  .club-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 15px;
  }

  .club-card {
    border-radius: 8px;
  }

  .card-header {
    height: 120px;
  }

  .card-body {
    padding: 12px;
  }

  .club-name {
    font-size: 14px;
    margin-bottom: 8px;
  }

  .club-category,
  .club-description,
  .club-founding-time,
  .club-create-time {
    font-size: 12px;
    margin: 6px 0;
  }

  .card-footer {
    padding: 10px 12px;
  }

  .card-footer >>> .el-button {
    flex: 1;
    min-width: 70px;
    font-size: 11px;
  }
}
</style>


