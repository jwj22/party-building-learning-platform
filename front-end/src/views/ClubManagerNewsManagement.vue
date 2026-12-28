<template>
  <div class="news-management-container">
    <!-- 页面Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          板块资讯管理
        </h2>
        <p class="header-description">
          管理您管理的板块的资讯内容。您可以创建资讯、编辑资讯、发布资讯、删除资讯等。资讯发布后，学生端可以看到该板块的资讯内容。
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

    <!-- 搜索和新增区域 -->
    <div class="search-section" v-if="selectedClubId">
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
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
              <el-option label="草稿" value="草稿"></el-option>
              <el-option label="已发布" value="已发布"></el-option>
            </el-select>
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
            <el-button type="success" @click="handleAdd" icon="el-icon-plus">新增资讯</el-button>
            <el-button type="warning" @click="handleExport" icon="el-icon-download">导出Excel</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 资讯列表 -->
    <div class="news-list" v-if="selectedClubId" v-loading="isLoading">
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
          <el-button type="info" size="small" @click.stop="handleEdit(news)">编辑</el-button>
          <el-button type="success" size="small" @click.stop="handlePublish(news)" v-if="news.status === '草稿'">发布</el-button>
          <el-button type="danger" size="small" @click.stop="handleDelete(news)">删除</el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="selectedClubId && newsList.length > 0">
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-form-item label="所属板块" prop="clubId">
          <el-select v-model="form.clubId" placeholder="请选择所属板块">
            <el-option
              v-for="club in myClubs"
              :key="club.id"
              :label="club.clubName"
              :value="club.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="资讯标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资讯标题"></el-input>
        </el-form-item>
        <el-form-item label="资讯内容" prop="content">
          <el-input v-model="form.content" type="textarea" rows="6" placeholder="请输入资讯内容"></el-input>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <div class="cover-image-upload-wrapper">
            <div class="cover-image-preview-large">
              <img v-if="form.coverImage" :src="form.coverImage" alt="封面图片预览">
              <div v-else class="cover-image-placeholder">暂无封面图片</div>
            </div>
            <el-upload
              action=""
              :auto-upload="false"
              :on-change="handleCoverImageChange"
              accept="image/*"
            >
              <el-button slot="trigger" size="small" type="primary">选择图片</el-button>
              <el-button size="small" type="info" @click="handleUploadCoverImage" :loading="coverImageUploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="草稿" value="草稿"></el-option>
            <el-option label="已发布" value="已发布"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="formLoading">保存</el-button>
      </span>
    </el-dialog>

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
          <el-form-item label="所属板块">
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
import { getClubManagerNewsList, addClubManagerNews, updateClubManagerNews, deleteClubManagerNews, getClubManagerNewsDetail, uploadClubManagerNewsCoverImage, publishClubManagerNews, exportClubManagerNewsList } from '@/api/news'
import { getMyClubs } from '@/api/club'

