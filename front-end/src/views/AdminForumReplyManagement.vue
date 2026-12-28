<template>
  <div class="forum-reply-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="帖子标题">
          <el-input v-model="searchForm.postTitle" placeholder="请输入帖子标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input v-model="searchForm.studentName" placeholder="请输入学生姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="评论时间">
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
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增评论</el-button>
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 评论列表 -->
    <el-table :data="replyList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column prop="postTitle" label="帖子标题" min-width="200" show-overflow-tooltip></el-table-column>
      <el-table-column label="帖子图/视频" min-width="150">
        <template slot-scope="scope">
          <div class="media-thumbnails">
            <!-- 图片缩略图 -->
            <div v-if="getPostImages(scope.row).length > 0" class="image-thumbs">
              <div
                v-for="(imageUrl, index) in getPostImages(scope.row).slice(0, 2)"
                :key="index"
                class="image-thumb"
                @click.stop="handleViewImage(imageUrl)"
              >
                <img :src="imageUrl" alt="帖子图片" />
              </div>
              <div v-if="getPostImages(scope.row).length > 2" class="image-more">
                <span>+{{ getPostImages(scope.row).length - 2 }}</span>
              </div>
            </div>
            <!-- 视频缩略图 -->
            <div v-else-if="scope.row.postVideo" class="video-thumb" @click.stop="handleViewVideo(scope.row.postVideo)">
              <div class="video-placeholder">
                <i class="el-icon-video-camera"></i>
              </div>
              <div class="video-play-icon">
                <i class="el-icon-video-play"></i>
              </div>
            </div>
            <span v-else class="no-media">无</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="studentName" label="学生姓名" min-width="100"></el-table-column>
      <el-table-column prop="content" label="评论内容" min-width="300" show-overflow-tooltip></el-table-column>
      <el-table-column prop="createTime" label="评论时间" min-width="160">
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="280" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="small" type="info" @click="handleEdit(scope.row)">编辑</el-button>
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
        <el-form-item label="所属帖子" prop="postId" v-if="!isEditMode">
          <el-select v-model="form.postId" placeholder="请选择所属帖子" filterable>
            <el-option v-for="post in posts" :key="post.id" :label="post.title" :value="post.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="评论人" prop="studentId" v-if="!isEditMode">
          <el-select v-model="form.studentId" placeholder="请选择评论人" filterable>
            <el-option v-for="user in users" :key="user.id" :label="user.realName || user.username" :value="user.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="评论内容" prop="content">
          <el-input
            type="textarea"
            v-model="form.content"
            placeholder="请输入评论内容"
            :rows="8"
            maxlength="1000"
            show-word-limit
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="formLoading">确定</el-button>
      </div>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      title="评论详情"
      :visible.sync="viewDialogVisible"
      width="700px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="评论ID">{{ viewData.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="帖子标题">{{ viewData.postTitle || '-' }}</el-descriptions-item>
        <el-descriptions-item label="帖子图/视频">
          <div class="media-preview">
            <!-- 图片预览 -->
            <div v-if="getPostImagesFromViewData().length > 0" class="image-preview-list">
              <div
                v-for="(imageUrl, index) in getPostImagesFromViewData()"
                :key="index"
                class="image-preview-item"
                @click="handleViewImage(imageUrl)"
              >
                <img :src="imageUrl" alt="帖子图片" />
              </div>
            </div>
            <!-- 视频预览 -->
            <div v-else-if="viewData.postVideo && viewData.postVideo.trim() !== ''" class="video-preview-item" @click="handleViewVideo(viewData.postVideo)">
              <div class="video-placeholder-large">
                <i class="el-icon-video-camera"></i>
                <p>点击播放视频</p>
              </div>
              <div class="video-play-icon-large">
                <i class="el-icon-video-play"></i>
              </div>
            </div>
            <span v-else>无</span>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="学生姓名">{{ viewData.studentName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="评论内容">
          <div style="white-space: pre-wrap; word-break: break-all;">{{ viewData.content || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="评论时间">{{ formatDateTime(viewData.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer" class="dialog-footer">
        <el-button @click="viewDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>

    <!-- 图片查看对话框 -->
    <el-dialog
      title="查看图片"
      :visible.sync="imageDialogVisible"
      width="800px"
    >
      <div class="image-viewer">
        <img :src="currentImage" :alt="currentImage" style="max-width: 100%; max-height: 600px;">
      </div>
    </el-dialog>

    <!-- 视频查看对话框 -->
    <el-dialog
      title="查看视频"
      :visible.sync="videoDialogVisible"
      width="900px"
    >
      <div class="video-viewer">
        <video :src="currentVideo" controls style="width: 100%; max-height: 600px;"></video>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAdminForumReplyList, getAdminForumReplyDetail, addAdminForumReply, updateAdminForumReply, deleteAdminForumReply, exportAdminForumReplyList } from '@/api/forum'
import { getAdminForumPostList } from '@/api/forum'
import { getUserList } from '@/api/user'

export default {
  name: 'AdminForumReplyManagement',
  data() {
    return {
      searchForm: {
        postTitle: '',
        studentName: '',
        timeRange: []
      },
      replyList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      isEditMode: false,
      form: {
        replyId: null,
        postId: null,
        studentId: null,
        content: ''
      },
      rules: {
        postId: [{ required: true, message: '请选择所属帖子', trigger: 'change' }],
        studentId: [{ required: true, message: '请选择评论人', trigger: 'change' }],
        content: [
          { required: true, message: '请输入评论内容', trigger: 'blur' },
          { min: 1, max: 1000, message: '评论内容长度在1到1000个字符之间', trigger: 'blur' }
        ]
      },
      formLoading: false,
      viewData: {},
      dialogTitle: '新增评论',
      posts: [],
      users: [],
      imageDialogVisible: false,
      currentImage: '',
      videoDialogVisible: false,
      currentVideo: ''
    }
  },
  mounted() {
    this.loadReplyList()
    this.loadPosts()
    this.loadUsers()
  },
  methods: {
    loadReplyList() {
      this.isLoading = true
      const params = {
        postTitle: this.searchForm.postTitle || null,
        studentName: this.searchForm.studentName || null,
        createTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        createTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getAdminForumReplyList(params)
        .then(response => {
          if (response.data.success) {
            this.replyList = response.data.data.replies || []
            this.total = response.data.data.total || 0
          } else {
            this.$message.error(response.data.message || '加载评论列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载评论列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    loadPosts() {
      getAdminForumPostList({ pageNumber: 1, pageSize: 1000 })
        .then(response => {
          if (response.data.success) {
            this.posts = response.data.data.posts || []
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    loadUsers() {
      getUserList({ role: '学生', pageNumber: 1, pageSize: 1000 })
        .then(response => {
          if (response.data.success) {
            this.users = response.data.data.users || []
          }
        })
        .catch(error => {
          console.error(error)
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadReplyList()
    },
    handleReset() {
      this.searchForm = {
        postTitle: '',
        studentName: '',
        timeRange: []
      }
      this.pageNumber = 1
      this.loadReplyList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadReplyList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadReplyList()
    },
    handleAdd() {
      this.isEditMode = false
      this.dialogTitle = '新增评论'
      this.form = {
        replyId: null,
        postId: null,
        studentId: null,
        content: ''
      }
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑评论'
      getAdminForumReplyDetail(row.id)
        .then(response => {
          if (response.data.success) {
            const data = response.data.data
            this.form = {
              replyId: data.id,
              postId: data.postId,
              studentId: data.studentId,
              content: data.content
            }
            this.dialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取评论详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取评论详情异常')
          console.error(error)
        })
    },
    handleView(row) {
      getAdminForumReplyDetail(row.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data || {}
            // 确保字段存在，如果没有则从row中获取
            if (!this.viewData.postTitle && row.postTitle) {
              this.viewData.postTitle = row.postTitle
            }
            if (!this.viewData.postImages && row.postImages) {
              this.viewData.postImages = row.postImages
            }
            if (!this.viewData.postVideo && row.postVideo) {
              this.viewData.postVideo = row.postVideo
            }
            this.viewDialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取评论详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取评论详情异常')
          console.error(error)
        })
    },
    handleDelete(row) {
      this.$confirm('确定要删除这条评论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteAdminForumReply(row.id)
          .then(response => {
            if (response.data.success) {
              this.$message.success('删除成功')
              this.loadReplyList()
            } else {
              this.$message.error(response.data.message || '删除失败')
            }
          })
          .catch(error => {
            this.$message.error('删除异常')
            console.error(error)
          })
      }).catch(() => {})
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) {
          return false
        }
        this.formLoading = true
        if (this.isEditMode) {
          updateAdminForumReply(this.form.replyId, this.form.content)
            .then(response => {
              if (response.data.success) {
                this.$message.success('编辑成功')
                this.dialogVisible = false
                this.loadReplyList()
              } else {
                this.$message.error(response.data.message || '编辑失败')
              }
            })
            .catch(error => {
              this.$message.error('编辑异常')
              console.error(error)
            })
            .finally(() => {
              this.formLoading = false
            })
        } else {
          addAdminForumReply(this.form.postId, this.form.studentId, this.form.content)
            .then(response => {
              if (response.data.success) {
                this.$message.success('新增成功')
                this.dialogVisible = false
                this.loadReplyList()
              } else {
                this.$message.error(response.data.message || '新增失败')
              }
            })
            .catch(error => {
              this.$message.error('新增异常')
              console.error(error)
            })
            .finally(() => {
              this.formLoading = false
            })
        }
      })
    },
    handleDialogClose() {
      this.$refs.form.resetFields()
      this.form = {
        replyId: null,
        postId: null,
        studentId: null,
        content: ''
      }
    },
    handleExport() {
      const params = {
        postTitle: this.searchForm.postTitle || null,
        studentName: this.searchForm.studentName || null,
        createTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        createTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null
      }
      
      this.$message.info('正在导出，请稍候...')
      
      exportAdminForumReplyList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'forum_reply_list.xlsx')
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
    formatDateTime(date) {
      if (!date) return '-'
      const d = new Date(date)
      return d.getFullYear() + '-' + 
             String(d.getMonth() + 1).padStart(2, '0') + '-' + 
             String(d.getDate()).padStart(2, '0') + ' ' +
             String(d.getHours()).padStart(2, '0') + ':' +
             String(d.getMinutes()).padStart(2, '0') + ':' +
             String(d.getSeconds()).padStart(2, '0')
    },
    getPostImages(reply) {
      if (!reply.postImages || reply.postImages.trim() === '') {
        return []
      }
      return reply.postImages.split(',').filter(url => url.trim() !== '')
    },
    getPostImagesFromViewData() {
      if (!this.viewData || !this.viewData.postImages || this.viewData.postImages.trim() === '') {
        return []
      }
      return this.viewData.postImages.split(',').filter(url => url.trim() !== '')
    },
    handleViewImage(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
    },
    handleViewVideo(videoUrl) {
      this.currentVideo = videoUrl
      this.videoDialogVisible = true
    }
  }
}
</script>

<style scoped>
.forum-reply-management {
  padding: 20px;
  background: white;
  border-radius: 8px;
}

.search-form-wrapper {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 6px;
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.search-form >>> .el-form-item {
  margin-bottom: 0;
}

.action-buttons {
  margin-bottom: 20px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 媒体缩略图样式 */
.media-thumbnails {
  display: flex;
  align-items: center;
  gap: 8px;
}

.image-thumbs {
  display: flex;
  gap: 6px;
  align-items: center;
}

.image-thumb {
  width: 60px;
  height: 60px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
}

.image-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-thumb:hover {
  border-color: #409eff;
}

.image-more {
  width: 60px;
  height: 60px;
  background: #f5f7fa;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #909399;
  cursor: pointer;
}

.image-more:hover {
  background: #e4e7ed;
}

.video-thumb {
  position: relative;
  width: 60px;
  height: 60px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.video-thumb:hover {
  border-color: #409eff;
}

.video-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 20px;
}

.video-play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #409eff;
  font-size: 24px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.no-media {
  color: #909399;
  font-size: 13px;
}

/* 详情对话框中的媒体预览 */
.media-preview {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.image-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-preview-item {
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
}

.image-preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-preview-item:hover {
  border-color: #409eff;
}

.video-preview-item {
  position: relative;
  width: 300px;
  height: 200px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.video-preview-item:hover {
  border-color: #409eff;
}

.video-placeholder-large {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 48px;
}

.video-placeholder-large p {
  margin-top: 10px;
  font-size: 14px;
}

.video-play-icon-large {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #409eff;
  font-size: 48px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-viewer {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}

.video-viewer {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 300px;
}
</style>

