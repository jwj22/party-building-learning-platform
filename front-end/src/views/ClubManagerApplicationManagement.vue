<template>
  <div class="club-application-management">
    <!-- 页面Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          申请入团审批
        </h2>
        <p class="header-description">
          管理学生申请加入您管理的板块的审批流程。您可以查看所有待审核的申请，对申请进行通过或拒绝操作。审批通过后，学生将正式成为板块成员。
        </p>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="板块名称">
          <el-input v-model="searchForm.clubName" placeholder="请输入板块名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input v-model="searchForm.studentName" placeholder="请输入学生姓名" clearable></el-input>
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
      <el-table-column prop="clubName" label="板块名称" min-width="150"></el-table-column>
      <el-table-column prop="studentName" label="学生姓名" min-width="100"></el-table-column>
      <el-table-column prop="studentIdNo" label="学号" min-width="120"></el-table-column>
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
      <el-table-column label="操作" min-width="200" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="success" @click="handleApprove(scope.row)" v-if="scope.row.status === '待审核'">通过</el-button>
          <el-button size="small" type="danger" @click="handleReject(scope.row)" v-if="scope.row.status === '待审核'">拒绝</el-button>
          <span v-else style="color: #999;">已处理</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        @size-change="handlePageSizeChange"
        @current-change="handlePageChange"
        :current-page.sync="pageNumber"
        :page-sizes="[10, 20, 50, 100]"
        :page-size.sync="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
    </div>
  </div>
</template>

<script>
import { getClubManagerApplicationList, approveClubManagerApplication, rejectClubManagerApplication } from '@/api/clubApplication'

export default {
  name: 'ClubManagerApplicationManagement',
  data() {
    return {
      searchForm: {
        clubName: '',
        studentName: '',
        status: ''
      },
      applicationList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      userInfo: {}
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
      }
    },
    loadApplicationList() {
      this.isLoading = true
      const params = {
        presidentId: this.userInfo.userId,
        clubName: this.searchForm.clubName || null,
        studentName: this.searchForm.studentName || null,
        status: this.searchForm.status || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getClubManagerApplicationList(params)
        .then(response => {
          if (response.data.success) {
            this.applicationList = response.data.data.applications
            this.total = response.data.data.total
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
      this.pageNumber = 1
      this.loadApplicationList()
    },
    handleReset() {
      this.searchForm = {
        clubName: '',
        studentName: '',
        status: ''
      }
      this.pageNumber = 1
      this.loadApplicationList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadApplicationList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadApplicationList()
    },
    handleApprove(row) {
      this.$confirm('确定要通过该申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          approveClubManagerApplication(row.id, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('审批通过成功')
                this.loadApplicationList()
              } else {
                this.$message.error(response.data.message || '审批通过失败')
              }
            })
            .catch(error => {
              this.$message.error('审批通过异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleReject(row) {
      this.$confirm('确定要拒绝该申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          rejectClubManagerApplication(row.id, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('审批拒绝成功')
                this.loadApplicationList()
              } else {
                this.$message.error(response.data.message || '审批拒绝失败')
              }
            })
            .catch(error => {
              this.$message.error('审批拒绝异常')
              console.error(error)
            })
        })
        .catch(() => {})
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
    }
  }
}
</script>

<style scoped>
.club-application-management {
  padding: 0;
}

.page-header {
  background: white;
  border-radius: 12px;
  padding: 30px 40px;
  margin: 20px 20px 20px 20px;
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

.search-form-wrapper {
  background: #f9fafb;
  padding: 20px;
  border-radius: 8px;
  margin: 0 20px 20px 20px;
}

.search-form {
  margin: 0;
}

.action-buttons {
  margin-bottom: 20px;
}

.club-application-management >>> .el-table {
  margin: 0 20px;
}

.pagination-wrapper {
  margin: 20px 20px 20px 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