export default {
  name: 'ClubManagerNewsManagement',
  data() {
    return {
      userInfo: {},
      myClubs: [],
      selectedClubId: null,
      searchForm: {
        title: '',
        status: '',
        publishTimeBegin: '',
        publishTimeEnd: ''
      },
      timeRange: null,
      newsList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      imageDialogVisible: false,
      isEditMode: false,
      form: {
        newsId: null,
        clubId: null,
        title: '',
        content: '',
        coverImage: '',
        status: '草稿'
      },
      rules: {
        clubId: [{ required: true, message: '请选择所属板块', trigger: 'change' }],
        title: [{ required: true, message: '请输入资讯标题', trigger: 'blur' }, { min: 1, max: 200, message: '标题长度在 1 到 200 个字符', trigger: 'blur' }],
        content: [{ required: true, message: '请输入资讯内容', trigger: 'blur' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      },
      formLoading: false,
      dialogTitle: '新增资讯',
      viewData: {},
      coverImageFile: null,
      coverImageUploading: false,
      currentImage: '',
      publisherId: null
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
        this.publisherId = this.userInfo.userId
      } else {
        this.$message.error('未获取到用户信息，请重新登录')
        this.$router.push('/login')
      }
    },
    loadMyClubs() {
      if (!this.publisherId) return
      getMyClubs({ userId: this.publisherId, pageNumber: 1, pageSize: 1000 })
        .then(response => {
          if (response.data.success) {
            this.myClubs = response.data.data.clubs || []
            if (this.myClubs.length > 0 && !this.selectedClubId) {
              this.selectedClubId = this.myClubs[0].id
              this.loadNewsList()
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
      this.loadNewsList()
    },
    loadNewsList() {
      if (!this.selectedClubId || !this.publisherId) return

      this.isLoading = true
      const params = {
        publisherId: this.publisherId,
        clubId: this.selectedClubId,
        title: this.searchForm.title || null,
        status: this.searchForm.status || null,
        publishTimeBegin: this.searchForm.publishTimeBegin || null,
        publishTimeEnd: this.searchForm.publishTimeEnd || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getClubManagerNewsList(params)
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
          this.isLoading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadNewsList()
    },
    handleReset() {
      this.searchForm = {
        title: '',
        status: '',
        publishTimeBegin: '',
        publishTimeEnd: ''
      }
      this.timeRange = null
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
    handleAdd() {
      if (!this.selectedClubId) {
        this.$message.warning('请先选择板块')
        return
      }
      this.isEditMode = false
      this.dialogTitle = '新增资讯'
      this.form = {
        newsId: null,
        clubId: this.selectedClubId,
        title: '',
        content: '',
        coverImage: '',
        status: '草稿'
      }
      this.coverImageFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑资讯'
      getClubManagerNewsDetail(row.id, this.publisherId)
        .then(response => {
          if (response.data.success) {
            const data = response.data.data
            this.form = {
              newsId: data.id,
              clubId: data.clubId,
              title: data.title,
              content: data.content,
              coverImage: data.coverImage || '',
              status: data.status || '草稿'
            }
            this.coverImageFile = null
            this.dialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取资讯详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取资讯详情异常')
          console.error(error)
        })
    },
    handleView(row) {
      getClubManagerNewsDetail(row.id, this.publisherId)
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
    handleDelete(row) {
      this.$confirm('删除后无法恢复，确定要删除该资讯吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          deleteClubManagerNews(row.id, this.publisherId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除成功')
                this.loadNewsList()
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
    handlePublish(row) {
      this.$confirm('确定要发布该资讯吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          publishClubManagerNews(row.id, this.publisherId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('发布成功')
                this.loadNewsList()
              } else {
                this.$message.error(response.data.message || '发布失败')
              }
            })
            .catch(error => {
              this.$message.error('发布异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleCoverImageChange(file) {
      this.coverImageFile = file
    },
    handleUploadCoverImage() {
      if (!this.coverImageFile) {
        this.$message.error('请先选择图片')
        return
      }

      this.coverImageUploading = true
      uploadClubManagerNewsCoverImage(this.coverImageFile.raw)
        .then(response => {
          if (response.data.success) {
            this.form.coverImage = response.data.data.coverImageUrl
            this.$message.success('封面图片上传成功')
            this.coverImageFile = null
          } else {
            this.$message.error('封面图片上传失败：' + response.data.message)
          }
        })
        .catch(error => {
          this.$message.error('封面图片上传异常')
          console.error(error)
        })
        .finally(() => {
          this.coverImageUploading = false
        })
    },
    handleSave() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }

        this.formLoading = true

        const newsData = {
          title: this.form.title,
          content: this.form.content,
          coverImage: this.form.coverImage || null,
          publisherId: this.publisherId,
          clubId: this.form.clubId,
          status: this.form.status
        }

        const promise = this.isEditMode
          ? updateClubManagerNews({ newsId: this.form.newsId, publisherId: this.publisherId, ...newsData })
          : addClubManagerNews(newsData)

        promise
          .then(response => {
            if (response.data.success) {
              this.$message.success(this.isEditMode ? '编辑成功' : '添加成功')
              this.dialogVisible = false
              this.loadNewsList()
            } else {
              this.$message.error(response.data.message)
            }
          })
          .catch(error => {
            this.$message.error(this.isEditMode ? '编辑异常' : '添加异常')
            console.error(error)
          })
          .finally(() => {
            this.formLoading = false
          })
      })
    },
    handleDialogClose() {
      this.$refs.form.clearValidate()
      this.form = {
        newsId: null,
        clubId: null,
        title: '',
        content: '',
        coverImage: '',
        status: '草稿'
      }
      this.coverImageFile = null
    },
    handleExport() {
      const params = {
        publisherId: this.publisherId,
        clubId: this.selectedClubId,
        title: this.searchForm.title || null,
        status: this.searchForm.status || null,
        publishTimeBegin: this.searchForm.publishTimeBegin || null,
        publishTimeEnd: this.searchForm.publishTimeEnd || null
      }

      this.$message.info('正在导出，请稍候...')

      exportClubManagerNewsList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'news_list.xlsx')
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
.news-management-container {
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

.news-list {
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
  margin: 0 20px 20px 20px;
  display: flex;
  justify-content: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
}

.cover-image-upload-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.cover-image-preview-large {
  width: 200px;
  height: 150px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.cover-image-preview-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-image-placeholder {
  color: #999;
  font-size: 14px;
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
  .news-management-container {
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
