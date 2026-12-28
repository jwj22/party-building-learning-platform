<template>
  <div class="my-replies-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          我的评论
        </h2>
        <p class="header-description">
          查看您在所有论坛帖子中发布的评论记录，包括评论内容、所属帖子、评论时间等信息。您可以查看帖子详情或删除自己的评论。
        </p>
      </div>
    </div>

    <!-- 搜索区域 -->
    <div class="search-section">
      <el-card shadow="never">
        <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
          <el-form-item>
            <el-input
              v-model="searchForm.postTitle"
              placeholder="搜索帖子标题..."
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

    <!-- 评论列表 -->
    <div class="reply-list" v-loading="loading">
      <div v-if="replies.length === 0" class="no-data">
        <i class="el-icon-chat-dot-round"></i>
        <p>暂无评论数据</p>
      </div>
      <el-card
        v-for="reply in replies"
        :key="reply.id"
        shadow="hover"
        class="reply-card"
      >
        <div class="reply-content">
          <!-- 帖子信息区域 -->
          <div class="post-info-section">
            <div class="post-header">
              <h3 class="post-title" @click.stop="handleViewPost(reply.postId)"> 相关帖子：
                {{ reply.postTitle || '未知帖子' }}
              </h3>
            </div>
            <div class="post-images" v-if="reply.postImages">
              <div
                v-for="(image, index) in getPostImages(reply.postImages)"
                :key="index"
                class="post-image-item"
                :style="{ zIndex: getPostImages(reply.postImages).length - index }"
                @click.stop="handleViewPostImages(reply.postImages, index)"
              >
                <img :src="image" alt="帖子图片">
              </div>
              <div
                v-if="getPostImages(reply.postImages).length > 3"
                class="post-image-more"
                :style="{ zIndex: 0 }"
              >
                +{{ getPostImages(reply.postImages).length - 3 }}
              </div>
            </div>
          </div>
          <!-- 评论内容区域 -->
          <div class="reply-info-section">
            <div class="reply-content-text">
              <p>我的评论：{{ reply.content }}</p>
            </div>
            <div class="reply-meta">
              <span class="meta-item">
                <i class="el-icon-time"></i>
                {{ formatDateTime(reply.createTime) }}
              </span>
            </div>
          </div>
        </div>
        <div class="reply-footer">
          <el-button type="primary" size="small" @click.stop="handleViewPost(reply.postId)">查看帖子</el-button>
          <el-button type="danger" size="small" @click.stop="handleDelete(reply)">删除评论</el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="replies.length > 0">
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

    <!-- 图片查看对话框 -->
    <el-dialog
      title="查看图片"
      :visible.sync="imageDialogVisible"
      width="800px"
    >
      <div class="image-viewer">
        <div class="image-nav">
          <el-button
            icon="el-icon-arrow-left"
            @click="prevImage"
            :disabled="currentImageIndex === 0"
          ></el-button>
          <span class="image-counter">{{ currentImageIndex + 1 }} / {{ imageList.length }}</span>
          <el-button
            icon="el-icon-arrow-right"
            @click="nextImage"
            :disabled="currentImageIndex === imageList.length - 1"
          ></el-button>
        </div>
        <img :src="currentImage" :alt="currentImage" class="viewer-image">
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getMyReplyList, deleteMyReply } from '@/api/forum'

