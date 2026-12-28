<template>
  <div class="club-establishment-management">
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
        <el-form-item label="申请时间范围">
          <el-date-picker
            v-model="searchForm.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="yyyy-MM-dd HH:mm:ss"
            value-format="yyyy-MM-dd HH:mm:ss"
          ></el-date-picker>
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

    <!-- 申请列表 -->
    <el-table :data="applicationList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column prop="clubName" label="板块名称" min-width="150"></el-table-column>
      <el-table-column prop="categoryName" label="板块分类" min-width="120"></el-table-column>
      <el-table-column label="板块logo" min-width="100">
        <template slot-scope="scope">
          <img v-if="scope.row.logo" :src="scope.row.logo" alt="logo" style="width: 50px; height: 50px; object-fit: cover; cursor: pointer;" @click="handleViewLogo(scope.row.logo)">
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="板块简介" min-width="200" show-overflow-tooltip></el-table-column>
      <el-table-column prop="foundingTime" label="成立时间" min-width="120">
        <template slot-scope="scope">
          {{ scope.row.foundingTime ? formatDate(scope.row.foundingTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="presidentPhone" label="负责人电话" min-width="120"></el-table-column>
      <el-table-column prop="studentName" label="发起人" min-width="100"></el-table-column>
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
      <el-table-column label="操作" min-width="280" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="small" type="success" @click="handleApprove(scope.row)" v-if="scope.row.status === '审核中'">审核通过</el-button>
          <el-button size="small" type="danger" @click="handleReject(scope.row)" v-if="scope.row.status === '审核中'">审核拒绝</el-button>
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
      title="申请详情"
      :visible.sync="viewDialogVisible"
      width="800px"
      :show-close="true"
    >
      <div class="view-detail">
        <el-form label-width="120px">
          <el-form-item label="申请ID">
            <span>{{ viewData.id }}</span>
          </el-form-item>
          <el-form-item label="板块名称">
            <span>{{ viewData.clubName || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块分类">
            <span>{{ viewData.categoryName || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块logo">
            <img v-if="viewData.logo" :src="viewData.logo" alt="logo" style="width: 150px; height: 150px; object-fit: cover; cursor: pointer;" @click="handleViewLogo(viewData.logo)">
            <span v-else>-</span>
          </el-form-item>
          <el-form-item label="板块简介">
            <div style="max-height: 100px; overflow-y: auto; white-space: pre-wrap;">{{ viewData.description || '-' }}</div>
          </el-form-item>
          <el-form-item label="成立时间">
            <span>{{ viewData.foundingTime ? formatDate(viewData.foundingTime) : '-' }}</span>
          </el-form-item>
          <el-form-item label="负责人联系电话">
            <span>{{ viewData.presidentPhone || '-' }}</span>
          </el-form-item>
          <el-form-item label="发起人">
            <span>{{ viewData.studentName || '-' }}</span>
          </el-form-item>
          <el-form-item label="学号">
            <span>{{ viewData.studentIdNo || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块宗旨">
            <span>{{ viewData.purpose || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块章程">
            <div style="max-height: 200px; overflow-y: auto; white-space: pre-wrap;">{{ viewData.constitution || '-' }}</div>
          </el-form-item>
          <el-form-item label="发起人信息">
            <span>{{ viewData.founderInfo || '-' }}</span>
          </el-form-item>
          <el-form-item label="指导老师信息">
            <span>{{ viewData.advisorInfo || '-' }}</span>
          </el-form-item>
          <el-form-item label="板块活动计划">
            <div style="max-height: 200px; overflow-y: auto; white-space: pre-wrap;">{{ viewData.activityPlan || '-' }}</div>
          </el-form-item>
          <el-form-item label="申请状态">
            <el-tag :type="getStatusTagType(viewData.status)">
              {{ viewData.status }}
            </el-tag>
          </el-form-item>
          <el-form-item label="申请时间">
            <span>{{ formatDateTime(viewData.applyTime) }}</span>
          </el-form-item>
          <el-form-item label="审核时间">
            <span>{{ viewData.reviewTime ? formatDateTime(viewData.reviewTime) : '-' }}</span>
          </el-form-item>
          <el-form-item label="拒绝原因" v-if="viewData.status === '已拒绝'">
            <span>{{ viewData.rejectReason || '-' }}</span>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>

    <!-- 审核拒绝对话框 -->
    <el-dialog
      title="审核拒绝"
      :visible.sync="rejectDialogVisible"
      width="500px"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因"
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
import { getAdminClubEstablishmentApplicationList, getAdminClubEstablishmentApplicationDetail, approveClubEstablishmentApplication, rejectClubEstablishmentApplication, exportClubEstablishmentApplicationList } from '@/api/clubEstablishment'

export default {
  name: 'AdminClubEstablishmentManagement',
  data() {
    return {
      searchForm: {
        clubName: '',
        status: '',
        timeRange: []
      },
      applicationList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      userInfo: {},
      viewDialogVisible: false,
      viewData: {},
      rejectDialogVisible: false,
      rejectForm: {
        rejectReason: ''
      },
      rejectRules: {
        rejectReason: [
          { required: true, message: '请输入拒绝原因', trigger: 'blur' },
          { min: 5, max: 500, message: '拒绝原因长度在 5 到 500 个字符', trigger: 'blur' }
        ]
      },
      rejectLoading: false,
      currentRejectApplication: null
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
        status: this.searchForm.status || null,
        applyTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        applyTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getAdminClubEstablishmentApplicationList(params)
        .then(response => {
          if (response.data.success) {
            this.applicationList = response.data.data.applications
            this.total = response.data.data.total
          } else {
            this.$message.error(response.data.message || '加载申请列表失败')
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
        status: '',
        timeRange: []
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
    handleView(row) {
      getAdminClubEstablishmentApplicationDetail(row.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data
            this.viewDialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取申请详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取申请详情异常')
          console.error(error)
        })
    },
    handleApprove(row) {
      this.$confirm('确定要通过该申请吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          approveClubEstablishmentApplication(row.id, this.userInfo.userId)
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
      this.currentRejectApplication = row
      this.rejectForm.rejectReason = ''
      this.rejectDialogVisible = true
    },
    handleConfirmReject() {
      this.$refs.rejectForm.validate(valid => {
        if (!valid) {
          return false
        }

        this.rejectLoading = true
        rejectClubEstablishmentApplication(this.currentRejectApplication.id, this.userInfo.userId, this.rejectForm.rejectReason)
          .then(response => {
            if (response.data.success) {
              this.$message.success('审批拒绝成功')
              this.rejectDialogVisible = false
              this.loadApplicationList()
            } else {
              this.$message.error(response.data.message || '审批拒绝失败')
            }
          })
          .catch(error => {
            this.$message.error('审批拒绝异常')
            console.error(error)
          })
          .finally(() => {
            this.rejectLoading = false
          })
      })
    },
    handleExport() {
      const params = {
        clubName: this.searchForm.clubName || null,
        status: this.searchForm.status || null,
        applyTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        applyTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null
      }

      this.$message.info('正在导出，请稍候...')

      exportClubEstablishmentApplicationList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'club_establishment_application_list.xlsx')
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
    handleViewLogo(logoUrl) {
      if (logoUrl) {
        window.open(logoUrl, '_blank')
      }
    }
  }
}
</script>

<style scoped>
.club-establishment-management {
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

.view-detail {
  padding: 20px 0;
}

.view-detail >>> .el-form-item {
  margin-bottom: 20px;
}

.view-detail >>> .el-form-item__label {
  font-weight: 500;
}
</style>

