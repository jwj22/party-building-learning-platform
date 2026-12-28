<template>
  <div class="student-application-list">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          申请详情
        </h2>
        <p class="header-description">
          查看您提交的所有党员发展申请记录，包括申请状态、申请时间、审核时间等信息。您可以查看申请详情，了解审核进度。
        </p>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="板块名称">
          <el-input v-model="searchForm.clubName" placeholder="请输入板块名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="申请状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" value="待审核"></el-option>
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

    <!-- 申请列表 -->
    <el-table :data="applicationList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column label="板块logo" min-width="100">
        <template slot-scope="scope">
          <div class="logo-preview" v-if="scope.row.logo">
            <img :src="scope.row.logo" :alt="scope.row.clubName" @click="handleViewImage(scope.row.logo)">
          </div>
          <div v-else class="logo-placeholder">暂无logo</div>
        </template>
      </el-table-column>
      <el-table-column prop="clubName" label="板块名称" min-width="150"></el-table-column>
      <el-table-column prop="status" label="申请状态" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="applyTime" label="申请时间" min-width="160">
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.applyTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="reviewTime" label="审核时间" min-width="160">
        <template slot-scope="scope">
          {{ scope.row.reviewTime ? formatDateTime(scope.row.reviewTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleViewDetail(scope.row)">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 空状态 -->
    <div v-if="applicationList.length === 0 && !isLoading" class="no-data">
      <i class="el-icon-document"></i>
      <p>暂无申请记录</p>
    </div>

    <!-- 图片查看对话框 -->
    <el-dialog
      title="查看图片"
      :visible.sync="imageDialogVisible"
      width="600px"
    >
      <div class="image-viewer">
        <img :src="currentImage" :alt="currentImage" style="max-width: 100%; max-height: 500px;">
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMyApplications } from '@/api/studentClub'

export default {
  name: 'StudentApplicationList',
  data() {
    return {
      searchForm: {
        clubName: '',
        status: ''
      },
      applicationList: [],
      isLoading: false,
      userInfo: {},
      imageDialogVisible: false,
      currentImage: ''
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
      getMyApplications(this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            let applications = response.data.data || []
            
            // 前端筛选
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
      this.loadApplicationList()
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        status: ''
      }
      this.loadApplicationList()
    },
    handleViewDetail(row) {
      this.$router.push({
        name: 'StudentClubDetail',
        params: { clubId: row.clubId }
      })
    },
    getStatusTagType(status) {
      const statusMap = {
        '待审核': 'warning',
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
    handleViewImage(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
    }
  }
}
</script>

<style scoped>
.student-application-list {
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

.el-table {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.no-data {
  text-align: center;
  padding: 80px 20px;
  color: #909399;
  background: white;
  border-radius: 12px;
  margin-top: 20px;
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

.logo-preview {
  width: 80px;
  height: 80px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
}

.logo-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.logo-placeholder {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.image-viewer {
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .student-application-list {
    padding: 15px 10px;
  }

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
}
</style>

