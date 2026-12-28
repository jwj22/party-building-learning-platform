<template>
  <div class="announcement-list-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          公告列表
        </h2>
        <p class="header-description">
          查看系统发布的所有公告信息，包括公告标题、内容、图片和发布时间。您可以搜索和筛选公告，了解最新的通知和重要信息。
        </p>
      </div>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <el-card shadow="never">
        <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
          <el-form-item>
            <el-input
              v-model="searchForm.title"
              placeholder="搜索公告标题..."
              clearable
              @keyup.enter="handleSearch"
              style="width: 250px"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch" icon="el-icon-search">搜索</el-button>
            <el-button @click="handleReset" icon="el-icon-refresh">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 公告列表 -->
    <div class="announcement-list" v-loading="loading">
      <div v-if="announcementList.length === 0" class="no-data">
        <i class="el-icon-document"></i>
        <p>暂无公告数据</p>
      </div>
      <el-card
        v-for="announcement in announcementList"
        :key="announcement.id"
        shadow="hover"
        class="announcement-card"
      >
        <div class="announcement-content">
          <div class="announcement-info">
            <h3 class="announcement-title">{{ announcement.title }}</h3>
            <div class="announcement-meta">
              <span class="meta-item">
                <i class="el-icon-user"></i>
                {{ announcement.publisherName || '-' }}
              </span>
              <span class="meta-item">
                <i class="el-icon-time"></i>
                {{ formatDateTime(announcement.publishTime) }}
              </span>
            </div>
            <p class="announcement-summary">{{ truncateText(announcement.content, 150) }}</p>
          </div>
          <div v-if="getImageList(announcement.images).length > 0" class="announcement-images">
            <div class="images-preview">
              <img
                v-for="(image, index) in getImageList(announcement.images).slice(0, 3)"
                :key="index"
                :src="image"
                alt="公告图片"
                class="image-preview-item"
                @click="handleViewImages(getImageList(announcement.images), index)"
              >
              <div v-if="getImageList(announcement.images).length > 3" class="image-more">+{{ getImageList(announcement.images).length - 3 }}</div>
            </div>
          </div>
        </div>
        <div class="announcement-footer">
          <el-button type="primary" size="small" @click.stop="handleView(announcement)">查看详情</el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="announcementList.length > 0">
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
      title="公告详情"
      :visible.sync="viewDialogVisible"
      width="700px"
      :show-close="true"
    >
      <div class="view-detail">
        <el-form label-width="120px">
          <el-form-item label="公告标题">
            <span>{{ viewData.title }}</span>
          </el-form-item>
          <el-form-item label="公告内容">
            <div style="white-space: pre-wrap; word-break: break-word;">{{ viewData.content || '-' }}</div>
          </el-form-item>
          <el-form-item label="图片" v-if="getImageList(viewData.images).length > 0">
            <div class="images-view-list">
              <img
                v-for="(image, index) in getImageList(viewData.images)"
                :key="index"
                :src="image"
                alt="公告图片"
                class="image-view-item"
                @click="handleViewImages(getImageList(viewData.images), index)"
              >
            </div>
          </el-form-item>
          <el-form-item label="发布人">
            <span>{{ viewData.publisherName || '-' }}</span>
          </el-form-item>
          <el-form-item label="发布时间">
            <span>{{ formatDateTime(viewData.publishTime) }}</span>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>

    <!-- 图片查看对话框（支持翻页） -->
    <el-dialog
      title="查看图片"
      :visible.sync="imageDialogVisible"
      width="800px"
      @close="handleImageDialogClose"
    >
      <div class="image-viewer">
        <div class="image-viewer-content">
          <el-button
            class="image-nav-btn prev-btn"
            icon="el-icon-arrow-left"
            circle
            @click="handlePrevImage"
            :disabled="currentImageIndex === 0"
          ></el-button>
          <div class="image-wrapper">
            <img :src="currentImageUrl" alt="公告图片" class="image-display">
            <div class="image-counter">{{ currentImageIndex + 1 }} / {{ imageViewList.length }}</div>
          </div>
          <el-button
            class="image-nav-btn next-btn"
            icon="el-icon-arrow-right"
            circle
            @click="handleNextImage"
            :disabled="currentImageIndex === imageViewList.length - 1"
          ></el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStudentAnnouncementList, getStudentAnnouncementDetail } from '@/api/announcement'

