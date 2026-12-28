<template>
  <div class="forum-detail-page" v-loading="loading">
    <div class="detail-wrapper" v-if="post.id">
      <!-- 帖子内容 -->
      <el-card shadow="never" class="post-card">
        <div class="post-header">
          <h1 class="post-title">
            <el-tag v-if="post.isTop === '是'" type="danger" size="small" style="margin-right: 8px">置顶</el-tag>
            <el-tag v-if="post.isEssence === '是'" type="warning" size="small" style="margin-right: 8px">精华</el-tag>
            {{ post.title }}
          </h1>
          <div class="post-meta">
            <span class="meta-item">
              <i class="el-icon-user"></i>
              {{ post.studentName }}
            </span>
            <span class="meta-item">
              <i class="el-icon-time"></i>
              {{ formatDateTime(post.createTime) }}
            </span>
            <span class="meta-item">
              <i class="el-icon-view"></i>
              浏览 {{ post.viewCount }}
            </span>
            <span class="meta-item">
              <i class="el-icon-chat-line-round"></i>
              回复 {{ post.replyCount }}
            </span>
            <span class="meta-item">
              <i class="el-icon-thumb"></i>
              点赞 {{ post.likeCount }}
            </span>
          </div>
        </div>
        <div class="post-content">
          <p class="content-text">{{ post.content }}</p>
          <!-- 图片展示 -->
          <div v-if="post.images && post.images.length > 0" class="post-images">
            <div
              v-for="(imageUrl, index) in imageList"
              :key="index"
              class="image-item"
              @click="handleImagePreview(imageUrl, index)"
            >
              <img :src="imageUrl" alt="帖子图片" />
            </div>
          </div>
          <!-- 视频展示 -->
          <div v-if="post.video" class="post-video">
            <video :src="post.video" controls style="max-width: 100%; max-height: 500px;"></video>
          </div>
        </div>
        <div class="post-actions">
          <el-button
            :type="post.isLiked ? 'primary' : 'default'"
            :icon="post.isLiked ? 'el-icon-thumb' : 'el-icon-thumb'"
            @click="handleLike"
            :loading="likeLoading"
          >
            {{ post.isLiked ? '已点赞' : '点赞' }}
          </el-button>
          <el-button
            :type="post.isFavorited ? 'warning' : 'default'"
            :icon="post.isFavorited ? 'el-icon-star-on' : 'el-icon-star-off'"
            @click="handleFavorite"
            :loading="favoriteLoading"
          >
            {{ post.isFavorited ? '已收藏' : '收藏' }}
          </el-button>
          <el-button @click="$router.back()" icon="el-icon-arrow-left">返回</el-button>
        </div>
      </el-card>

      <!-- 回复区域 -->
      <el-card shadow="never" class="reply-section">
        <div slot="header" class="card-header">
          <span>回复 ({{ replies.length }})</span>
        </div>
        <div class="reply-form">
          <el-form :model="replyForm" :rules="replyRules" ref="replyForm">
            <el-form-item prop="content">
              <el-input
                type="textarea"
                v-model="replyForm.content"
                placeholder="请输入回复内容..."
                :rows="4"
                maxlength="2000"
                show-word-limit
              ></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleReplySubmit" :loading="replyLoading">发表回复</el-button>
            </el-form-item>
          </el-form>
        </div>
        <div class="reply-list">
          <div v-if="replies.length === 0" class="no-reply">
            <i class="el-icon-chat-line-round"></i>
            <p>暂无回复</p>
          </div>
          <div v-for="reply in replies" :key="reply.id" class="reply-item">
            <div class="reply-header">
              <div class="reply-author-info">
                <img :src="reply.avatar || defaultAvatar" :alt="reply.studentName" class="reply-avatar">
                <span class="reply-author">{{ reply.studentName }}</span>
              </div>
              <span class="reply-time">{{ formatDateTime(reply.createTime) }}</span>
            </div>
            <div class="reply-content">
              <p>{{ reply.content }}</p>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 加载失败 -->
    <div v-else class="load-error">
      <i class="el-icon-warning"></i>
      <p>帖子不存在或已删除</p>
      <el-button type="primary" @click="$router.back()">返回</el-button>
    </div>

    <!-- 图片预览对话框 -->
    <el-dialog
      :visible.sync="imagePreviewVisible"
      :show-close="true"
      width="80%"
      center
      class="image-preview-dialog"
    >
      <div class="image-preview-wrapper">
        <img
          v-if="imagePreviewList.length > 0"
          :src="imagePreviewList[imagePreviewIndex]"
          alt="预览图片"
          class="preview-image"
        />
        <div v-if="imagePreviewList.length > 1" class="image-nav">
          <el-button
            icon="el-icon-arrow-left"
            @click="imagePreviewIndex = (imagePreviewIndex - 1 + imagePreviewList.length) % imagePreviewList.length"
            circle
          ></el-button>
          <span class="image-counter">{{ imagePreviewIndex + 1 }} / {{ imagePreviewList.length }}</span>
          <el-button
            icon="el-icon-arrow-right"
            @click="imagePreviewIndex = (imagePreviewIndex + 1) % imagePreviewList.length"
            circle
          ></el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getForumPostDetail, replyForumPost, toggleForumPostLike, toggleForumPostFavorite } from '@/api/forum'

