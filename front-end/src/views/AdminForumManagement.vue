<template>
  <div class="forum-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="帖子标题">
          <el-input v-model="searchForm.title" placeholder="请输入帖子标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="所属板块">
          <el-input v-model="searchForm.clubName" placeholder="请输入板块名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="发布人">
          <el-input v-model="searchForm.studentName" placeholder="请输入发布人姓名" clearable></el-input>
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
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增帖子</el-button>
    </div>

    <!-- 帖子列表 -->
    <el-table :data="postList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column prop="title" label="帖子标题" min-width="200" show-overflow-tooltip></el-table-column>
      <el-table-column prop="clubName" label="所属板块" min-width="150"></el-table-column>
      <el-table-column prop="studentName" label="发布人" min-width="100"></el-table-column>
      <el-table-column prop="viewCount" label="浏览量" min-width="80"></el-table-column>
      <el-table-column prop="replyCount" label="回复数" min-width="80"></el-table-column>
      <el-table-column prop="likeCount" label="点赞数" min-width="80"></el-table-column>
      <el-table-column prop="isTop" label="是否置顶" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.isTop === '是' ? 'danger' : 'info'" size="small">
            {{ scope.row.isTop }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isEssence" label="是否精华" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.isEssence === '是' ? 'warning' : 'info'" size="small">
            {{ scope.row.isEssence }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="图片" min-width="150">
        <template slot-scope="scope">
          <div v-if="getImageList(scope.row.images).length > 0" class="post-images-preview">
            <div
              v-for="(imageUrl, index) in getImageList(scope.row.images).slice(0, 3)"
              :key="index"
              class="image-thumb"
              @click.stop="handleViewImages(getImageList(scope.row.images), index)"
            >
              <img :src="imageUrl" alt="帖子图片" />
            </div>
            <div v-if="getImageList(scope.row.images).length > 3" class="image-more" @click.stop="handleViewImages(getImageList(scope.row.images), 3)">
              <span>+{{ getImageList(scope.row.images).length - 3 }}</span>
            </div>
          </div>
          <span v-else class="no-media">-</span>
        </template>
      </el-table-column>
      <el-table-column label="视频" min-width="120">
        <template slot-scope="scope">
          <div v-if="scope.row.video" class="post-video-preview" @click.stop="handleViewVideo(scope.row.video)">
            <div class="video-thumb">
              <div class="video-placeholder">
                <i class="el-icon-video-camera"></i>
              </div>
              <div class="video-play-icon">
                <i class="el-icon-video-play"></i>
              </div>
            </div>
          </div>
          <span v-else class="no-media">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" min-width="160">
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="300" fixed="right">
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
      width="900px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-form-item label="所属板块" prop="clubId" v-if="!isEditMode">
          <el-select v-model="form.clubId" placeholder="请选择所属板块" filterable>
            <el-option v-for="club in clubs" :key="club.id" :label="club.clubName" :value="club.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发布人" prop="studentId" v-if="!isEditMode">
          <el-select v-model="form.studentId" placeholder="请选择发布人" filterable>
            <el-option v-for="user in users" :key="user.id" :label="user.realName || user.username" :value="user.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="帖子标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入帖子标题" maxlength="200" show-word-limit></el-input>
        </el-form-item>
        <el-form-item label="帖子内容" prop="content">
          <el-input
            type="textarea"
            v-model="form.content"
            placeholder="请输入帖子内容"
            :rows="10"
            maxlength="5000"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item label="是否置顶">
          <el-radio-group v-model="form.isTop">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="是否精华">
          <el-radio-group v-model="form.isEssence">
            <el-radio label="是">是</el-radio>
            <el-radio label="否">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="上传图片">
          <div class="upload-section">
            <div class="image-preview-list">
              <div v-for="(image, index) in imageList" :key="index" class="image-preview-item">
                <img :src="image" alt="图片预览">
                <el-button
                  type="danger"
                  icon="el-icon-delete"
                  size="mini"
                  circle
                  class="delete-image-btn"
                  @click="handleRemoveImage(index)"
                ></el-button>
              </div>
              <div v-if="imageList.length < 5" class="image-upload-item">
                <el-upload
                  action=""
                  :auto-upload="false"
                  :on-change="handleImageChange"
                  accept="image/*"
                  :show-file-list="false"
                >
                  <el-button slot="trigger" size="small" type="primary" icon="el-icon-plus">选择图片</el-button>
                  <el-button size="small" type="info" @click="handleUploadImage" :loading="imageUploading" :disabled="!currentImageFile">上传</el-button>
                </el-upload>
              </div>
            </div>
            <div class="upload-tip">最多可上传5张图片</div>
          </div>
        </el-form-item>
        <el-form-item label="上传视频">
          <div class="upload-section">
            <el-upload
              action=""
              :auto-upload="false"
              :on-change="handleVideoChange"
              :on-remove="handleVideoRemove"
              :file-list="videoList"
              accept="video/*"
              :limit="1"
            >
              <el-button slot="trigger" size="small" type="primary">选择视频</el-button>
              <el-button size="small" type="info" @click="handleUploadVideo" :loading="videoUploading" :disabled="!currentVideoFile">上传</el-button>
            </el-upload>
            <div class="upload-tip">最多上传1个视频，大小不超过200MB</div>
            <div v-if="videoList.length > 0 && videoList[0].url" class="video-preview">
              <video :src="videoList[0].url" controls style="max-width: 100%; max-height: 300px;"></video>
            </div>
          </div>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="formLoading">保存</el-button>
      </span>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      title="帖子详情"
      :visible.sync="viewDialogVisible"
      width="800px"
      :show-close="true"
    >
      <div class="view-detail">
        <el-form label-width="120px">
          <el-form-item label="所属板块">
            <span>{{ viewData.clubName || '-' }}</span>
          </el-form-item>
          <el-form-item label="发布人">
            <span>{{ viewData.studentName || '-' }}</span>
          </el-form-item>
          <el-form-item label="帖子标题">
            <span>{{ viewData.title }}</span>
          </el-form-item>
          <el-form-item label="帖子内容">
            <div style="white-space: pre-wrap; word-break: break-word;">{{ viewData.content || '-' }}</div>
          </el-form-item>
          <el-form-item label="浏览量">
            <span>{{ viewData.viewCount || 0 }}</span>
          </el-form-item>
          <el-form-item label="回复数">
            <span>{{ viewData.replyCount || 0 }}</span>
          </el-form-item>
          <el-form-item label="点赞数">
            <span>{{ viewData.likeCount || 0 }}</span>
          </el-form-item>
          <el-form-item label="是否置顶">
            <el-tag :type="viewData.isTop === '是' ? 'danger' : 'info'" size="small">
              {{ viewData.isTop }}
            </el-tag>
          </el-form-item>
          <el-form-item label="是否精华">
            <el-tag :type="viewData.isEssence === '是' ? 'warning' : 'info'" size="small">
              {{ viewData.isEssence }}
            </el-tag>
          </el-form-item>
          <el-form-item label="图片" v-if="getImageList(viewData.images).length > 0">
            <div class="images-view-list">
              <img
                v-for="(image, index) in getImageList(viewData.images)"
                :key="index"
                :src="image"
                alt="帖子图片"
                class="image-view-item"
                @click="handleViewImages(getImageList(viewData.images), index)"
              >
            </div>
          </el-form-item>
          <el-form-item label="视频" v-if="viewData.video">
            <video :src="viewData.video" controls style="max-width: 100%; max-height: 300px;"></video>
          </el-form-item>
          <el-form-item label="发布时间">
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
            <img :src="currentImageUrl" alt="帖子图片" class="image-display">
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

    <!-- 视频查看对话框 -->
    <el-dialog
      title="查看视频"
      :visible.sync="videoDialogVisible"
      width="800px"
      @close="handleVideoDialogClose"
    >
      <div class="video-viewer">
        <video :src="currentVideoUrl" controls style="width: 100%; max-height: 600px;"></video>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAdminForumPostList, addAdminForumPost, updateAdminForumPost, deleteAdminForumPost, getAdminForumPostDetail, uploadAdminForumImage, uploadAdminForumVideo } from '@/api/forum'
import { getClubList } from '@/api/club'
import { getUserList } from '@/api/user'

export default {
  name: 'AdminForumManagement',
  data() {
    return {
      searchForm: {
        title: '',
        clubName: '',
        studentName: '',
        timeRange: []
      },
      postList: [],
      clubs: [],
      users: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      imageDialogVisible: false,
      videoDialogVisible: false,
      currentVideoUrl: '',
      isEditMode: false,
      form: {
        postId: null,
        clubId: null,
        studentId: null,
        title: '',
        content: '',
        isTop: '否',
        isEssence: '否',
        images: '',
        video: ''
      },
      rules: {
        clubId: [{ required: true, message: '请选择所属板块', trigger: 'change' }],
        studentId: [{ required: true, message: '请选择发布人', trigger: 'change' }],
        title: [{ required: true, message: '请输入帖子标题', trigger: 'blur' }, { min: 1, max: 200, message: '标题长度在 1 到 200 个字符', trigger: 'blur' }],
        content: [{ required: true, message: '请输入帖子内容', trigger: 'blur' }, { min: 1, max: 5000, message: '内容长度在 1 到 5000 个字符', trigger: 'blur' }]
      },
      formLoading: false,
      dialogTitle: '新增帖子',
      viewData: {},
      imageList: [],
      currentImageFile: null,
      imageUploading: false,
      videoList: [],
      currentVideoFile: null,
      videoUploading: false,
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
    this.loadPostList()
    this.loadClubs()
    this.loadUsers()
  },
  methods: {
    loadClubs() {
      getClubList({ pageNumber: 1, pageSize: 1000 })
        .then(response => {
          if (response.data.success) {
            this.clubs = response.data.data.clubs || []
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
    loadPostList() {
      this.isLoading = true
      const params = {
        title: this.searchForm.title || null,
        clubName: this.searchForm.clubName || null,
        studentName: this.searchForm.studentName || null,
        createTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        createTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getAdminForumPostList(params)
        .then(response => {
          if (response.data.success) {
            this.postList = response.data.data.posts || []
            this.total = response.data.data.total || 0
          } else {
            this.$message.error(response.data.message || '加载帖子列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载帖子列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadPostList()
    },
    handleReset() {
      this.searchForm = {
        title: '',
        clubName: '',
        studentName: '',
        timeRange: []
      }
      this.pageNumber = 1
      this.loadPostList()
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
    handleAdd() {
      this.isEditMode = false
      this.dialogTitle = '新增帖子'
      this.form = {
        postId: null,
        clubId: null,
        studentId: null,
        title: '',
        content: '',
        isTop: '否',
        isEssence: '否',
        images: '',
        video: ''
      }
      this.imageList = []
      this.videoList = []
      this.currentImageFile = null
      this.currentVideoFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑帖子'
      getAdminForumPostDetail(row.id)
        .then(response => {
          if (response.data.success) {
            const data = response.data.data
            this.form = {
              postId: data.id,
              clubId: data.clubId,
              studentId: data.studentId,
              title: data.title,
              content: data.content,
              isTop: data.isTop || '否',
              isEssence: data.isEssence || '否',
              images: data.images || '',
              video: data.video || ''
            }
            this.imageList = this.getImageList(data.images)
            if (data.video) {
              this.videoList = [{ url: data.video, name: '视频' }]
            } else {
              this.videoList = []
            }
            this.dialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取帖子详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取帖子详情异常')
          console.error(error)
        })
    },
    handleView(row) {
      getAdminForumPostDetail(row.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data
            this.viewDialogVisible = true
          } else {
            this.$message.error(response.data.message || '获取帖子详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取帖子详情异常')
          console.error(error)
        })
    },
    handleDelete(row) {
      this.$confirm('确定要删除该帖子吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          deleteAdminForumPost(row.id)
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
    handleImageChange(file, fileList) {
      this.currentImageFile = file.raw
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
        const response = await uploadAdminForumImage(this.currentImageFile)
        if (response.data.success) {
          this.imageList.push(response.data.data.imageUrl)
          this.currentImageFile = null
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
    handleVideoChange(file, fileList) {
      if (fileList.length > 1) {
        this.$message.warning('最多只能上传1个视频')
        this.videoList = fileList.slice(0, 1)
        return
      }
      const maxSize = 200 * 1024 * 1024
      if (file.raw && file.raw.size > maxSize) {
        this.$message.error('视频文件大小不能超过200MB')
        this.videoList = []
        return
      }
      this.currentVideoFile = file.raw
      if (file.raw) {
        const url = URL.createObjectURL(file.raw)
        file.url = url
      }
      this.videoList = fileList
    },
    handleVideoRemove(file, fileList) {
      if (file.url && file.url.startsWith('blob:')) {
        URL.revokeObjectURL(file.url)
      }
      this.videoList = fileList
      this.currentVideoFile = null
    },
    async handleUploadVideo() {
      if (!this.currentVideoFile) {
        this.$message.warning('请先选择视频')
        return
      }
      this.videoUploading = true
      try {
        const response = await uploadAdminForumVideo(this.currentVideoFile)
        if (response.data.success) {
          this.videoList = [{ url: response.data.data.videoUrl, name: '视频' }]
          this.currentVideoFile = null
          this.$message.success('视频上传成功')
        } else {
          this.$message.error(response.data.message || '视频上传失败')
        }
      } catch (error) {
        this.$message.error('视频上传异常')
        console.error(error)
      } finally {
        this.videoUploading = false
      }
    },
    handleSave() {
      this.$refs.form.validate(valid => {
        if (valid) {
          this.formLoading = true
          const images = this.imageList.length > 0 ? this.imageList.join(',') : null
          const video = this.videoList.length > 0 && this.videoList[0].url ? this.videoList[0].url : null

          if (this.isEditMode) {
            // 编辑
            updateAdminForumPost(this.form.postId, this.form.title, this.form.content, this.form.isTop, this.form.isEssence, images, video)
              .then(response => {
                if (response.data.success) {
                  this.$message.success('编辑成功')
                  this.dialogVisible = false
                  this.loadPostList()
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
            // 新增
            addAdminForumPost(this.form.clubId, this.form.studentId, this.form.title, this.form.content, this.form.isTop, this.form.isEssence, images, video)
              .then(response => {
                if (response.data.success) {
                  this.$message.success('新增成功')
                  this.dialogVisible = false
                  this.loadPostList()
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
        }
      })
    },
    handleDialogClose() {
      this.$refs.form.resetFields()
      this.imageList = []
      this.videoList = []
      this.currentImageFile = null
      this.currentVideoFile = null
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
        String(d.getMinutes()).padStart(2, '0') +
        ':' +
        String(d.getSeconds()).padStart(2, '0')
      )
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
    },
    handleViewVideo(videoUrl) {
      this.currentVideoUrl = videoUrl
      this.videoDialogVisible = true
    },
    handleVideoDialogClose() {
      this.currentVideoUrl = ''
    }
  }
}
</script>

<style scoped>
.forum-management {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
}

.search-form-wrapper {
  background: white;
  padding: 20px;
  border-radius: 8px;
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

.action-buttons {
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px;
  background: white;
  border-radius: 8px;
  margin-top: 20px;
}

.upload-section {
  width: 100%;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.image-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-preview-item {
  position: relative;
  width: 120px;
  height: 120px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  overflow: hidden;
}

.image-preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.delete-image-btn {
  position: absolute;
  top: 5px;
  right: 5px;
}

.image-upload-item {
  width: 120px;
  height: 120px;
  border: 1px dashed #d1d5db;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.video-preview {
  margin-top: 12px;
}

.view-detail {
  padding: 10px 0;
}

.images-view-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-view-item {
  width: 150px;
  height: 150px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  cursor: pointer;
  object-fit: cover;
  transition: transform 0.3s;
}

.image-view-item:hover {
  transform: scale(1.05);
}

.image-viewer {
  padding: 20px;
}

.image-viewer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
}

.image-wrapper {
  position: relative;
  max-width: 700px;
  max-height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-display {
  max-width: 100%;
  max-height: 600px;
  border-radius: 8px;
}

.image-counter {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 5px 15px;
  border-radius: 4px;
  font-size: 14px;
}

.image-nav-btn {
  width: 50px;
  height: 50px;
  font-size: 20px;
}

.post-images-preview {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.image-thumb {
  width: 60px;
  height: 60px;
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
  width: 60px;
  height: 60px;
  border-radius: 6px;
  background: #f3f4f6;
  border: 1px dashed #d1d5db;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  color: #6b7280;
  font-size: 12px;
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
  width: 80px;
  height: 60px;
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

.video-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 20px;
}

.video-play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 28px;
  height: 28px;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  pointer-events: none;
}

.no-media {
  color: #909399;
  font-size: 14px;
}

.video-viewer {
  padding: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>