export default {
  name: 'StudentAnnouncementList',
  data() {
    return {
      searchForm: {
        title: ''
      },
      announcementList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      loading: false,
      viewDialogVisible: false,
      viewData: {},
      imageDialogVisible: false,
      imageViewList: [],
      currentImageIndex: 0,
      currentImageUrl: ''
    }
  },
  mounted() {
    this.loadAnnouncementList()
  },
  methods: {
    loadAnnouncementList() {
      this.loading = true
      const params = {
        title: this.searchForm.title || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getStudentAnnouncementList(params)
        .then(response => {
          if (response.data.success) {
            this.announcementList = response.data.data.announcementList || []
            this.total = response.data.data.total || 0
          } else {
            this.$message.error(response.data.message || '加载公告列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载公告列表异常')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadAnnouncementList()
    },
    handleReset() {
      this.searchForm = {
        title: ''
      }
      this.pageNumber = 1
      this.loadAnnouncementList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadAnnouncementList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadAnnouncementList()
    },
    handleView(announcement) {
      getStudentAnnouncementDetail(announcement.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data
            this.viewDialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取公告详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取公告详情异常')
          console.error(error)
        })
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
    },
    getImageList(images) {
      if (!images || images.trim() === '') {
        return []
      }
      return images.split(',').filter(url => url.trim() !== '')
    },
    handleViewImages(images, index) {
      this.imageViewList = images
      this.currentImageIndex = index
      this.currentImageUrl = images[index]
      this.imageDialogVisible = true
    },
    handlePrevImage() {
      if (this.currentImageIndex > 0) {
        this.currentImageIndex--
        this.currentImageUrl = this.imageViewList[this.currentImageIndex]
      }
    },
    handleNextImage() {
      if (this.currentImageIndex < this.imageViewList.length - 1) {
        this.currentImageIndex++
        this.currentImageUrl = this.imageViewList[this.currentImageIndex]
      }
    },
    handleImageDialogClose() {
      this.imageViewList = []
      this.currentImageIndex = 0
      this.currentImageUrl = ''
    }
  }
}
</script>

<style scoped>
.announcement-list-container {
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

.announcement-list {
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

.announcement-card {
  margin-bottom: 15px;
  transition: all 0.3s ease;
}

.announcement-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.announcement-content {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.announcement-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.announcement-title {
  margin: 0 0 10px 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.5;
}

.announcement-meta {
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

.announcement-summary {
  margin: 0;
  font-size: 14px;
  color: #6b7280;
  line-height: 1.6;
  flex: 1;
}

.announcement-footer {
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

/* 响应式设计 */
@media (max-width: 768px) {
  .announcement-list-container {
    padding: 15px 10px;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form >>> .el-input {
    width: 100% !important;
  }

  .announcement-meta {
    flex-direction: column;
    gap: 10px;
  }
}

.announcement-images {
  margin-top: 15px;
}

.images-preview {
  display: flex;
  align-items: center;
  gap: 8px;
}

.image-preview-item {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  transition: transform 0.2s;
}

.image-preview-item:hover {
  transform: scale(1.05);
}

.image-more {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  color: #909399;
  font-size: 14px;
  font-weight: 600;
}

.images-view-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.image-view-item {
  width: 150px;
  height: 150px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
  transition: transform 0.2s;
}

.image-view-item:hover {
  transform: scale(1.05);
}

.image-viewer {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.image-viewer-content {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
}

.image-nav-btn {
  position: absolute;
  z-index: 10;
  font-size: 20px;
}

.prev-btn {
  left: 20px;
}

.next-btn {
  right: 20px;
}

.image-wrapper {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  max-width: 100%;
  max-height: 600px;
}

.image-display {
  max-width: 100%;
  max-height: 600px;
  object-fit: contain;
}

.image-counter {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 14px;
}
</style>