export default {
  name: 'StudentForumDetail',
  data() {
    return {
      post: {},
      replies: [],
      loading: true,
      userInfo: {},
      replyForm: {
        content: ''
      },
      replyRules: {
        content: [
          { required: true, message: '请输入回复内容', trigger: 'blur' },
          { min: 1, max: 2000, message: '回复内容长度在 1 到 2000 个字符', trigger: 'blur' }
        ]
      },
      replyLoading: false,
      likeLoading: false,
      favoriteLoading: false,
      imageList: [],
      imagePreviewVisible: false,
      imagePreviewIndex: 0,
      imagePreviewList: [],
      defaultAvatar: 'data:image/svg+xml;utf8,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 100 100%22%3E%3Ccircle cx=%2250%22 cy=%2250%22 r=%2250%22 fill=%22%23e0e0e0%22/%3E%3Ctext x=%2250%25%22 y=%2250%25%22 text-anchor=%22middle%22 dy=%22.3em%22 font-size=%2224%22 fill=%22%23999%22%3E%E5%A4%B4%E5%83%8F%3C/text%3E%3C/svg%3E'
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadData()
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
    loadData() {
      const postId = this.$route.params.postId
      if (!postId) {
        this.$message.error('无效的帖子ID')
        this.$router.back()
        return
      }

      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        this.$router.push('/')
        return
      }

      this.loading = true
      getForumPostDetail(postId, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.post = response.data.data || {}
            this.replies = response.data.data.replies || []
            // 处理图片列表
            if (this.post.images) {
              this.imageList = this.post.images.split(',').filter(url => url.trim() !== '')
              this.imagePreviewList = this.imageList
            } else {
              this.imageList = []
              this.imagePreviewList = []
            }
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
    handleLike() {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }
      this.likeLoading = true
      toggleForumPostLike(this.post.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.post.isLiked = response.data.data.isLiked
            // 重新加载数据以更新点赞数
            this.loadData()
          } else {
            this.$message.error(response.data.message || '操作失败')
          }
        })
        .catch(error => {
          this.$message.error('操作异常')
          console.error(error)
        })
        .finally(() => {
          this.likeLoading = false
        })
    },
    handleFavorite() {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }
      this.favoriteLoading = true
      toggleForumPostFavorite(this.post.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            this.post.isFavorited = response.data.data.isFavorited
            this.$message.success(response.data.message || '操作成功')
          } else {
            this.$message.error(response.data.message || '操作失败')
          }
        })
        .catch(error => {
          this.$message.error('操作异常')
          console.error(error)
        })
        .finally(() => {
          this.favoriteLoading = false
        })
    },
    handleReplySubmit() {
      this.$refs.replyForm.validate(valid => {
        if (valid) {
          if (!this.userInfo.userId) {
            this.$message.error('请先登录')
            return
          }
          this.replyLoading = true
          replyForumPost(this.post.id, this.userInfo.userId, this.replyForm.content)
            .then(response => {
              if (response.data.success) {
                this.$message.success('回复成功')
                this.replyForm.content = ''
                // 重新加载数据以更新回复列表
                this.loadData()
              } else {
                this.$message.error(response.data.message || '回复失败')
              }
            })
            .catch(error => {
              this.$message.error('回复异常')
              console.error(error)
            })
            .finally(() => {
              this.replyLoading = false
            })
        }
      })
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
    handleImagePreview(imageUrl, index) {
      this.imagePreviewIndex = index
      this.imagePreviewVisible = true
    }
  }
}
</script>

<style scoped>
.forum-detail-page {
  min-height: calc(100vh - 70px);
  background: #f5f7fa;
  padding: 30px 20px;
}

.detail-wrapper {
  max-width: 1200px;
  margin: 0 auto;
}

.post-card {
  margin-bottom: 30px;
}

.post-header {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.post-title {
  margin: 0 0 15px 0;
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.5;
}

.post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  font-size: 14px;
  color: #6b7280;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.meta-item i {
  color: #3b82f6;
}

.post-content {
  margin-bottom: 25px;
  padding: 20px;
  background: #f9fafb;
  border-radius: 8px;
}

.content-text {
  margin: 0;
  font-size: 15px;
  color: #374151;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.post-actions {
  display: flex;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.reply-section {
  margin-bottom: 30px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.reply-form {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.reply-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.no-reply {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.no-reply i {
  font-size: 48px;
  margin-bottom: 15px;
  opacity: 0.5;
}

.no-reply p {
  font-size: 16px;
}

.reply-item {
  padding: 15px;
  background: #f9fafb;
  border-radius: 8px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.reply-author-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.reply-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  background: #f0f0f0;
}

.reply-author {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
}

.reply-time {
  font-size: 12px;
  color: #9ca3af;
}

.reply-content {
  font-size: 14px;
  color: #374151;
  line-height: 1.6;
}

  .reply-content p {
    margin: 0;
    white-space: pre-wrap;
    word-break: break-word;
  }

  .post-images {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 20px;
  }

  .image-item {
    width: 150px;
    height: 150px;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: transform 0.3s;
  }

  .image-item:hover {
    transform: scale(1.05);
  }

  .image-item img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .post-video {
    margin-top: 20px;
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

  .image-nav {
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 20px;
    margin-top: 20px;
  }

  .image-counter {
    font-size: 16px;
    color: #606266;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .forum-detail-page {
    padding: 15px 10px;
  }

  .post-title {
    font-size: 20px;
  }

  .post-meta {
    flex-direction: column;
    gap: 10px;
  }

  .post-actions {
    flex-wrap: wrap;
  }

  .reply-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }

  .reply-author-info {
    width: 100%;
  }
}
</style>

