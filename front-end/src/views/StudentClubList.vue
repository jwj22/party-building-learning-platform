<template>
  <div class="club-list-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          板块一览
        </h2>
        <p class="header-description">
          浏览和搜索所有可加入的板块，支持按板块名称、分类和负责人筛选。您可以查看板块详情并申请加入感兴趣的板块。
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
            v-model="searchForm.categoryId"
            placeholder="板块分类"
            clearable
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.categoryName"
              :value="category.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-input
            v-model="searchForm.presidentName"
            placeholder="负责人名称..."
            clearable
            @keyup.enter="handleSearch"
          ></el-input>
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
        <i class="el-icon-search"></i>
        <p>暂无板块数据</p>
      </div>
      <div v-for="club in clubs" :key="club.id" class="club-card">
        <div class="card-header">
          <img :src="club.logo || defaultLogo" :alt="club.clubName" class="club-logo">
          <div class="club-status">
            <el-tag type="success" size="small">正常</el-tag>
          </div>
        </div>
        <div class="card-body">
          <h3 class="club-name">{{ club.clubName }}</h3>
          <p class="club-category">
            <i class="el-icon-tag"></i>
            {{ club.categoryName }}
          </p>
          <p class="club-president">
            <i class="el-icon-user"></i>
            负责人：{{ club.presidentName }}
          </p>
          <p class="club-description">{{ truncateText(club.description, 50) }}</p>
        </div>
        <div class="card-footer">
          <el-button type="primary" size="small" @click="handleViewDetail(club)">
            <i class="el-icon-info"></i>查看详情
          </el-button>
          <el-button
            type="success"
            size="small"
            @click="handleApply(club)"
            :disabled="isAlreadyApplied(club.id)"
          >
            <i class="el-icon-plus"></i>
            {{ isAlreadyApplied(club.id) ? '已申请' : '加入板块' }}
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
        :page-sizes="[12, 24, 36, 48]"
        :page-size.sync="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>

  </div>
</template>

<script>
import { getClubList, getClubDetail, applyForClub, getMyApplications } from '@/api/studentClub'
import { getClubCategoryList } from '@/api/clubCategory'

export default {
  name: 'StudentClubList',
  data() {
    return {
      searchForm: {
        clubName: '',
        categoryId: null,
        presidentName: ''
      },
      clubs: [],
      categories: [],
      pageNumber: 1,
      pageSize: 12,
      total: 0,
      loading: false,
      userInfo: {},
      myApplications: [],
      defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E'
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadCategories()
    this.loadClubList()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
        this.loadMyApplications()
      }
    },
    loadCategories() {
      getClubCategoryList({ keyword: '', pageNumber: 1, pageSize: 100 })
        .then(response => {
          if (response.data.success) {
            this.categories = response.data.data.categories || []
          }
        })
        .catch(error => {
          console.error('加载分类失败:', error)
        })
    },
    loadClubList() {
      this.loading = true
      const params = {
        clubName: this.searchForm.clubName || null,
        categoryId: this.searchForm.categoryId || null,
        presidentName: this.searchForm.presidentName || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getClubList(params)
        .then(response => {
          if (response.data.success) {
            this.clubs = response.data.data.clubs || []
            this.total = response.data.data.total || 0
          } else {
            this.$message.error('加载板块列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载板块列表异常')
          console.error(error)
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
    handleSearch() {
      this.pageNumber = 1
      this.loadClubList()
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        categoryId: null,
        presidentName: ''
      }
      this.pageNumber = 1
      this.loadClubList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadClubList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadClubList()
    },
    handleViewDetail(club) {
      this.$router.push({
        name: 'StudentClubDetail',
        params: { clubId: club.id }
      })
    },
    handleApply(club) {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }

      this.$confirm('确定要申请加入此板块吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      })
        .then(() => {
          this.submitApplication(club.id)
        })
        .catch(() => {})
    },
    submitApplication(clubId) {
      applyForClub(clubId, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.$message.success('申请提交成功，请等待负责人审核')
            this.detailDialogVisible = false
            this.loadMyApplications()
            this.loadClubList()
          } else {
            this.$message.error(response.data.message || '申请提交失败')
          }
        })
        .catch(error => {
          this.$message.error('申请提交异常')
          console.error(error)
        })
    },
    isAlreadyApplied(clubId) {
      return this.myApplications.some(app => app.clubId === clubId && app.status !== '已拒绝')
    },
    truncateText(text, length) {
      if (!text) return ''
      return text.length > length ? text.substring(0, length) + '...' : text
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
    }
  }
}
</script>

<style scoped>
.club-list-container {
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

/* 板块网格 */
.club-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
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
.club-president {
  margin: 8px 0;
  font-size: 13px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 6px;
}

.club-category i,
.club-president i {
  color: #3b82f6;
}

.club-description {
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

/* 响应式设计 */
@media (max-width: 1200px) {
  .club-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 20px;
  }

  .detail-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .detail-logo {
    width: 120px;
    height: 120px;
  }
}

@media (max-width: 768px) {
  .club-list-container {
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
  .club-president {
    font-size: 12px;
    margin: 6px 0;
  }

  .club-description {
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

  .detail-logo {
    width: 100px;
    height: 100px;
  }

  .club-detail-dialog >>> .el-dialog {
    width: 95% !important;
  }
}
</style>

