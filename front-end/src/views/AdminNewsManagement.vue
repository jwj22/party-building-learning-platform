<template>
  <div class="news-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="资讯标题">
          <el-input v-model="searchForm.title" placeholder="请输入资讯标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="发布人">
          <el-input v-model="searchForm.publisherName" placeholder="请输入发布人姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="所属板块">
          <el-select v-model="searchForm.clubId" placeholder="请选择板块" clearable style="width: 200px">
            <el-option
              v-for="club in clubList"
              :key="club.id"
              :label="club.clubName"
              :value="club.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" value="草稿"></el-option>
            <el-option label="已发布" value="已发布"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发布时间">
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
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增资讯</el-button>
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 资讯列表 -->
    <el-table :data="newsList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column prop="title" label="资讯标题" min-width="200" show-overflow-tooltip></el-table-column>
      <el-table-column label="封面图片" min-width="150">
        <template slot-scope="scope">
          <img
            v-if="scope.row.coverImage"
            :src="scope.row.coverImage"
            alt="封面图片"
            class="cover-image"
            @click="handleViewImage(scope.row.coverImage)"
          >
          <span v-else class="no-image">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="clubName" label="所属板块" min-width="150"></el-table-column>
      <el-table-column prop="publisherName" label="发布人" min-width="100"></el-table-column>
      <el-table-column prop="publishTime" label="发布时间" min-width="160">
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.publishTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)" size="small">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="160">
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="350" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="small" type="info" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="success" @click="handlePublish(scope.row)" v-if="scope.row.status === '草稿'">发布</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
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
        <el-form-item label="所属板块" prop="clubId">
          <el-select v-model="form.clubId" placeholder="请选择所属板块">
            <el-option
              v-for="club in clubList"
              :key="club.id"
              :label="club.clubName"
              :value="club.id"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发布人" prop="publisherId">
          <el-select v-model="form.publisherId" placeholder="请选择发布人">
            <el-option v-for="user in users" :key="user.id" :label="user.realName || user.username" :value="user.id"></el-option>
          </el-select>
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
import { getAdminNewsList, addAdminNews, updateAdminNews, deleteAdminNews, getAdminNewsDetail, uploadAdminNewsCoverImage, publishAdminNews, exportAdminNewsList, getAllUsers } from '@/api/news'
import { getClubList } from '@/api/club'

export default {
  name: 'AdminNewsManagement',
  data() {
    return {
      searchForm: {
        title: '',
        publisherName: '',
        clubId: null,
        status: '',
        timeRange: []
      },
      newsList: [],
      users: [],
      clubList: [],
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
        publisherId: null,
        status: '草稿'
      },
      rules: {
        title: [{ required: true, message: '请输入资讯标题', trigger: 'blur' }, { min: 1, max: 200, message: '标题长度在 1 到 200 个字符', trigger: 'blur' }],
        content: [{ required: true, message: '请输入资讯内容', trigger: 'blur' }],
        clubId: [{ required: true, message: '请选择所属板块', trigger: 'change' }],
        publisherId: [{ required: true, message: '请选择发布人', trigger: 'change' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      },
      formLoading: false,
      dialogTitle: '新增资讯',
      viewData: {},
      coverImageFile: null,
      coverImageUploading: false,
      currentImage: ''
    }
  },
  mounted() {
    this.loadNewsList()
    this.loadUsers()
    this.loadClubList()
  },
  methods: {
    loadNewsList() {
      this.isLoading = true
      const params = {
        title: this.searchForm.title || null,
        publisherName: this.searchForm.publisherName || null,
        clubId: this.searchForm.clubId || null,
        status: this.searchForm.status || null,
        publishTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        publishTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getAdminNewsList(params)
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
    loadUsers() {
      getAllUsers()
        .then(response => {
          if (response.data.success) {
            this.users = response.data.data || []
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    loadClubList() {
      getClubList({ pageNumber: 1, pageSize: 1000 })
        .then(response => {
          if (response.data.success) {
            this.clubList = response.data.data.clubs || []
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadNewsList()
    },
    handleReset() {
      this.searchForm = {
        title: '',
        publisherName: '',
        clubId: null,
        status: '',
        timeRange: []
      }
      this.pageNumber = 1
      this.loadNewsList()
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
      this.isEditMode = false
      this.dialogTitle = '新增资讯'
      this.form = {
        newsId: null,
        title: '',
        content: '',
        coverImage: '',
        publisherId: null,
        status: '草稿'
      }
      this.coverImageFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑资讯'
      getAdminNewsDetail(row.id)
        .then(response => {
          if (response.data.success) {
            const data = response.data.data
            this.form = {
              newsId: data.id,
              clubId: data.clubId,
              title: data.title,
              content: data.content,
              coverImage: data.coverImage || '',
              publisherId: data.publisherId,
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
      getAdminNewsDetail(row.id)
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
          deleteAdminNews(row.id)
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
          publishAdminNews(row.id)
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
      uploadAdminNewsCoverImage(this.coverImageFile.raw)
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
          publisherId: this.form.publisherId,
          clubId: this.form.clubId,
          status: this.form.status
        }

        const promise = this.isEditMode
          ? updateAdminNews({ newsId: this.form.newsId, ...newsData })
          : addAdminNews(newsData)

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
        title: '',
        content: '',
        coverImage: '',
        publisherId: null,
        status: '草稿'
      }
      this.coverImageFile = null
    },
    handleExport() {
      const params = {
        title: this.searchForm.title || null,
        publisherName: this.searchForm.publisherName || null,
        clubId: this.searchForm.clubId || null,
        status: this.searchForm.status || null,
        publishTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        publishTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null
      }

      this.$message.info('正在导出，请稍候...')

      exportAdminNewsList(params)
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
      return d.getFullYear() + '-' +
             String(d.getMonth() + 1).padStart(2, '0') + '-' +
             String(d.getDate()).padStart(2, '0') + ' ' +
             String(d.getHours()).padStart(2, '0') + ':' +
             String(d.getMinutes()).padStart(2, '0') + ':' +
             String(d.getSeconds()).padStart(2, '0')
    }
  }
}
</script>

<style scoped>
.news-management {
  padding: 20px;
}

.search-form-wrapper {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
}

.action-buttons {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  text-align: right;
}

.cover-image {
  width: 80px;
  height: 60px;
  object-fit: cover;
  cursor: pointer;
  border-radius: 4px;
}

.cover-image:hover {
  opacity: 0.8;
}

.no-image {
  color: #999;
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
</style>

