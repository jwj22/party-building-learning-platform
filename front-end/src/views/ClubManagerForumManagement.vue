<template>
  <div class="forum-list-container">
    <!-- 页面Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          板块帖子管理
        </h2>
        <p class="header-description">
          管理您管理的板块的论坛帖子。您可以查看所有帖子、删除不当帖子、设置帖子置顶和精华。帮助维护板块论坛的良好氛围。
        </p>
      </div>
    </div>

    <!-- 板块选择 -->
    <div class="club-select-section">
      <el-card shadow="never">
        <div slot="header" class="card-header">
          <span>选择板块</span>
        </div>
        <div class="club-tag-selector">
          <div
            v-for="club in myClubs"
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
    <div class="search-section" v-if="selectedClubId">
      <el-card shadow="never">
        <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
          <el-form-item>
            <el-input
              v-model="searchForm.title"
              placeholder="搜索帖子标题..."
              clearable
              @keyup.enter="handleSearch"
              style="width: 250px"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="searchForm.studentName"
              placeholder="搜索发布人..."
              clearable
              @keyup.enter="handleSearch"
              style="width: 200px"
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

    <!-- 帖子列表 -->
    <div class="post-list" v-if="selectedClubId" v-loading="loading">
      <div v-if="posts.length === 0" class="no-data">
        <i class="el-icon-document"></i>
        <p>暂无帖子</p>
      </div>
      <el-card
        v-for="post in posts"
        :key="post.id"
        shadow="hover"
        class="post-card"
        :class="{ 'post-top': post.isTop === '是', 'post-essence': post.isEssence === '是' }"
      >
        <div class="post-header">
          <div class="post-title-section">
            <h3 class="post-title" @click="handleViewDetail(post)">
              <el-tag v-if="post.isTop === '是'" type="danger" size="small" style="margin-right: 8px">置顶</el-tag>
              <el-tag v-if="post.isEssence === '是'" type="warning" size="small" style="margin-right: 8px">精华</el-tag>
              {{ post.title }}
            </h3>
          </div>
        </div>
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
        <!-- 图片和视频预览 -->
        <div v-if="getPostImages(post).length > 0 || post.video" class="post-media">
          <!-- 图片缩略图 -->
          <div v-if="getPostImages(post).length > 0" class="post-images-preview">
            <div
              v-for="(imageUrl, index) in getPostImages(post).slice(0, 3)"
              :key="index"
              class="image-thumb"
              @click.stop="handleViewDetail(post)"
            >
              <img :src="imageUrl" alt="帖子图片" />
            </div>
            <div v-if="getPostImages(post).length > 3" class="image-more" @click.stop="handleViewDetail(post)">
              <span>+{{ getPostImages(post).length - 3 }}</span>
            </div>
          </div>
          <!-- 视频预览 -->
          <div v-if="post.video" class="post-video-preview" @click.stop="handleViewDetail(post)">
            <div class="video-thumb">
              <img v-if="getVideoThumbnail(post.video)" :src="getVideoThumbnail(post.video)" alt="视频预览" />
              <div v-else class="video-placeholder">
                <i class="el-icon-video-camera"></i>
              </div>
              <div class="video-play-icon">
                <i class="el-icon-video-play"></i>
              </div>
            </div>
          </div>
        </div>
        <div class="post-actions">
          <el-button
            type="text"
            :icon="post.isLiked ? 'el-icon-thumb' : 'el-icon-thumb'"
            :class="{ 'liked': post.isLiked }"
            @click="handleLike(post)"
          >
            {{ post.isLiked ? '已点赞' : '点赞' }}
          </el-button>
          <el-button
            type="text"
            :icon="post.isFavorited ? 'el-icon-star-on' : 'el-icon-star-off'"
            :class="{ 'favorited': post.isFavorited }"
            @click="handleFavorite(post)"
          >
            {{ post.isFavorited ? '已收藏' : '收藏' }}
          </el-button>
          <el-button type="text" icon="el-icon-view" @click="handleViewDetail(post)">查看详情</el-button>
          <el-button
            type="text"
            :icon="post.isTop === '是' ? 'el-icon-top' : 'el-icon-bottom'"
            @click="handleToggleTop(post)"
          >
            {{ post.isTop === '是' ? '取消置顶' : '置顶' }}
          </el-button>
          <el-button
            type="text"
            :icon="post.isEssence === '是' ? 'el-icon-star-on' : 'el-icon-star-off'"
            @click="handleToggleEssence(post)"
          >
            {{ post.isEssence === '是' ? '取消精华' : '设置精华' }}
          </el-button>
          <el-button type="text" icon="el-icon-delete" style="color: #f56c6c" @click="handleDelete(post)">删除</el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="selectedClubId && posts.length > 0">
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
  </div>
