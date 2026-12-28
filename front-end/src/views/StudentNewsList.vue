<template>
  <div class="news-list-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          社团资讯
        </h2>
        <p class="header-description">
          浏览和搜索所有已发布的社团资讯，支持按社团、标题和时间范围筛选。您可以查看资讯详情，了解各社团的最新动态和活动信息。
        </p>
      </div>
    </div>

    <!-- 社团选择 -->
    <div class="club-select-section">
      <el-card shadow="never">
        <div slot="header" class="card-header">
          <span>选择社团</span>
        </div>
        <div class="club-tag-selector">
          <div
            class="club-tag"
            :class="{ active: selectedClubId === null }"
            @click="handleClubTagClick(null)"
          >
            <span class="club-name">全部</span>
          </div>
          <div
            v-for="club in clubList"
            :key="club.id"
            class="club-tag"
            :class="{ active: selectedClubId === club.id }"
            @click="handleClubTagClick(club.id)"
          >
            <span class="club-name">{{ club.clubName }}</span>
            <span class="club-category">{{ club.categoryName }}</span>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <el-card shadow="never">
        <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
          <el-form-item>
            <el-input
              v-model="searchForm.title"
              placeholder="搜索资讯标题..."
              clearable
              @keyup.enter="handleSearch"
              style="width: 250px"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-date-picker
              v-model="timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              format="yyyy-MM-dd HH:mm"
              value-format="yyyy-MM-dd HH:mm:ss"
              @change="handleTimeRangeChange"
              style="width: 350px"
            ></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
            <el-button @click="handleReset" icon="el-icon-refresh">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 资讯列表 -->
    <div class="news-list" v-loading="loading">
      <div v-if="newsList.length === 0" class="no-data">
        <i class="el-icon-document"></i>
        <p>暂无资讯数据</p>
      </div>
      <el-card
        v-for="news in newsList"
        :key="news.id"
        shadow="hover"
        class="news-card"
      >
        <div class="news-content">
          <div class="news-cover" v-if="news.coverImage">
            <img :src="news.coverImage" alt="封面图片" @click.stop="handleViewImage(news.coverImage)">
          </div>
          <div class="news-info">
            <h3 class="news-title">{{ news.title }}</h3>
            <div class="news-meta">
              <span class="meta-item">
                <i class="el-icon-user"></i>
                {{ news.publisherName || '-' }}
              </span>
              <span class="meta-item">
                <i class="el-icon-time"></i>
                {{ formatDateTime(news.publishTime) }}
              </span>
              <span class="meta-item">
                <el-tag :type="getStatusTagType(news.status)" size="small">
                  {{ news.status }}
                </el-tag>
              </span>
            </div>
            <p class="news-summary">{{ truncateText(news.content, 150) }}</p>
          </div>
        </div>
        <div class="news-footer">
          <el-button type="primary" size="small" @click.stop="handleView(news)">查看详情</el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="newsList.length > 0">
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

    <!-- 查看详情对话框 -->
    <el-dialog
      title="资讯详情"
      :visible.sync="viewDialogVisible"
      width="700px"
      :show-close="true"
    >
      <div class="view-detail">
        <div class="cover-image-section" v-if="viewData.coverImage">
          <img :src="viewData.coverImage" alt="封面图片" class="cover-image-large" @click="handleViewImage(viewData.coverImage)">
        </div>
        <el-form label-width="120px">
          <el-form-item label="所属社团">
            <span>{{ viewData.clubName || '-' }}</span>
          </el-form-item>
          <el-form-item label="资讯标题">
            <span>{{ viewData.title }}</span>
          </el-form-item>
          <el-form-item label="资讯内容">
            <div style="white-space: pre-wrap; word-break: break-word;">{{ viewData.content || '-' }}</div>
          </el-form-item>
          <el-form-item label="发布人">
            <span>{{ viewData.publisherName || '-' }}</span>
          </el-form-item>
          <el-form-item label="发布时间">
            <span>{{ formatDateTime(viewData.publishTime) }}</span>
          </el-form-item>
          <el-form-item label="状态">
            <el-tag :type="getStatusTagType(viewData.status)">
              {{ viewData.status }}
            </el-tag>
          </el-form-item>
          <el-form-item label="创建时间">
            <span>{{ formatDateTime(viewData.createTime) }}</span>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>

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
import { getStudentNewsList, getStudentNewsDetail } from '@/api/news'
import { getMyClubs } from '@/api/studentClub'

