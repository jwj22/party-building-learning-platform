<template>
  <div class="announcement-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="公告标题">
          <el-input v-model="searchForm.title" placeholder="请输入公告标题" clearable></el-input>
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
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增公告</el-button>
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 公告列表 -->
    <el-table :data="announcementList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip></el-table-column>
      <el-table-column label="图片" min-width="120">
        <template slot-scope="scope">
          <div v-if="getImageList(scope.row.images).length > 0" class="images-preview">
            <img
              v-for="(image, index) in getImageList(scope.row.images).slice(0, 3)"
              :key="index"
              :src="image"
              alt="公告图片"
              class="image-preview-item"
              @click="handleViewImages(getImageList(scope.row.images), index)"
            >
            <div v-if="getImageList(scope.row.images).length > 3" class="image-more">+{{ getImageList(scope.row.images).length - 3 }}</div>
          </div>
          <span v-else>-</span>
        </template>
      </el-table-column>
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
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题"></el-input>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" rows="6" placeholder="请输入公告内容"></el-input>
        </el-form-item>
        <el-form-item label="图片" prop="images">
          <div class="images-upload-wrapper">
            <el-upload
              action=""
              :auto-upload="false"
              :on-change="handleImageChange"
              :on-remove="handleImageRemove"
              accept="image/*"
              :limit="5"
              :file-list="imageFileList"
            >
              <el-button slot="trigger" size="small" type="primary">选择图片</el-button>
              <el-button size="small" type="info" @click="handleUploadImage" :loading="imageUploading" :disabled="!currentImageFile">上传</el-button>
            </el-upload>
            <div class="upload-tip">最多上传5张图片</div>
            <div v-if="imageList.length > 0" class="images-preview-list">
              <div v-for="(image, index) in imageList" :key="index" class="image-item">
                <img :src="image" alt="图片预览" class="image-preview">
                <el-button size="mini" type="danger" icon="el-icon-delete" circle @click="handleRemoveImage(index)" class="image-delete-btn"></el-button>
              </div>
            </div>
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
import { getAdminAnnouncementList, addAdminAnnouncement, updateAdminAnnouncement, deleteAdminAnnouncement, getAdminAnnouncementDetail, publishAdminAnnouncement, exportAdminAnnouncementList, uploadAdminAnnouncementImage } from '@/api/announcement'

