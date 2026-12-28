<template>
  <div class="student-activity-participant-list">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          活动申请记录
        </h2>
        <p class="header-description">
          查看您提交的所有活动申请记录，包括申请状态、申请时间、审核时间等信息。您可以查看活动详情，了解审核进度。
        </p>
      </div>
    </div>

    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.activityName" placeholder="请输入活动名称" clearable></el-input>
        </el-form-item>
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
    <el-table :data="participantList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column label="活动海报" min-width="120">
        <template slot-scope="scope">
          <div class="posters-preview" v-if="scope.row.posters && getPosterList(scope.row.posters).length > 0">
            <div class="poster-stack" @click="handleViewPosters(scope.row.posters)">
              <img
                v-for="(poster, index) in getPosterList(scope.row.posters).slice(0, 3)"
                :key="index"
                :src="poster"
                :alt="scope.row.activityName"
                :style="{ zIndex: 3 - index, marginLeft: index * 15 + 'px' }"
                class="poster-item"
              />
            </div>
          </div>
          <div v-else class="poster-placeholder">暂无海报</div>
        </template>
      </el-table-column>
      <el-table-column prop="activityName" label="活动名称" min-width="150"></el-table-column>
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
    <div v-if="participantList.length === 0 && !isLoading" class="no-data">
      <i class="el-icon-tickets"></i>
      <p>暂无申请记录</p>
    </div>

    <!-- 海报查看对话框 -->
    <el-dialog
      title="活动海报"
      :visible.sync="posterDialogVisible"
      width="800px"
      @close="handlePosterDialogClose"
    >
      <div class="poster-viewer">
        <div class="poster-viewer-content">
          <el-button
            class="poster-nav-btn prev-btn"
            icon="el-icon-arrow-left"
            circle
            @click="handlePrevPoster"
            :disabled="currentPosterIndex === 0"
          ></el-button>
          <div class="poster-image-wrapper">
            <img :src="currentPosterUrl" alt="活动海报" class="poster-image">
            <div class="poster-counter">{{ currentPosterIndex + 1 }} / {{ posterViewList.length }}</div>
          </div>
          <el-button
            class="poster-nav-btn next-btn"
            icon="el-icon-arrow-right"
            circle
            @click="handleNextPoster"
            :disabled="currentPosterIndex === posterViewList.length - 1"
          ></el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMyActivityParticipantList } from '@/api/activityParticipant'

export default {
  name: 'StudentActivityParticipantList',
  data() {
    return {
      searchForm: {
        activityName: '',
        clubName: '',
        status: ''
      },
      participantList: [],
      isLoading: false,
      userInfo: {},
      posterDialogVisible: false,
      posterViewList: [],
      currentPosterIndex: 0,
      currentPosterUrl: ''
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadParticipantList()
  },
  methods: {
    loadUserInfo() {
      var userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      } else {
        this.$router.push('/')
      }
    },
    loadParticipantList() {
      if (!this.userInfo.userId) {
        return
      }

      this.isLoading = true
      getMyActivityParticipantList(this.userInfo.userId)
        .then(function(response) {
          if (response.data.success) {
            var participants = response.data.data || []
            
            // 前端筛选
            if (this.searchForm.activityName) {
              participants = participants.filter(function(participant) {
                return participant.activityName && participant.activityName.includes(this.searchForm.activityName)
              }.bind(this))
            }
            if (this.searchForm.clubName) {
              participants = participants.filter(function(participant) {
                return participant.clubName && participant.clubName.includes(this.searchForm.clubName)
              }.bind(this))
            }
            if (this.searchForm.status) {
              participants = participants.filter(function(participant) {
                return participant.status === this.searchForm.status
              })
            }
            
            this.participantList = participants
          } else {
            this.$message.error('加载申请列表失败')
          }
        }.bind(this))
        .catch(function(error) {
          this.$message.error('加载申请列表异常')
          console.error(error)
        }.bind(this))
        .finally(function() {
          this.isLoading = false
        }.bind(this))
    },
    handleSearch() {
      this.loadParticipantList()
    },
    handleReset() {
      this.searchForm = {
        activityName: '',
        clubName: '',
        status: ''
      }
      this.loadParticipantList()
    },
    handleViewDetail(row) {
      this.$router.push({
        name: 'StudentActivityDetail',
        params: { activityId: row.activityId }
      })
    },
    getStatusTagType(status) {
      var statusMap = {
        '待审核': 'warning',
        '已通过': 'success',
        '已拒绝': 'danger'
      }
      return statusMap[status] || 'info'
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      var d = new Date(dateTime)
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
    getPosterList(posters) {
      if (!posters || posters.length === 0) {
        return []
      }
      return posters.split(',').filter(function(url) {
        return url && url.trim().length > 0
      })
    },
    handleViewPosters(posters, startIndex) {
      startIndex = startIndex || 0
      this.posterViewList = Array.isArray(posters) ? posters : this.getPosterList(posters)
      if (this.posterViewList.length === 0) {
        return
      }
      this.currentPosterIndex = startIndex >= 0 && startIndex < this.posterViewList.length ? startIndex : 0
      this.currentPosterUrl = this.posterViewList[this.currentPosterIndex]
      this.posterDialogVisible = true
    },
    handlePrevPoster() {
      if (this.currentPosterIndex > 0) {
        this.currentPosterIndex--
        this.currentPosterUrl = this.posterViewList[this.currentPosterIndex]
      }
    },
    handleNextPoster() {
      if (this.currentPosterIndex < this.posterViewList.length - 1) {
        this.currentPosterIndex++
        this.currentPosterUrl = this.posterViewList[this.currentPosterIndex]
      }
    },
    handlePosterDialogClose() {
      this.posterViewList = []
      this.currentPosterIndex = 0
      this.currentPosterUrl = ''
    }
  }
}
</script>

<style scoped>
.student-activity-participant-list {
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

.posters-preview {
  display: flex;
  align-items: center;
}

.poster-stack {
  position: relative;
  height: 80px;
  cursor: pointer;
}

.poster-item {
  position: absolute;
  width: 80px;
  height: 80px;
  border: 2px solid white;
  border-radius: 4px;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.poster-placeholder {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.poster-viewer {
  padding: 20px;
}

.poster-viewer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
}

.poster-image-wrapper {
  position: relative;
  max-width: 600px;
  max-height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.poster-image {
  max-width: 100%;
  max-height: 600px;
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.poster-counter {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 5px 15px;
  border-radius: 15px;
  font-size: 14px;
}

.poster-nav-btn {
  width: 50px;
  height: 50px;
  font-size: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .student-activity-participant-list {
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

