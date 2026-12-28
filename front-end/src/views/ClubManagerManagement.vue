<template>
  <div class="club-manager-management">
    <!-- 搜索表单 -->
    <div class="search-form-wrapper">
      <el-form :model="searchForm" inline @submit.native.prevent class="search-form">
        <el-form-item label="学号">
          <el-input v-model="searchForm.studentId" placeholder="请输入学号" clearable></el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="班级">
          <el-input v-model="searchForm.className" placeholder="请输入班级" clearable></el-input>
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="searchForm.major" placeholder="请输入专业" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button type="success" icon="el-icon-plus" @click="handleAdd">新增负责人</el-button>
      <el-button type="warning" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
    </div>

    <!-- 负责人列表 -->
    <el-table :data="userList" stripe border loading={isLoading} style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60"></el-table-column>
      <el-table-column label="头像" min-width="80">
        <template slot-scope="scope">
          <div class="avatar-preview-small" v-if="scope.row.avatar">
            <img :src="scope.row.avatar" :alt="scope.row.realName || scope.row.username" @click="handleViewImage(scope.row.avatar)">
          </div>
          <div v-else class="avatar-placeholder-small">暂无头像</div>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" min-width="120"></el-table-column>
      <el-table-column prop="realName" label="姓名" min-width="100"></el-table-column>
      <el-table-column prop="studentId" label="学号" min-width="100"></el-table-column>
      <el-table-column prop="className" label="班级" min-width="100"></el-table-column>
      <el-table-column prop="major" label="专业" min-width="100"></el-table-column>
      <el-table-column prop="phone" label="电话" min-width="120"></el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="150"></el-table-column>
      <el-table-column prop="isDisabled" label="状态" min-width="80">
        <template slot-scope="scope">
          <el-tag :type="scope.row.isDisabled === '是' ? 'danger' : 'success'">
            {{ scope.row.isDisabled === '是' ? '已禁用' : '正常' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="280" fixed="right">
        <template slot-scope="scope">
          <el-button size="small" type="primary" @click="handleView(scope.row)">查看</el-button>
          <el-button size="small" type="info" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="warning" @click="handleStatusToggle(scope.row)" v-if="scope.row.isDisabled === '否'">禁用</el-button>
          <el-button size="small" type="success" @click="handleStatusToggle(scope.row)" v-if="scope.row.isDisabled === '是'">启用</el-button>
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
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEditMode"></el-input>
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="form.studentId" placeholder="请输入学号"></el-input>
        </el-form-item>
        <el-form-item label="班级" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级"></el-input>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="form.major" placeholder="请输入专业"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
          <div class="avatar-upload-wrapper">
            <div class="avatar-preview">
              <img v-if="form.avatar" :src="form.avatar" alt="头像预览">
              <div v-else class="avatar-placeholder">暂无头像</div>
            </div>
            <el-upload
              action=""
              :auto-upload="false"
              :on-change="handleAvatarChange"
              accept="image/*"
            >
              <el-button slot="trigger" size="small" type="primary">选择图片</el-button>
              <el-button size="small" type="info" @click="handleUploadAvatar" :loading="avatarUploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="个人介绍" prop="bio">
          <el-input v-model="form.bio" type="textarea" rows="3" placeholder="请输入个人介绍"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="formLoading">保存</el-button>
      </span>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      title="负责人详情"
      :visible.sync="viewDialogVisible"
      width="600px"
      :show-close="true"
    >
      <div class="view-detail">
        <div class="avatar-section">
          <img v-if="viewData.avatar" :src="viewData.avatar" alt="头像" class="avatar-image">
          <div v-else class="avatar-placeholder">暂无头像</div>
        </div>
        <el-form label-width="100px">
          <el-form-item label="用户名">
            <span>{{ viewData.username }}</span>
          </el-form-item>
          <el-form-item label="真实姓名">
            <span>{{ viewData.realName || '-' }}</span>
          </el-form-item>
          <el-form-item label="学号">
            <span>{{ viewData.studentId || '-' }}</span>
          </el-form-item>
          <el-form-item label="班级">
            <span>{{ viewData.className || '-' }}</span>
          </el-form-item>
          <el-form-item label="专业">
            <span>{{ viewData.major || '-' }}</span>
          </el-form-item>
          <el-form-item label="电话">
            <span>{{ viewData.phone || '-' }}</span>
          </el-form-item>
          <el-form-item label="邮箱">
            <span>{{ viewData.email || '-' }}</span>
          </el-form-item>
          <el-form-item label="个人介绍">
            <span>{{ viewData.bio || '-' }}</span>
          </el-form-item>
          <el-form-item label="状态">
            <el-tag :type="viewData.isDisabled === '是' ? 'danger' : 'success'">
              {{ viewData.isDisabled === '是' ? '已禁用' : '正常' }}
            </el-tag>
          </el-form-item>
          <el-form-item label="创建时间">
            <span>{{ formatDate(viewData.createTime) }}</span>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>

    <!-- 图片查看对话框 -->
    <el-dialog
      title="查看头像"
      :visible.sync="imageDialogVisible"
      width="600px"
      :show-close="true"
    >
      <div style="text-align: center;">
        <img :src="currentImage" :alt="currentImage" style="max-width: 100%; max-height: 500px;">
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getUserList, addUser, updateUser, deleteUser, updateUserDisabledStatus, uploadAvatar, exportUserList } from '@/api/user'

export default {
  name: 'ClubManagerManagement',
  data() {
    return {
      searchForm: {
        studentId: '',
        realName: '',
        className: '',
        major: ''
      },
      userList: [],
      pageNumber: 1,
      pageSize: 10,
      total: 0,
      isLoading: false,
      dialogVisible: false,
      viewDialogVisible: false,
      isEditMode: false,
      form: {
        userId: null,
        username: '',
        realName: '',
        studentId: '',
        className: '',
        major: '',
        phone: '',
        email: '',
        avatar: '',
        bio: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
      },
      formLoading: false,
      avatarFile: null,
      avatarUploading: false,
      viewData: {},
      dialogTitle: '新增负责人',
      imageDialogVisible: false,
      currentImage: ''
    }
  },
  mounted() {
    this.loadUserList()
  },
  methods: {
    loadUserList() {
      this.isLoading = true
      const params = {
        studentId: this.searchForm.studentId || null,
        realName: this.searchForm.realName || null,
        role: '负责人',
        className: this.searchForm.className || null,
        major: this.searchForm.major || null,
        pageNumber: this.pageNumber,
        pageSize: this.pageSize
      }
      
      getUserList(params)
        .then(response => {
          if (response.data.success) {
            this.userList = response.data.data.users
            this.total = response.data.data.total
          } else {
            this.$message.error('加载负责人列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载负责人列表异常')
          console.error(error)
        })
        .finally(() => {
          this.isLoading = false
        })
    },
    handleSearch() {
      this.pageNumber = 1
      this.loadUserList()
    },
    handleReset() {
      this.searchForm = {
        studentId: '',
        realName: '',
        className: '',
        major: ''
      }
      this.pageNumber = 1
      this.loadUserList()
    },
    handlePageChange(newPage) {
      this.pageNumber = newPage
      this.loadUserList()
    },
    handlePageSizeChange(newSize) {
      this.pageSize = newSize
      this.pageNumber = 1
      this.loadUserList()
    },
    handleAdd() {
      this.isEditMode = false
      this.dialogTitle = '新增负责人'
      this.form = {
        userId: null,
        username: '',
        realName: '',
        studentId: '',
        className: '',
        major: '',
        phone: '',
        email: '',
        avatar: '',
        bio: ''
      }
      this.avatarFile = null
      this.dialogVisible = true
    },
    handleEdit(row) {
      this.isEditMode = true
      this.dialogTitle = '编辑负责人'
      this.form = {
        userId: row.id,
        username: row.username,
        realName: row.realName,
        studentId: row.studentId,
        className: row.className,
        major: row.major,
        phone: row.phone,
        email: row.email,
        avatar: row.avatar,
        bio: row.bio
      }
      this.avatarFile = null
      this.dialogVisible = true
    },
    handleView(row) {
      this.viewData = { ...row }
      this.viewDialogVisible = true
    },
    handleStatusToggle(row) {
      const isDisable = row.isDisabled === '否'
      const confirmText = isDisable ? '确定要禁用该负责人吗？' : '确定要启用该负责人吗？'
      const successText = isDisable ? '禁用成功' : '启用成功'
      const newStatus = isDisable ? '是' : '否'
      
      this.$confirm(confirmText, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          updateUserDisabledStatus(row.id, newStatus)
            .then(response => {
              if (response.data.success) {
                this.$message.success(successText)
                this.loadUserList()
              } else {
                this.$message.error(isDisable ? '禁用失败' : '启用失败')
              }
            })
            .catch(error => {
              this.$message.error(isDisable ? '禁用异常' : '启用异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleDelete(row) {
      this.$confirm('删除后无法恢复，确定要删除该负责人吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger'
      })
        .then(() => {
          deleteUser(row.id)
            .then(response => {
              if (response.data.success) {
                this.$message.success('删除成功')
                this.loadUserList()
              } else {
                this.$message.error('删除失败')
              }
            })
            .catch(error => {
              this.$message.error('删除异常')
              console.error(error)
            })
        })
        .catch(() => {})
    },
    handleAvatarChange(file) {
      this.avatarFile = file
    },
    handleUploadAvatar() {
      if (!this.avatarFile) {
        this.$message.error('请先选择图片')
        return
      }
      
      this.avatarUploading = true
      const userId = this.form.userId || 0
      uploadAvatar(userId, this.avatarFile.raw)
        .then(response => {
          if (response.data.success) {
            this.form.avatar = response.data.data.avatarUrl
            this.$message.success('头像上传成功')
            this.avatarFile = null
          } else {
            this.$message.error('头像上传失败：' + response.data.message)
          }
        })
        .catch(error => {
          this.$message.error('头像上传异常')
          console.error(error)
        })
        .finally(() => {
          this.avatarUploading = false
        })
    },
    handleSave() {
      this.$refs.form.validate(valid => {
        if (!valid) {
          return
        }
        
        this.formLoading = true
        
        const userData = {
          username: this.form.username,
          realName: this.form.realName,
          studentId: this.form.studentId,
          className: this.form.className,
          major: this.form.major,
          role: '负责人',
          phone: this.form.phone,
          email: this.form.email,
          avatar: this.form.avatar,
          bio: this.form.bio
        }
        
        const promise = this.isEditMode
          ? updateUser({ userId: this.form.userId, ...userData })
          : addUser(userData)
        
        promise
          .then(response => {
            if (response.data.success) {
              this.$message.success(this.isEditMode ? '编辑成功' : '添加成功')
              this.dialogVisible = false
              this.loadUserList()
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
        userId: null,
        username: '',
        realName: '',
        studentId: '',
        className: '',
        major: '',
        phone: '',
        email: '',
        avatar: '',
        bio: ''
      }
      this.avatarFile = null
    },
    handleExport() {
      const params = {
        studentId: this.searchForm.studentId || null,
        realName: this.searchForm.realName || null,
        role: '负责人',
        className: this.searchForm.className || null,
        major: this.searchForm.major || null
      }
      
      this.$message.info('正在导出，请稍候...')
      
      exportUserList(params)
        .then(response => {
          const url = window.URL.createObjectURL(response.data)
          const link = document.createElement('a')
          link.href = url
          link.setAttribute('download', 'club_manager_list.xlsx')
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
    formatDate(date) {
      if (!date) return '-'
      const d = new Date(date)
      return d.getFullYear() + '-' + 
             String(d.getMonth() + 1).padStart(2, '0') + '-' + 
             String(d.getDate()).padStart(2, '0') + ' ' +
             String(d.getHours()).padStart(2, '0') + ':' +
             String(d.getMinutes()).padStart(2, '0') + ':' +
             String(d.getSeconds()).padStart(2, '0')
    },
    handleViewImage(imageUrl) {
      this.currentImage = imageUrl
      this.imageDialogVisible = true
    }
  }
}
</script>

<style scoped>
.club-manager-management {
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

.avatar-upload-wrapper {
  display: flex;
  gap: 15px;
  align-items: flex-start;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f7fa;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
}

.view-detail {
  padding: 20px 0;
}

.avatar-section {
  text-align: center;
  margin-bottom: 30px;
}

.avatar-image {
  max-width: 150px;
  max-height: 150px;
  border-radius: 8px;
  border: 1px solid #dcdfe6;
}

.view-detail >>> .el-form-item {
  margin-bottom: 20px;
}

.view-detail >>> .el-form-item__label {
  font-weight: 500;
}

.avatar-preview-small {
  width: 50px;
  height: 50px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-preview-small:hover {
  border-color: #409eff;
  transform: scale(1.1);
}

.avatar-preview-small img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder-small {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #f5f7fa;
}
</style>

