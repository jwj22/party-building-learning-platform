<template>
  <div class="club-application-management">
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

    <!-- 新增：审核拒绝对话框 -->
    <el-dialog
      title="审核拒绝"
      :visible.sync="rejectDialogVisible"
      width="500px"
      @close="handleRejectDialogClose"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因（5-500字符）"
            maxlength="500"
            show-word-limit
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleConfirmReject" :loading="rejectLoading">确定拒绝</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getClubApplicationList, approveClubApplication, rejectClubApplication } from '@/api/clubApplication'

export default {
  name: 'ClubApplicationManagement',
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
      userInfo: {},
      // 新增：拒绝相关状态
      rejectDialogVisible: false, // 拒绝对话框显隐
      rejectForm: {
        currentId: null, // 当前要拒绝的申请ID
        rejectReason: '' // 拒绝原因
      },
      rejectRules: { // 拒绝原因校验规则
        rejectReason: [
          { required: true, message: '请输入拒绝原因', trigger: 'blur' },
          { min: 5, max: 500, message: '拒绝原因长度在 5 到 500 个字符', trigger: 'blur' }
        ]
      },
      rejectLoading: false // 拒绝操作加载状态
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
        clubName: this.searchForm.clubName || null,
        studentName: this.searchForm.studentName || null,
        status: this.searchForm.status || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getClubApplicationList(params)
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
          approveClubApplication(row.id, this.userInfo.userId)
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
    // 改造：打开拒绝对话框（替代原有的直接确认）
    handleReject(row) {
      this.rejectForm.currentId = row.id // 存储当前申请ID
      this.rejectForm.rejectReason = '' // 清空历史原因
      this.rejectDialogVisible = true // 打开对话框
    },
    // 新增：确认拒绝（校验+调用接口）
    handleConfirmReject() {
      this.$refs.rejectForm.validate(valid => {
        if (!valid) return false // 校验失败则返回

        this.rejectLoading = true // 开启加载状态
        // 调用拒绝接口：传入申请ID、审核人ID、拒绝原因
        rejectClubApplication(this.rejectForm.currentId, this.userInfo.userId, this.rejectForm.rejectReason)
          .then(response => {
            if (response.data.success) {
              this.$message.success('审批拒绝成功')
              this.rejectDialogVisible = false // 关闭对话框
              this.loadApplicationList() // 刷新列表
            } else {
              this.$message.error(response.data.message || '审批拒绝失败')
            }
          })
          .catch(error => {
            this.$message.error('审批拒绝异常')
            console.error(error)
          })
          .finally(() => {
            this.rejectLoading = false // 关闭加载状态
          })
      })
    },
    // 新增：关闭对话框时重置表单
    handleRejectDialogClose() {
      this.$refs.rejectForm.clearValidate() // 清空校验提示
      this.rejectForm = {
        currentId: null,
        rejectReason: ''
      }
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
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.search-form-wrapper {
  background: #f9fafb;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.search-form {
  margin: 0;
}

.action-buttons {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>