</template>

<script>
import { getMyClubs } from '@/api/club'
import {
  getClubManagerForumPostList,
  deleteClubManagerForumPost,
  toggleClubManagerForumPostTop,
  toggleClubManagerForumPostEssence,
  toggleForumPostLike,
  toggleForumPostFavorite
} from '@/api/forum'

export default {
  name: 'ClubManagerForumManagement',
  data() {
    return {
      userInfo: {},
      myClubs: [],
      selectedClubId: null,
      searchForm: {
        title: '',
        studentName: '',
        createTimeBegin: '',
        createTimeEnd: ''
      },
      timeRange: null,
      posts: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      loading: false
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadMyClubs()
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
    loadMyClubs() {
      if (!this.userInfo.userId) return
      getMyClubs({ userId: this.userInfo.userId })
        .then(response => {
          if (response.data.success) {
            this.myClubs = response.data.data.clubs || []
            if (this.myClubs.length > 0 && !this.selectedClubId) {
              this.selectedClubId = this.myClubs[0].id
              this.loadPostList()
            }
          } else {
            this.$message.error(response.data.message || '加载板块列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载板块列表异常')
          console.error(error)
        })
    },
    handleClubTagClick(clubId) {
      this.selectedClubId = clubId
      this.pageNumber = 1
      this.loadPostList()
    },
    loadPostList() {
      if (!this.selectedClubId || !this.userInfo.userId) return

      this.loading = true
      const params = {
        presidentId: this.userInfo.userId,
        clubId: this.selectedClubId,
        title: this.searchForm.title || null,
        studentName: this.searchForm.studentName || null,
        createTimeBegin: this.searchForm.createTimeBegin || null,
        createTimeEnd: this.searchForm.createTimeEnd || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getClubManagerForumPostList(params)
        .then(response => {
          if (response.data.success) {
            this.posts = response.data.data.posts || []
            this.total = response.data.data.total || 0
            // 初始化点赞和收藏状态（需要调用学生端接口获取）
            this.posts.forEach(post => {
              post.isLiked = false
              post.isFavorited = false
            })
          } else {
            this.$message.error(response.data.message || '加载帖子列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载帖子列表异常')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadPostList()
    },
    handleReset() {
      this.searchForm = {
        title: '',
        studentName: '',
        createTimeBegin: '',
        createTimeEnd: ''
      }
      this.timeRange = null
      this.pageNumber = 1
      this.loadPostList()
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
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadPostList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadPostList()
    },
    handleViewDetail(post) {
      this.$router.push({
        name: 'StudentForumDetail',
        params: { postId: post.id }
      })
    },
    handleLike(post) {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }
      toggleForumPostLike(post.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            post.isLiked = response.data.data.isLiked
            // 重新加载列表以更新点赞数
            this.loadPostList()
          } else {
            this.$message.error(response.data.message || '操作失败')
          }
        })
        .catch(error => {
          this.$message.error('操作异常')
          console.error(error)
        })
    },
    handleFavorite(post) {
      if (!this.userInfo.userId) {
        this.$message.error('请先登录')
        return
      }
      toggleForumPostFavorite(post.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            post.isFavorited = response.data.data.isFavorited
            this.$message.success(response.data.message || '操作成功')
          } else {
            this.$message.error(response.data.message || '操作失败')
          }
        })
        .catch(error => {
          this.$message.error('操作异常')
          console.error(error)
        })
    },
    handleDelete(post) {
      this.$confirm('确定要删除该帖子吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          deleteClubManagerForumPost(post.id, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除成功')
                this.loadPostList()
              } else {
                this.$message.error(response.data.message || '删除失败')
              }
            })
            .catch(error => {
              this.$message.error('删除异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleToggleTop(post) {
      toggleClubManagerForumPostTop(post.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            post.isTop = response.data.data.isTop
            this.$message.success(response.data.message || '操作成功')
            this.loadPostList()
          } else {
            this.$message.error(response.data.message || '操作失败')
          }
        })
        .catch(error => {
          this.$message.error('操作异常')
          console.error(error)
        })
    },
    handleToggleEssence(post) {
      toggleClubManagerForumPostEssence(post.id, this.userInfo.userId)
        .then(response => {
          if (response.data.success) {
            post.isEssence = response.data.data.isEssence
            this.$message.success(response.data.message || '操作成功')
            this.loadPostList()
          } else {
            this.$message.error(response.data.message || '操作失败')
          }
        })
        .catch(error => {
          this.$message.error('操作异常')
          console.error(error)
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
    getPostImages(post) {
      if (!post.images || post.images.trim() === '') {
        return []
      }
      return post.images.split(',').filter(url => url.trim() !== '')
    },
    getVideoThumbnail(videoUrl) {
      return null
    }
  }
}
</script>

<style scoped>
.forum-list-container {
  padding: 0;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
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

.club-select-section {
  margin: 0 20px 20px 20px;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
}

.search-section {
  margin: 0 20px 20px 20px;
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

.post-list {
  margin: 0 20px 30px 20px;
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

.post-card {
  margin-bottom: 15px;
  transition: all 0.3s ease;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.post-card.post-top {
  border-left: 4px solid #f56c6c;
}

.post-card.post-essence {
  border-left: 4px solid #e6a23c;
}

.post-header {
  margin-bottom: 15px;
}

.post-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  cursor: pointer;
  line-height: 1.5;
  transition: color 0.3s;
}

.post-title:hover {
  color: #3b82f6;
}

.post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 15px;
  font-size: 13px;
  color: #6b7280;
}

.post-media {
  margin: 15px 0;
  display: flex;
  gap: 12px;
  align-items: flex-start;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.meta-item i {
  color: #3b82f6;
}

.post-actions {
  display: flex;
  gap: 15px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
  flex-wrap: wrap;
}

.post-actions >>> .el-button--text {
  color: #6b7280;
  padding: 0;
}

.post-actions >>> .el-button--text.liked {
  color: #3b82f6;
}

.post-actions >>> .el-button--text.favorited {
  color: #e6a23c;
}

.pagination-wrapper {
  margin: 0 20px 20px 20px;
  display: flex;
  justify-content: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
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

.post-images-preview {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.image-thumb {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s;
  border: 1px solid #e5e7eb;
}

.image-thumb:hover {
  transform: scale(1.05);
  border-color: #3b82f6;
}

.image-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-more {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  background: #f3f4f6;
  border: 1px dashed #d1d5db;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  color: #6b7280;
  font-size: 14px;
  font-weight: 600;
}

.image-more:hover {
  background: #e5e7eb;
  border-color: #3b82f6;
  color: #3b82f6;
}

.post-video-preview {
  flex-shrink: 0;
}

.video-thumb {
  width: 120px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  background: #1f2937;
  border: 1px solid #e5e7eb;
  transition: all 0.3s;
}

.video-thumb:hover {
  transform: scale(1.05);
  border-color: #3b82f6;
}

.video-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 24px;
}

.video-play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 36px;
  height: 36px;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  pointer-events: none;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .forum-list-container {
    padding: 15px 10px;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form >>> .el-input,
  .search-form >>> .el-date-picker {
    width: 100% !important;
  }

  .post-meta {
    flex-direction: column;
    gap: 10px;
  }

  .post-actions {
    flex-wrap: wrap;
  }
}
</style>

