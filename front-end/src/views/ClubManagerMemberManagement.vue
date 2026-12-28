<template>
  <div class="club-member-management">
    <!-- 页面Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          板块成员管理
        </h2>
        <p class="header-description">
          管理您管理的板块的所有成员信息。您可以查看成员列表、搜索成员、查看成员详情。成员包括负责人和普通成员两种角色。
        </p>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="学号">
          <el-input v-model="searchForm.studentIdNo" placeholder="请输入学号" clearable></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.studentName" placeholder="请输入姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="成员角色">
          <el-select v-model="searchForm.role" placeholder="请选择角色" clearable>
            <el-option label="负责人" value="负责人"></el-option>
            <el-option label="普通成员" value="普通成员"></el-option>
          </el-select>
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

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 成员列表 -->
    <el-table :data="memberList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="studentIdNo" label="学号" min-width="120"></el-table-column>
      <el-table-column prop="studentName" label="姓名" min-width="100"></el-table-column>
      <el-table-column prop="className" label="班级" min-width="120"></el-table-column>
      <el-table-column prop="major" label="专业" min-width="150"></el-table-column>
      <el-table-column prop="role" label="成员角色" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.role === '负责人' ? 'warning' : 'info'">
            {{ scope.row.role }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="申请状态" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="joinTime" label="加入时间" min-width="160">
        <template slot-scope="scope">
          {{ scope.row.joinTime ? formatDateTime(scope.row.joinTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="clubName" label="所属板块" min-width="150"></el-table-column>
      <el-table-column label="操作" min-width="280" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="small" type="success" @click="handleApprove(scope.row)" v-if="scope.row.status === '待审核'">通过</el-button>
          <el-button size="small" type="danger" @click="handleReject(scope.row)" v-if="scope.row.status === '待审核'">拒绝</el-button>
          <el-button size="small" type="danger" @click="handleRemove(scope.row)" v-if="scope.row.status === '已通过'">移除成员</el-button>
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

    <!-- 查看详情对话框 -->
    <el-dialog
      title="成员详情"
      :visible.sync="viewDialogVisible"
      width="600px"
    >
      <el-form label-width="100px">
        <el-form-item label="学号">
          <span>{{ viewData.studentIdNo || '-' }}</span>
        </el-form-item>
        <el-form-item label="姓名">
          <span>{{ viewData.studentName || '-' }}</span>
        </el-form-item>
        <el-form-item label="班级">
          <span>{{ viewData.className || '-' }}</span>
        </el-form-item>
        <el-form-item label="专业">
          <span>{{ viewData.major || '-' }}</span>
        </el-form-item>
        <el-form-item label="成员角色">
          <el-tag :type="viewData.role === '负责人' ? 'warning' : 'info'">
            {{ viewData.role || '-' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="申请状态">
          <el-tag :type="getStatusTagType(viewData.status)">
            {{ viewData.status || '-' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="加入时间">
          <span>{{ viewData.joinTime ? formatDateTime(viewData.joinTime) : '-' }}</span>
        </el-form-item>
        <el-form-item label="申请时间">
          <span>{{ viewData.applyTime ? formatDateTime(viewData.applyTime) : '-' }}</span>
        </el-form-item>
        <el-form-item label="审核时间">
          <span>{{ viewData.reviewTime ? formatDateTime(viewData.reviewTime) : '-' }}</span>
        </el-form-item>
        <el-form-item label="所属板块">
          <span>{{ viewData.clubName || '-' }}</span>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { getMemberList, removeMember, exportMemberList } from '@/api/clubMember'
import { approveClubManagerApplication, rejectClubManagerApplication } from '@/api/clubApplication'

export default {
  name: 'ClubManagerMemberManagement',
  data() {
    return {
      searchForm: {
        studentIdNo: '',
        studentName: '',
        role: '',
        status: ''
      },
      memberList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      userInfo: {},
      viewDialogVisible: false,
      viewData: {}
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadMemberList()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },
    loadMemberList() {
      this.isLoading = true
      const params = {
        presidentId: this.userInfo.userId,
        studentIdNo: this.searchForm.studentIdNo || null,
        studentName: this.searchForm.studentName || null,
        role: this.searchForm.role || null,
        status: this.searchForm.status || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getMemberList(params)
        .then(response => {
          if (response.data.success) {
            this.memberList = response.data.data.members
            this.total = response.data.data.total
          } else {
            this.$message.error('加载成员列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载成员列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadMemberList()
    },
    handleReset() {
      this.searchForm = {
        studentIdNo: '',
        studentName: '',
        role: '',
        status: ''
      }
      this.pageNumber = 1
      this.loadMemberList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadMemberList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadMemberList()
    },
    handleView(row) {
      this.viewData = { ...row }
      this.viewDialogVisible = true
    },
    handleApprove(row) {
      this.$confirm('确定要通过该申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          approveClubManagerApplication(row.applicationId, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('审批通过成功')
                this.loadMemberList()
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
          rejectClubManagerApplication(row.applicationId, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('审批拒绝成功')
                this.loadMemberList()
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
    handleRemove(row) {
      this.$confirm('确定要移除该成员吗？移除后该成员将不再是板块成员。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          removeMember(row.clubId, row.studentId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('移除成员成功')
                this.loadMemberList()
              } else {
                this.$message.error(response.data.message || '移除成员失败')
              }
            })
            .catch(error => {
              this.$message.error('移除成员异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleExport() {
      const params = {
        presidentId: this.userInfo.userId,
        studentIdNo: this.searchForm.studentIdNo || null,
        studentName: this.searchForm.studentName || null,
        role: this.searchForm.role || null,
        status: this.searchForm.status || null
      }

      this.$message.info('正在导出，请稍候...')

      exportMemberList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'member_list.xlsx')
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          this.$message.success('导出成功')
        })
        .catch(error => {
          this.$message.error('导出失败')
          console.error(error)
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
    }
  }
}
</script>

<style scoped>
.club-member-management {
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
  margin: 0 20px 20px 20px;
}

.club-member-management >>> .el-table {
  margin: 0 20px;
}

.pagination-wrapper {
  margin: 20px 20px 20px 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