export default {
  name: 'StudentNewsList',
  data() {
    return {
      userInfo: {},
      clubList: [],
      selectedClubId: null,
      searchForm: {
        title: '',
        publishTimeBegin: '',
        publishTimeEnd: ''
      },
      timeRange: null,
      newsList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      loading: false,
      viewDialogVisible: false,
      imageDialogVisible: false,
      viewData: {},
      currentImage: ''
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadClubList()
    this.loadNewsList()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      } else {
        this.$message.error('未获取到用户信息，请重新登录')
        this.$router.push('/login')
      }
    },
    loadClubList() {
      if (!this.userInfo.userId) return
      getMyClubs(this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.clubList = response.data.data || []
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    handleClubTagClick(clubId) {
      this.selectedClubId = clubId
      this.pageNumber = 1
      this.loadNewsList()
    },
    loadNewsList() {
      this.loading = true
      const params = {
        title: this.searchForm.title || null,
        clubId: this.selectedClubId || null,
        publishTimeBegin: this.searchForm.publishTimeBegin || null,
        publishTimeEnd: this.searchForm.publishTimeEnd || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getStudentNewsList(params)
        .then(response => {
          if (response.data.success) {
            this.newsList = response.data.data.newsList || []
            this.total = response.data.data.total || 0
          } else {
            this.$message.error(response.data.message || '加载资讯列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载资讯列表异常')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadNewsList()
    },
    handleReset() {
      this.searchForm = {
        title: '',
        publishTimeBegin: '',
        publishTimeEnd: ''
      }
      this.timeRange = null
      this.selectedClubId = null
      this.pageNumber = 1
      this.loadNewsList()
    },
    handleTimeRangeChange(value) {
      if (value && value.length === 2) {
        this.searchForm.publishTimeBegin = value[0]
        this.searchForm.publishTimeEnd = value[1]
      } else {
        this.searchForm.publishTimeBegin = ''
        this.searchForm.publishTimeEnd = ''
      }
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadNewsList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadNewsList()
    },
    handleView(news) {
      getStudentNewsDetail(news.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data
            this.viewDialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取资讯详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取资讯详情异常')
          console.error(error)
        })
    },
    handleViewImage(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
    },
    getStatusTagType(status) {
      const typeMap = {
        '草稿': 'info',
        '已发布': 'success'
      }
      return typeMap[status] || 'info'
    },
    formatDateTime(date) {
      if (!date) return '-'
      const d = new Date(date)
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
    truncateText(text, maxLength) {
      if (!text) return ''
      if (text.length <= maxLength) return text
      return text.substring(0, maxLength) + '...'
    }
  }
}
</script>

<style scoped>
.news-list-container {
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

.club-select-section {
  margin-bottom: 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.club-tag-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.club-tag {
  display: flex;
  flex-direction: column;
  padding: 12px 20px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
  min-width: 150px;
}

.club-tag:hover {
  border-color: #3b82f6;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.15);
}

.club-tag.active {
  border-color: #3b82f6;
  background: #eff6ff;
}

.club-name {
  font-weight: 600;
  font-size: 15px;
  color: #1f2937;
  margin-bottom: 4px;
}

.club-category {
  font-size: 12px;
  color: #6b7280;
}

.search-section {
  margin-bottom: 20px;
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

.news-list {
  margin-bottom: 30px;
}

.no-data {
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

.news-card {
  margin-bottom: 15px;
  transition: all 0.3s ease;
}

.news-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.news-content {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.news-cover {
  flex-shrink: 0;
  width: 200px;
  height: 150px;
  border-radius: 8px;
  overflow: hidden;
  background: #f0f0f0;
}

.news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.3s;
}

.news-cover img:hover {
  transform: scale(1.05);
}

.news-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.news-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.5;
}

.news-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
  font-size: 13px;
  color: #6b7280;
  align-items: center;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.meta-item i {
  color: #3b82f6;
}

.news-summary {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
  line-height: 1.6;
  flex: 1;
}

.news-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
}

.view-detail {
  padding: 10px 0;
}

.cover-image-section {
  margin-bottom: 20px;
  text-align: center;
}

.cover-image-large {
  max-width: 100%;
  max-height: 300px;
  cursor: pointer;
  border-radius: 4px;
}

.cover-image-large:hover {
  opacity: 0.8;
}

.image-viewer {
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .news-list-container {
    padding: 15px 10px;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form >>> .el-input,
  .search-form >>> .el-date-picker,
  .search-form >>> .el-select {
    width: 100% !important;
  }

  .news-content {
    flex-direction: column;
  }

  .news-cover {
    width: 100%;
    height: 200px;
  }

  .news-meta {
    flex-direction: column;
    gap: 10px;
  }
}
</style>

