<template>
  <div class="news-detail-page" v-loading="loading">
    <div class="detail-wrapper" v-if="news.id">
      <!-- 头部信息 -->
      <div class="detail-header">
        <div class="header-background" v-if="news.coverImage" :style="{ backgroundImage: `url(${news.coverImage})` }"></div>
        <div class="header-content">
          <div class="cover-section" v-if="news.coverImage">
            <img :src="news.coverImage" :alt="news.title" class="news-cover" @click="handleViewImage(news.coverImage)">
          </div>
          <div class="header-info">
            <h1>{{ news.title }}</h1>
            <div class="header-meta">
              <span class="meta-item">
                <i class="el-icon-user"></i>{{ news.publisherName || '-' }}
              </span>
              <span class="meta-item">
                <i class="el-icon-time"></i>{{ formatDateTime(news.publishTime) }}
              </span>
            </div>
            <div class="header-actions">
              <el-button size="medium" @click="$router.back()" icon="el-icon-arrow-left">返回</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="detail-body">
        <!-- 资讯内容 -->
        <div class="section">
          <h2><i class="el-icon-document"></i>资讯内容</h2>
          <div class="section-content">
            <div class="content-text" v-html="formatContent(news.content)"></div>
          </div>
        </div>

        <!-- 封面图片 -->
        <div class="section" v-if="news.coverImage">
          <h2><i class="el-icon-picture"></i>封面图片</h2>
          <div class="section-content">
            <div class="cover-image-section">
              <img :src="news.coverImage" :alt="news.title" class="cover-image-large" @click="handleViewImage(news.coverImage)">
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载失败 -->
    <div v-else class="load-error">
      <i class="el-icon-warning"></i>
      <p>资讯不存在或未发布</p>
      <el-button type="primary" @click="$router.back()">返回</el-button>
    </div>

    <!-- 图片查看对话框 -->
    <el-dialog
      title="查看图片"
      :visible.sync="imageDialogVisible"
      width="80%"
      center
      class="image-preview-dialog"
    >
      <div class="image-preview-wrapper">
        <img :src="currentImage" alt="预览图片" class="preview-image">
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getStudentNewsDetail } from '@/api/news'

export default {
  name: 'StudentNewsDetail',
  data() {
    return {
      news: {},
      loading: true,
      imageDialogVisible: false,
      currentImage: ''
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    loadData() {
      const newsId = this.$route.params.newsId
      if (!newsId) {
        this.$message.error('无效的资讯ID')
        this.$router.back()
        return
      }

      this.loading = true
      getStudentNewsDetail(newsId)
        .then(response => {
          if (response.data.success) {
            this.news = response.data.data || {}
          } else {
            this.$message.error(response.data.message || '加载详情失败')
            this.$router.back()
          }
        })
        .catch(error => {
          this.$message.error('加载详情异常')
          console.error(error)
          this.$router.back()
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleViewImage(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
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
    formatContent(content) {
      if (!content) return ''
      // 将换行符转换为HTML换行
      return content.replace(/\n/g, '<br>')
    }
  }
}
</script>

<style scoped>
.news-detail-page {
  min-height: calc(100vh - 70px);
  background: #f5f7fa;
  padding: 30px 20px;
}

.detail-wrapper {
  max-width: 1200px;
  margin: 0 auto;
}

.detail-header {
  position: relative;
  margin-bottom: 30px;
  border-radius: 12px;
  overflow: hidden;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-size: cover;
  background-position: center;
  filter: blur(20px);
  opacity: 0.3;
  z-index: 0;
}

.header-content {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 30px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
}

.cover-section {
  flex-shrink: 0;
}

.news-cover {
  width: 300px;
  height: 200px;
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.3s;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.news-cover:hover {
  transform: scale(1.05);
}

.header-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.header-info h1 {
  margin: 0 0 20px 0;
  font-size: 28px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
}

.header-meta {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
  font-size: 14px;
  color: #6b7280;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.meta-item i {
  color: #3b82f6;
  font-size: 16px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.detail-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.section {
  background: white;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.section h2 {
  margin: 0 0 20px 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f0f0;
}

.section h2 i {
  color: #3b82f6;
}

.section-content {
  margin-top: 20px;
}

.content-text {
  font-size: 16px;
  color: #374151;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.cover-image-section {
  text-align: center;
}

.cover-image-large {
  max-width: 100%;
  max-height: 500px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.cover-image-large:hover {
  transform: scale(1.02);
}

.load-error {
  text-align: center;
  padding: 100px 20px;
  color: #9ca3af;
}

.load-error i {
  font-size: 48px;
  margin-bottom: 15px;
  opacity: 0.5;
}

.load-error p {
  font-size: 16px;
  margin-bottom: 20px;
}

.image-preview-dialog >>> .el-dialog__body {
  padding: 20px;
}

.image-preview-wrapper {
  position: relative;
  text-align: center;
}

.preview-image {
  max-width: 100%;
  max-height: 70vh;
  border-radius: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .news-detail-page {
    padding: 15px 10px;
  }

  .header-content {
    flex-direction: column;
    padding: 20px;
  }

  .news-cover {
    width: 100%;
    height: 200px;
  }

  .header-info h1 {
    font-size: 22px;
  }

  .header-meta {
    flex-direction: column;
    gap: 10px;
  }

  .section {
    padding: 20px;
  }
}
</style>