export default {
  name: 'AdminAnnouncementManagement',
  data() {
    return {
      searchForm: {
        title: '',
        timeRange: []
      },
      announcementList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      imageDialogVisible: false,
      isEditMode: false,
      form: {
        announcementId: null,
        title: '',
        content: '',
        images: '',
        publisherId: null,
        status: '草稿'
      },
      rules: {
        title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }, { min: 1, max: 200, message: '标题长度在 1 到 200 个字符', trigger: 'blur' }],
        content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      },
      formLoading: false,
      dialogTitle: '新增公告',
      viewData: {},
      imageList: [],
      imageFileList: [],
      currentImageFile: null,
      imageUploading: false,
      imageViewList: [],
      currentImageIndex: 0,
      currentImageUrl: ''
    }
  },
  computed: {
    userInfo() {
      const userStr = localStorage.getItem('userInfo')
      return userStr ? JSON.parse(userStr) : null
    }
  },
  mounted() {
    this.loadAnnouncementList()
  },
  methods: {
    loadAnnouncementList() {
      this.isLoading = true
      const params = {
        title: this.searchForm.title || null,
        publishTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        publishTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getAdminAnnouncementList(params)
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
          this.isLoading = false
        })
    },
    getImageList(images) {
      if (!images || images.trim() === '') {
        return []
      }
      return images.split(',').filter(url => url.trim() !== '')
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadAnnouncementList()
    },
    handleReset() {
      this.searchForm = {
        title: '',
        timeRange: []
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
    handleAdd() {
      this.isEditMode = false
      this.dialogTitle = '新增公告'
      this.form = {
        announcementId: null,
        title: '',
        content: '',
        images: '',
        publisherId: this.userInfo ? this.userInfo.userId : null,
        status: '草稿'
      }
      this.imageList = []
      this.imageFileList = []
      this.currentImageFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑公告'
      getAdminAnnouncementDetail(row.id)
        .then(response => {
          if (response.data.success) {
            const data = response.data.data
            this.form = {
              announcementId: data.id,
              title: data.title,
              content: data.content,
              images: data.images || '',
              publisherId: data.publisherId,
              status: data.status || '草稿'
            }
            this.imageList = this.getImageList(data.images || '')
            this.imageFileList = []
            this.currentImageFile = null
            this.dialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取公告详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取公告详情异常')
          console.error(error)
        })
    },
    handleView(row) {
      getAdminAnnouncementDetail(row.id)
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
    handleDelete(row) {
      this.$confirm('删除后无法恢复，确定要删除该公告吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          deleteAdminAnnouncement(row.id)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除成功')
                this.loadAnnouncementList()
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
      this.$confirm('确定要发布该公告吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          publishAdminAnnouncement(row.id)
            .then(response => {
              if (response.data.success) {
                this.$message.success('发布成功')
                this.loadAnnouncementList()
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
    handleSave() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }

        this.formLoading = true

        const images = this.imageList.length > 0 ? this.imageList.join(',') : null
        const announcementData = {
          title: this.form.title,
          content: this.form.content,
          images: images,
          publisherId: this.form.publisherId,
          status: this.form.status
        }

        const promise = this.isEditMode
          ? updateAdminAnnouncement({ announcementId: this.form.announcementId, ...announcementData })
          : addAdminAnnouncement(announcementData)

        promise
          .then(response => {
            if (response.data.success) {
              this.$message.success(this.isEditMode ? '编辑成功' : '添加成功')
              this.dialogVisible = false
              this.loadAnnouncementList()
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
        announcementId: null,
        title: '',
        content: '',
        images: '',
        publisherId: this.userInfo ? this.userInfo.userId : null,
        status: '草稿'
      }
      this.imageList = []
      this.imageFileList = []
      this.currentImageFile = null
    },
    handleImageChange(file, fileList) {
      this.currentImageFile = file.raw
      this.imageFileList = fileList
    },
    handleImageRemove(file, fileList) {
      this.imageFileList = fileList
      this.currentImageFile = null
    },
    async handleUploadImage() {
      if (!this.currentImageFile) {
        this.$message.warning('请先选择图片')
        return
      }
      if (this.imageList.length >= 5) {
        this.$message.warning('最多只能上传5张图片')
        return
      }
      this.imageUploading = true
      try {
        const response = await uploadAdminAnnouncementImage(this.currentImageFile)
        if (response.data.success) {
          this.imageList.push(response.data.data.imageUrl)
          this.currentImageFile = null
          this.imageFileList = []
          this.$message.success('图片上传成功')
        } else {
          this.$message.error(response.data.message || '图片上传失败')
        }
      } catch (error) {
        this.$message.error('图片上传异常')
        console.error(error)
      } finally {
        this.imageUploading = false
      }
    },
    handleRemoveImage(index) {
      this.imageList.splice(index, 1)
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
    },
    handleExport() {
      const params = {
        title: this.searchForm.title || null,
        publishTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        publishTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null
      }

      this.$message.info('正在导出，请稍候...')

      exportAdminAnnouncementList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'announcement_list.xlsx')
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
.announcement-management {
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

.view-detail {
  padding: 10px 0;
}

.images-preview {
  display: flex;
  align-items: center;
  gap: 8px;
}

.image-preview-item {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #dcdfe6;
}

.image-more {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  color: #909399;
  font-size: 12px;
}

.images-upload-wrapper {
  width: 100%;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.images-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.image-item {
  position: relative;
  width: 100px;
  height: 100px;
}

.image-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}

.image-delete-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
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

