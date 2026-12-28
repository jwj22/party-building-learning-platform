<template>
  <div class="activity-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.activityName" placeholder="请输入活动名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="searchForm.activityType" placeholder="请选择活动类型" clearable>
            <el-option label="竞赛类" value="竞赛类"></el-option>
            <el-option label="讲座类" value="讲座类"></el-option>
            <el-option label="培训类" value="培训类"></el-option>
            <el-option label="演出类" value="演出类"></el-option>
            <el-option label="体育类" value="体育类"></el-option>
            <el-option label="展示类" value="展示类"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="活动状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" value="草稿"></el-option>
            <el-option label="待审核" value="待审核"></el-option>
            <el-option label="已通过" value="已通过"></el-option>
            <el-option label="已拒绝" value="已拒绝"></el-option>
            <el-option label="进行中" value="进行中"></el-option>
            <el-option label="已结束" value="已结束"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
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
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增活动</el-button>
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 活动列表 -->
    <el-table :data="activityList" stripe border :loading="isLoading" style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column label="活动海报" min-width="120">
        <template slot-scope="scope">
          <div class="posters-preview" v-if="scope.row.posters && scope.row.posters.length > 0">
            <div class="poster-stack" @click="handleViewPosters(scope.row.posters)">
              <img
                v-for="(poster, index) in getPosterList(scope.row.posters).slice(0, 3)"
                :key="index"
                :src="poster"
                :alt="scope.row.activityName"
                :style="{ zIndex: 3 - index, marginLeft: index * 15 + 'px' }"
                class="poster-item"
              />
            </div>
          </div>
          <div v-else class="poster-placeholder">暂无海报</div>
        </template>
      </el-table-column>
      <el-table-column prop="clubName" label="所属板块" min-width="150"></el-table-column>
      <el-table-column prop="activityName" label="活动名称" min-width="150"></el-table-column>
      <el-table-column prop="activityType" label="活动类型" min-width="100"></el-table-column>
      <el-table-column prop="startTime" label="活动时间" min-width="160">
        <template slot-scope="scope">
          {{ formatDateTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="location" label="活动地点" min-width="120"></el-table-column>
      <el-table-column prop="participantLimit" label="参与人数限制" min-width="120"></el-table-column>
      <el-table-column prop="status" label="活动状态" min-width="100">
        <template slot-scope="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="400" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看详情</el-button>
          <el-button size="small" type="info" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="success" @click="handleApprove(scope.row)" v-if="scope.row.status === '待审核'">审核通过</el-button>
          <el-button size="small" type="danger" @click="handleReject(scope.row)" v-if="scope.row.status === '待审核'">审核拒绝</el-button>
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
      width="800px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-form-item label="所属板块" prop="clubId">
          <el-select v-model="form.clubId" placeholder="请选择所属板块" :disabled="isEditMode">
            <el-option v-for="club in clubs" :key="club.id" :label="club.clubName" :value="club.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="活动海报" prop="posters">
          <div class="posters-upload-wrapper">
            <div class="posters-preview-list">
              <div v-for="(poster, index) in posterList" :key="index" class="poster-preview-item">
                <img :src="poster" alt="海报预览">
                <el-button
                  type="danger"
                  icon="el-icon-delete"
                  size="mini"
                  circle
                  class="delete-poster-btn"
                  @click="handleRemovePoster(index)"
                ></el-button>
              </div>
              <div v-if="posterList.length < 3" class="poster-upload-item">
                <el-upload
                  action=""
                  :auto-upload="false"
                  :on-change="handlePosterChange"
                  accept="image/*"
                  :show-file-list="false"
                >
                  <el-button slot="trigger" size="small" type="primary" icon="el-icon-plus">选择图片</el-button>
                  <el-button size="small" type="info" @click="handleUploadPoster" :loading="posterUploading" :disabled="!currentPosterFile">上传</el-button>
                </el-upload>
              </div>
            </div>
            <div class="poster-upload-tip">最多可上传3张海报</div>
          </div>
        </el-form-item>
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="请输入活动名称"></el-input>
        </el-form-item>
        <el-form-item label="活动类型" prop="activityType">
          <el-select v-model="form.activityType" placeholder="请选择活动类型">
            <el-option label="竞赛类" value="竞赛类"></el-option>
            <el-option label="讲座类" value="讲座类"></el-option>
            <el-option label="培训类" value="培训类"></el-option>
            <el-option label="演出类" value="演出类"></el-option>
            <el-option label="体育类" value="体育类"></el-option>
            <el-option label="展示类" value="展示类"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="活动时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="请选择活动时间"
            format="yyyy-MM-dd HH:mm:ss"
            value-format="yyyy-MM-dd HH:mm:ss"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            format="yyyy-MM-dd HH:mm:ss"
            value-format="yyyy-MM-dd HH:mm:ss"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="请输入活动地点"></el-input>
        </el-form-item>
        <el-form-item label="活动简介" prop="description">
          <el-input v-model="form.description" type="textarea" rows="4" placeholder="请输入活动简介"></el-input>
        </el-form-item>
        <el-form-item label="参与人数限制" prop="participantLimit">
          <el-input-number v-model="form.participantLimit" :min="1" :max="10000" placeholder="请输入参与人数限制"></el-input-number>
        </el-form-item>
        <el-form-item label="活动状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择活动状态">
            <el-option label="待审核" value="待审核"></el-option>
            <el-option label="已通过" value="已通过"></el-option>
            <el-option label="已拒绝" value="已拒绝"></el-option>
            <el-option label="进行中" value="进行中"></el-option>
            <el-option label="已结束" value="已结束"></el-option>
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
      title="活动详情"
      :visible.sync="viewDialogVisible"
      width="800px"
      :show-close="true"
    >
      <div class="view-detail">
        <div class="posters-section" v-if="viewData.posters && viewData.posters.length > 0">
          <div class="posters-view-list">
            <img
              v-for="(poster, index) in getPosterList(viewData.posters)"
              :key="index"
              :src="poster"
              alt="活动海报"
              class="poster-view-item"
              @click="handleViewPosters(getPosterList(viewData.posters), index)"
            >
          </div>
        </div>
        <el-form label-width="120px">
          <el-form-item label="所属板块">
            <span>{{ viewData.clubName || '-' }}</span>
          </el-form-item>
          <el-form-item label="活动名称">
            <span>{{ viewData.activityName }}</span>
          </el-form-item>
          <el-form-item label="活动类型">
            <span>{{ viewData.activityType || '-' }}</span>
          </el-form-item>
          <el-form-item label="活动时间">
            <span>{{ formatDateTime(viewData.startTime) }}</span>
          </el-form-item>
          <el-form-item label="结束时间">
            <span>{{ formatDateTime(viewData.endTime) }}</span>
          </el-form-item>
          <el-form-item label="活动地点">
            <span>{{ viewData.location || '-' }}</span>
          </el-form-item>
          <el-form-item label="参与人数限制">
            <span>{{ viewData.participantLimit || '无限制' }}</span>
          </el-form-item>
          <el-form-item label="活动简介">
            <span>{{ viewData.description || '-' }}</span>
          </el-form-item>
          <el-form-item label="活动状态">
            <el-tag :type="getStatusTagType(viewData.status)">
              {{ viewData.status }}
            </el-tag>
          </el-form-item>
          <el-form-item label="拒绝原因" v-if="viewData.status === '已拒绝' && viewData.rejectReason">
            <span style="color: #f56c6c;">{{ viewData.rejectReason }}</span>
          </el-form-item>
          <el-form-item label="创建时间">
            <span>{{ formatDateTime(viewData.createTime) }}</span>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>

    <!-- 审核拒绝对话框 -->
    <el-dialog
      title="审核拒绝"
      :visible.sync="rejectDialogVisible"
      width="600px"
      @close="handleRejectDialogClose"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="6"
            placeholder="请输入拒绝原因（5-500字符）"
            maxlength="500"
            show-word-limit
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleConfirmReject" :loading="rejectLoading">确定拒绝</el-button>
      </span>
    </el-dialog>

    <!-- 海报查看对话框（支持翻页） -->
    <el-dialog
      title="查看海报"
      :visible.sync="posterDialogVisible"
      width="800px"
      @close="handlePosterDialogClose"
    >
      <div class="poster-viewer">
        <div class="poster-viewer-content">
          <el-button
            class="poster-nav-btn prev-btn"
            icon="el-icon-arrow-left"
            circle
            @click="handlePrevPoster"
            :disabled="currentPosterIndex === 0"
          ></el-button>
          <div class="poster-image-wrapper">
            <img :src="currentPosterUrl" alt="活动海报" class="poster-image">
            <div class="poster-counter">{{ currentPosterIndex + 1 }} / {{ posterViewList.length }}</div>
          </div>
          <el-button
            class="poster-nav-btn next-btn"
            icon="el-icon-arrow-right"
            circle
            @click="handleNextPoster"
            :disabled="currentPosterIndex === posterViewList.length - 1"
          ></el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAdminActivityList, addAdminActivity, updateAdminActivity, deleteAdminActivity, getAdminActivityDetail, uploadAdminActivityPoster, exportAdminActivityList, approveAdminActivity, rejectAdminActivity } from '@/api/activity'
import { getClubList } from '@/api/club'

export default {
  name: 'AdminActivityManagement',
  data() {
    return {
      searchForm: {
        activityName: '',
        activityType: '',
        status: '',
        timeRange: []
      },
      activityList: [],
      clubs: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      posterDialogVisible: false,
      isEditMode: false,
      form: {
        activityId: null,
        clubId: null,
        activityName: '',
        activityType: '',
        description: '',
        startTime: '',
        endTime: '',
        location: '',
        participantLimit: null,
        posters: '',
        status: '待审核'
      },
      rules: {
        clubId: [{ required: true, message: '请选择所属板块', trigger: 'change' }],
        activityName: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
        activityType: [{ required: true, message: '请选择活动类型', trigger: 'change' }],
        startTime: [{ required: true, message: '请选择活动时间', trigger: 'change' }],
        location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }]
      },
      formLoading: false,
      dialogTitle: '新增活动',
      viewData: {},
      posterList: [],
      currentPosterFile: null,
      posterUploading: false,
      posterViewList: [],
      currentPosterIndex: 0,
      currentPosterUrl: '',
      rejectDialogVisible: false,
      rejectForm: {
        activityId: null,
        rejectReason: ''
      },
      rejectRules: {
        rejectReason: [
          { required: true, message: '请输入拒绝原因', trigger: 'blur' },
          { min: 5, max: 500, message: '拒绝原因长度必须在5-500字符之间', trigger: 'blur' }
        ]
      },
      rejectLoading: false
    }
  },
  computed: {
    userInfo() {
      const userStr = localStorage.getItem('userInfo')
      return userStr ? JSON.parse(userStr) : null
    }
  },
  mounted() {
    this.loadActivityList()
    this.loadClubs()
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
    loadActivityList() {
      this.isLoading = true
      const params = {
        activityName: this.searchForm.activityName || null,
        activityType: this.searchForm.activityType || null,
        status: this.searchForm.status || null,
        startTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        startTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }

      getAdminActivityList(params)
        .then(response => {
          if (response.data.success) {
            this.activityList = response.data.data.activities
            this.total = response.data.data.total
          } else {
            this.$message.error(response.data.message || '加载活动列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载活动列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadActivityList()
    },
    handleReset() {
      this.searchForm = {
        activityName: '',
        activityType: '',
        status: '',
        timeRange: []
      }
      this.pageNumber = 1
      this.loadActivityList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadActivityList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadActivityList()
    },
    handleAdd() {
      this.isEditMode = false
      this.dialogTitle = '新增活动'
      this.form = {
        activityId: null,
        clubId: null,
        activityName: '',
        activityType: '',
        description: '',
        startTime: '',
        endTime: '',
        location: '',
        participantLimit: null,
        posters: '',
        status: '待审核'
      }
      this.posterList = []
      this.currentPosterFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑活动'
      getAdminActivityDetail(row.id)
        .then(response => {
          if (response.data.success) {
            const data = response.data.data
            this.form = {
              activityId: data.id,
              clubId: data.clubId,
              activityName: data.activityName,
              activityType: data.activityType || '',
              description: data.description || '',
              startTime: data.startTime || '',
              endTime: data.endTime || '',
              location: data.location || '',
              participantLimit: data.participantLimit,
              posters: data.posters || '',
              status: data.status || '待审核'
            }
            this.posterList = this.getPosterList(data.posters || '')
            this.currentPosterFile = null
            this.dialogVisible = true
          } else {
            this.$message.error('获取活动详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取活动详情异常')
          console.error(error)
        })
    },
    handleView(row) {
      getAdminActivityDetail(row.id)
        .then(response => {
          if (response.data.success) {
            this.viewData = response.data.data
            this.viewDialogVisible = true
          } else {
            this.$message.error('获取活动详情失败')
          }
        })
        .catch(error => {
          this.$message.error('获取活动详情异常')
          console.error(error)
        })
    },
    handleDelete(row) {
      this.$confirm('确定要删除此活动吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          deleteAdminActivity(row.id)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除成功')
                this.loadActivityList()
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
    handlePosterChange(file) {
      this.currentPosterFile = file.raw
    },
    handleUploadPoster() {
      if (!this.currentPosterFile) {
        this.$message.warning('请先选择图片')
        return
      }

      if (this.posterList.length >= 3) {
        this.$message.warning('最多只能上传3张海报')
        return
      }

      this.posterUploading = true
      uploadAdminActivityPoster(this.currentPosterFile)
        .then(response => {
          if (response.data.success) {
            const posterUrl = response.data.data.posterUrl
            this.posterList.push(posterUrl)
            this.currentPosterFile = null
            this.$message.success('海报上传成功')
          } else {
            this.$message.error(response.data.message || '海报上传失败')
          }
        })
        .catch(error => {
          this.$message.error('海报上传异常')
          console.error(error)
        })
        .finally(() => {
          this.posterUploading = false
        })
    },
    handleRemovePoster(index) {
      this.posterList.splice(index, 1)
    },
    handleSave() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return false
        }

        if (this.posterList.length === 0) {
          this.$message.warning('请至少上传一张海报')
          return
        }

        this.formLoading = true
        this.form.posters = this.posterList.join(',')

        const params = {
          clubId: this.form.clubId,
          activityName: this.form.activityName,
          activityType: this.form.activityType,
          description: this.form.description,
          startTime: this.form.startTime,
          endTime: this.form.endTime,
          location: this.form.location,
          participantLimit: this.form.participantLimit,
          posters: this.form.posters,
          status: this.form.status
        }

        if (this.isEditMode) {
          params.activityId = this.form.activityId
        }

        const promise = this.isEditMode ? updateAdminActivity(params) : addAdminActivity(params)

        promise
          .then(response => {
            if (response.data.success) {
              this.$message.success(this.isEditMode ? '编辑成功' : '添加成功')
              this.dialogVisible = false
              this.loadActivityList()
            } else {
              this.$message.error(response.data.message || (this.isEditMode ? '编辑失败' : '添加失败'))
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
        activityId: null,
        clubId: null,
        activityName: '',
        activityType: '',
        description: '',
        startTime: '',
        endTime: '',
        location: '',
        participantLimit: null,
        posters: '',
        status: '待审核'
      }
      this.posterList = []
      this.currentPosterFile = null
    },
    handleExport() {
      const params = {
        activityName: this.searchForm.activityName || null,
        activityType: this.searchForm.activityType || null,
        status: this.searchForm.status || null,
        startTimeBegin: this.searchForm.timeRange && this.searchForm.timeRange.length > 0 ? this.searchForm.timeRange[0] : null,
        startTimeEnd: this.searchForm.timeRange && this.searchForm.timeRange.length > 1 ? this.searchForm.timeRange[1] : null
      }

      this.$message.info('正在导出，请稍候...')

      exportAdminActivityList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'activity_list.xlsx')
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
    getPosterList(posters) {
      if (!posters || posters.length === 0) {
        return []
      }
      return posters.split(',').filter(url => url && url.trim().length > 0)
    },
    handleViewPosters(posters, startIndex = 0) {
      this.posterViewList = Array.isArray(posters) ? posters : this.getPosterList(posters)
      if (this.posterViewList.length === 0) {
        return
      }
      this.currentPosterIndex = startIndex >= 0 && startIndex < this.posterViewList.length ? startIndex : 0
      this.currentPosterUrl = this.posterViewList[this.currentPosterIndex]
      this.posterDialogVisible = true
    },
    handlePrevPoster() {
      if (this.currentPosterIndex > 0) {
        this.currentPosterIndex--
        this.currentPosterUrl = this.posterViewList[this.currentPosterIndex]
      }
    },
    handleNextPoster() {
      if (this.currentPosterIndex < this.posterViewList.length - 1) {
        this.currentPosterIndex++
        this.currentPosterUrl = this.posterViewList[this.currentPosterIndex]
      }
    },
    handlePosterDialogClose() {
      this.posterViewList = []
      this.currentPosterIndex = 0
      this.currentPosterUrl = ''
    },
    getStatusTagType(status) {
      const typeMap = {
        '草稿': 'info',
        '待审核': 'warning',
        '已通过': 'success',
        '已拒绝': 'danger',
        '进行中': 'success',
        '已结束': 'info'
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
    },
    handleApprove(row) {
      this.$confirm('确定要通过该活动审核吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          approveAdminActivity(row.id, this.userInfo.userId)
            .then(response => {
              if (response.data.success) {
                this.$message.success('审核通过成功')
                this.loadActivityList()
              } else {
                this.$message.error(response.data.message || '审核通过失败')
              }
            })
            .catch(error => {
              this.$message.error('审核通过异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleReject(row) {
      this.rejectForm.activityId = row.id
      this.rejectForm.rejectReason = ''
      this.rejectDialogVisible = true
    },
    handleConfirmReject() {
      this.$refs.rejectForm.validate(valid => {
        if (!valid) {
          return false
        }

        this.rejectLoading = true
        rejectAdminActivity(this.rejectForm.activityId, this.userInfo.userId, this.rejectForm.rejectReason)
          .then(response => {
            if (response.data.success) {
              this.$message.success('审核拒绝成功')
              this.rejectDialogVisible = false
              this.loadActivityList()
            } else {
              this.$message.error(response.data.message || '审核拒绝失败')
            }
          })
          .catch(error => {
            this.$message.error('审核拒绝异常')
            console.error(error)
          })
          .finally(() => {
            this.rejectLoading = false
          })
      })
    },
    handleRejectDialogClose() {
      this.$refs.rejectForm.clearValidate()
      this.rejectForm = {
        activityId: null,
        rejectReason: ''
      }
    }
  }
}
</script>

<style scoped>
.activity-management {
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

.posters-preview {
  display: flex;
  align-items: center;
}

.poster-stack {
  position: relative;
  height: 80px;
  cursor: pointer;
}

.poster-item {
  position: absolute;
  width: 80px;
  height: 80px;
  border: 2px solid white;
  border-radius: 4px;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.poster-placeholder {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.posters-upload-wrapper {
  width: 100%;
}

.posters-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  margin-bottom: 10px;
}

.poster-preview-item {
  position: relative;
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f7fa;
}

.poster-preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.delete-poster-btn {
  position: absolute;
  top: 5px;
  right: 5px;
  z-index: 10;
}

.poster-upload-item {
  width: 120px;
  height: 120px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: #fafafa;
}

.poster-upload-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}

.view-detail {
  padding: 20px 0;
}

.posters-section {
  margin-bottom: 30px;
}

.posters-view-list {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.poster-view-item {
  width: 150px;
  height: 150px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  object-fit: cover;
  cursor: pointer;
  transition: all 0.3s;
}

.poster-view-item:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.view-detail >>> .el-form-item {
  margin-bottom: 20px;
}

.view-detail >>> .el-form-item__label {
  font-weight: 500;
}

.poster-viewer {
  padding: 20px 0;
}

.poster-viewer-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  position: relative;
}

.poster-image-wrapper {
  position: relative;
  max-width: 600px;
  max-height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.poster-image {
  max-width: 100%;
  max-height: 600px;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.poster-counter {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 5px 15px;
  border-radius: 20px;
  font-size: 14px;
}

.poster-nav-btn {
  width: 50px;
  height: 50px;
  font-size: 20px;
}
</style>