export default {
  name: 'StudentMyReplies',
  data() {
    return {
      userInfo: {},
      searchForm: {
        postTitle: '',
        createTimeBegin: '',
        createTimeEnd: ''
      },
      timeRange: null,
      replies: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      loading: false,
      imageDialogVisible: false,
      imageList: [],
      currentImageIndex: 0
    }
  },
  computed: {
    currentImage() {
      return this.imageList.length > 0 ? this.imageList[this.currentImageIndex] : ''
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadReplyList()
  },
  methods: {
    loadUserInfo() {
      const userInfoStr = localStorage.getItem('userInfo')
      if (userInfoStr) {
        this.userInfo = JSON.parse(userInfoStr)
      }
    },
    loadReplyList() {
      if (!this.userInfo.userId) {
        return
      }
      this.loading = true
      const params = {
        studentId: this.userInfo.userId,
        postTitle: this.searchForm.postTitle || undefined,
        createTimeBegin: this.searchForm.createTimeBegin || undefined,
        createTimeEnd: this.searchForm.createTimeEnd || undefined,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }
      getMyReplyList(params)
        .then(response => {
          this.loading = false
          if (response.data.success) {
            this.replies = response.data.data.replies || []
            this.total = response.data.data.total || 0
            this.pageNumber = response.data.data.pageNumber || 1
            this.pageSize = response.data.data.pageSize || 10
          } else {
            this.$message.error(response.data.message || '获取评论列表失败')
          }
        })
        .catch(error => {
          this.loading = false
          console.error('获取评论列表失败:', error)
          this.$message.error('获取评论列表失败')
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadReplyList()
    },
    handleReset() {
      this.searchForm = {
        postTitle: '',
        createTimeBegin: '',
        createTimeEnd: ''
      }
      this.timeRange = null
      this.pageNumber = 1
      this.loadReplyList()
    },
    handleTimeRangeChange(value) {
      if (value && value.length === 2) {
        this.searchForm.createTimeBegin = value[0]
        this.searchForm.createTimeEnd = value[1]
      } else {
        this.searchForm.createTimeBegin = ''
        this.searchForm.createTimeEnd = ''
      }
    },
    handlePageChange(page) {
      this.pageNumber = page
      this.loadReplyList()
    },
    handlePageSizeChange(size) {
      this.pageSize = size
      this.pageNumber = 1
      this.loadReplyList()
    },
    handleViewPost(postId) {
      this.$router.push(`/student/forumDetail/${postId}`)
    },
    handleDelete(reply) {
      this.$confirm('确定要删除这条评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          if (!this.userInfo.userId) {
            this.$message.error('用户信息不存在')
            return
          }
          deleteMyReply(reply.id, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除评论成功')
                this.loadReplyList()
              } else {
                this.$message.error(response.data.message || '删除评论失败')
              }
            })
            .catch(error => {
              console.error('删除评论失败:', error)
              this.$message.error('删除评论失败')
            })
        })
        .catch(() => {})
    },
    getPostImages(imagesStr) {
      if (!imagesStr) {
        return []
      }
      const images = imagesStr.split(',').filter(img => img.trim())
      return images.slice(0, 3)
    },
    handleViewPostImages(imagesStr, startIndex) {
      if (!imagesStr) {
        return
      }
      this.imageList = imagesStr.split(',').filter(img => img.trim())
      this.currentImageIndex = Math.min(startIndex, this.imageList.length - 1)
      this.imageDialogVisible = true
    },
    prevImage() {
      if (this.currentImageIndex > 0) {
        this.currentImageIndex--
      }
    },
    nextImage() {
      if (this.currentImageIndex < this.imageList.length - 1) {
        this.currentImageIndex++
      }
    },
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) {
        return '-'
      }
      return dateTimeStr
    }
  }
}
</script>

<style scoped>
.my-replies-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 30px 20px;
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
  margin: 0;
}

.reply-list {
  margin-bottom: 20px;
}

.no-data {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.no-data i {
  font-size: 64px;
  margin-bottom: 20px;
  display: block;
}

.no-data p {
  font-size: 16px;
}

.reply-card {
  margin-bottom: 20px;
  transition: all 0.3s;
}

.reply-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.reply-content {
  margin-bottom: 15px;
}

.post-info-section {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.post-header {
  margin-bottom: 10px;
}

.post-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  cursor: pointer;
  transition: color 0.3s;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-title:hover {
  color: #409eff;
}

.post-images {
  position: relative;
  width: 100%;
  max-width: 300px;
  height: 150px;
}

.post-image-item {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.post-image-item:hover {
  transform: scale(1.05);
  z-index: 10 !important;
}

.post-image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-image-more {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 600;
  border-radius: 8px;
  cursor: pointer;
}

.reply-info-section {
  margin-top: 15px;
}

.reply-content-text {
  margin-bottom: 10px;
}

.reply-content-text p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
  word-break: break-word;
}

.reply-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 14px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.meta-item i {
  font-size: 16px;
}

.reply-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.image-viewer {
  text-align: center;
}

.image-nav {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.image-counter {
  font-size: 16px;
  color: #606266;
  min-width: 80px;
}

.viewer-image {
  max-width: 100%;
  max-height: 500px;
  border-radius: 8px;
}

@media (max-width: 768px) {
  .post-images {
    max-width: 100%;
    height: 180px;
  }
}
</style>

