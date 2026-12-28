<template>
  <div class="my-clubs-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          我的板块
        </h2>
        <p class="header-description">
          查看您已加入的所有板块，包括板块信息、您在板块中的角色、加入时间等。您可以查看板块详情、退出板块，如果是负责人还可以进入管理入口。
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
      <div v-if="filteredClubs.length === 0" class="no-data">
        <i class="el-icon-folder-opened"></i>
        <p>暂无已加入的板块</p>
      </div>
      <div v-for="club in filteredClubs" :key="club.id" class="club-card">
        <div class="card-header">
          <img :src="club.logo || defaultLogo" :alt="club.clubName" class="club-logo">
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
          <p class="club-president">
            <i class="el-icon-user"></i>
            负责人：{{ club.presidentName }}
          </p>
          <p class="club-role">
            <i class="el-icon-star-on"></i>
            <el-tag :type="isPresident(club) ? 'warning' : 'info'" size="small">
              {{ isPresident(club) ? '负责人' : '普通成员' }}
            </el-tag>
          </p>
          <p class="club-join-time">
            <i class="el-icon-time"></i>
            加入时间：{{ formatDateTime(club.joinTime) }}
          </p>
        </div>
        <div class="card-footer">
          <el-button type="primary" size="small" @click="handleViewDetail(club)">
            <i class="el-icon-info"></i>查看详情
          </el-button>
          <el-button
            v-if="isPresident(club)"
            type="warning"
            size="small"
            @click="handleManage(club)"
          >
            <i class="el-icon-setting"></i>管理入口
          </el-button>
          <el-button
            v-if="!isPresident(club)"
            type="danger"
            size="small"
            @click="handleQuit(club)"
          >
            <i class="el-icon-remove"></i>退出板块
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getMyClubs, quitClub } from '@/api/studentClub'

export default {
  name: 'StudentMyClubs',
  data() {
    return {
      searchForm: {
        clubName: '',
        status: ''
      },
      clubs: [],
      loading: false,
      userInfo: {},
      defaultLogo: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 200 200%22%3E%3Crect fill=%22%23f0f0f0%22 width=%22200%22 height=%22200%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E板块logo%3C/text%3E%3C/svg%3E'
    }
  },
  computed: {
    filteredClubs() {
      let result = this.clubs
      
      if (this.searchForm.clubName) {
        result = result.filter(club => 
          club.clubName && club.clubName.includes(this.searchForm.clubName)
        )
      }
      
      if (this.searchForm.status) {
        result = result.filter(club => club.status === this.searchForm.status)
      }
      
      return result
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
      getMyClubs(this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.clubs = response.data.data || []
          } else {
            this.$message.error('加载我的板块列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载我的板块列表异常')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      // 前端筛选，无需重新请求
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        status: ''
      }
    },
    handleViewDetail(club) {
      this.$router.push({
        name: 'StudentClubDetail',
        params: { clubId: club.id }
      })
    },
    handleManage(club) {
      this.$message.info('管理功能开发中，敬请期待')
    },
    handleQuit(club) {
      this.$confirm('确定要退出此板块吗？退出后将无法参与该板块的活动。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          this.quitClub(club.id)
        })
        .catch(() => {})
    },
    quitClub(clubId) {
      quitClub(clubId, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.$message.success('退出板块成功')
            this.loadMyClubs()
          } else {
            this.$message.error(response.data.message || '退出板块失败')
          }
        })
        .catch(error => {
          this.$message.error('退出板块异常')
          console.error(error)
        })
    },
    isPresident(club) {
      return club.presidentId && club.presidentId === this.userInfo.userId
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
.club-president,
.club-role,
.club-join-time {
  margin: 8px 0;
  font-size: 13px;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 6px;
}

.club-category i,
.club-president i,
.club-role i,
.club-join-time i {
  color: #3b82f6;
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
  .club-president,
  .club-role,
  .club-join-time {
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

