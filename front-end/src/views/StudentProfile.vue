<template>
  <div class="profile-container">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          个人中心
        </h2>
        <p class="header-description">
          管理您的个人信息，包括头像、姓名、学号、班级、专业、联系方式和个人简介等。您可以随时更新这些信息。
        </p>
      </div>
    </div>

    <div class="profile-card">
      <div class="profile-header">
        <div class="avatar-section">
          <div class="avatar-container">
            <img v-if="profileForm.avatar" :src="profileForm.avatar" alt="头像" class="avatar-img">
            <i v-else class="el-icon-user-solid avatar-placeholder"></i>
          </div>
          <div class="avatar-actions">
            <label class="upload-btn">
              <i class="el-icon-picture"></i>
              更换头像
              <input 
                type="file" 
                accept="image/*" 
                @change="handleAvatarUpload"
                style="display: none;"
              >
            </label>
            <button v-if="profileForm.avatar" @click="removeAvatar" class="remove-btn">
              <i class="el-icon-delete"></i>
              删除
            </button>
          </div>
        </div>
        <div class="user-base-info">
          <h2>{{ profileForm.realName || userInfo.username }}</h2>
          <p class="role-badge" :class="'role-' + userInfo.role">{{ userInfo.role }}</p>
          <p class="username">用户名: {{ userInfo.username }}</p>
        </div>
      </div>

      <el-form
        ref="profileForm"
        :model="profileForm"
        label-width="120px"
        class="profile-form"
      >
        <div class="form-section">
          <h3 class="section-title">基本信息</h3>
          
          <el-form-item label="姓名" prop="realName">
            <el-input
              v-model="profileForm.realName"
              placeholder="请输入真实姓名"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item label="学号" prop="studentId">
            <el-input
              v-model="profileForm.studentId"
              placeholder="请输入学号"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item label="班级" prop="className">
            <el-input
              v-model="profileForm.className"
              placeholder="请输入班级"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item label="专业" prop="major">
            <el-input
              v-model="profileForm.major"
              placeholder="请输入专业"
              clearable
            ></el-input>
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">联系信息</h3>
          
          <el-form-item label="电话" prop="phone">
            <el-input
              v-model="profileForm.phone"
              placeholder="请输入电话号码"
              clearable
            ></el-input>
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="profileForm.email"
              type="email"
              placeholder="请输入邮箱地址"
              clearable
            ></el-input>
          </el-form-item>
        </div>

        <div class="form-section">
          <h3 class="section-title">个人简介</h3>
          
          <el-form-item label="个人介绍" prop="bio">
            <el-input
              v-model="profileForm.bio"
              type="textarea"
              placeholder="请输入个人介绍（不超过500个字符）"
              maxlength="500"
              show-word-limit
              rows="4"
            ></el-input>
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button
            type="primary"
            :loading="submitLoading"
            @click="handleSubmit"
            class="submit-btn"
          >
            <i class="el-icon-check"></i>
            保存修改
          </el-button>
          <el-button @click="handleReset" class="reset-btn">
            <i class="el-icon-refresh"></i>
            重置
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { getUserProfile, updateUserProfile, uploadAvatar } from '../api/user'

export default {
  name: 'StudentProfile',
  data() {
    return {
      userInfo: {},
      profileForm: {
        realName: '',
        studentId: '',
        className: '',
        major: '',
        phone: '',
        email: '',
        avatar: '',
        bio: ''
      },
      originalForm: {},
      submitLoading: false,
      loading: true,
      avatarFile: null,
      avatarUploading: false
    }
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
    loadProfileData() {
      this.loading = true
      getUserProfile(this.userInfo.userId)
        .then(response => {
          const result = response.data
          console.log(response);
          
          if (result.success) {
            const data = result.data
            this.profileForm = {
              realName: data.realName || '',
              studentId: data.studentId || '',
              className: data.className || '',
              major: data.major || '',
              phone: data.phone || '',
              email: data.email || '',
              avatar: data.avatar || '',
              bio: data.bio || ''
            }
            this.originalForm = JSON.parse(JSON.stringify(this.profileForm))
          } else {
            this.$message.error(result.message || '获取个人信息失败')
          }
        })
        .catch(error => {
          this.$message.error('获取个人信息出错')
          console.error('获取个人信息错误:', error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleAvatarUpload(event) {
      const file = event.target.files[0]
      if (!file) return

      const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
      if (!validTypes.includes(file.type)) {
        this.$message.error('请上传图片文件（jpg、png、gif）')
        return
      }

      if (file.size > 5 * 1024 * 1024) {
        this.$message.error('文件大小不能超过5MB')
        return
      }

      const reader = new FileReader()
      reader.onload = (e) => {
        this.profileForm.avatar = e.target.result
        this.avatarFile = file
        this.$message.success('头像已选择，请保存修改')
      }
      reader.readAsDataURL(file)
    },
    removeAvatar() {
      this.$confirm('确定要删除头像吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          this.profileForm.avatar = ''
          this.$message.success('头像已删除')
        })
        .catch(() => {})
    },
    handleSubmit() {
      this.submitLoading = true
      
      // 先上传头像（如果选择了新头像）
      if (this.avatarFile) {
        this.uploadAvatarAndSaveProfile()
      } else {
        this.saveProfile()
      }
    },
    
    uploadAvatarAndSaveProfile() {
      this.avatarUploading = true
      uploadAvatar(this.userInfo.userId, this.avatarFile)
        .then(response => {
          const result = response.data
          if (result.success) {
            this.profileForm.avatar = result.data.avatarUrl
            this.avatarFile = null
            this.avatarUploading = false
            this.saveProfile()
          } else {
            this.$message.error(result.message || '头像上传失败')
            this.submitLoading = false
            this.avatarUploading = false
          }
        })
        .catch(error => {
          this.$message.error('头像上传出错')
          console.error('上传错误:', error)
          this.submitLoading = false
          this.avatarUploading = false
        })
    },
    
    saveProfile() {
      const submitData = {
        realName: this.profileForm.realName,
        studentId: this.profileForm.studentId,
        className: this.profileForm.className,
        major: this.profileForm.major,
        phone: this.profileForm.phone,
        email: this.profileForm.email,
        avatar: this.profileForm.avatar,
        bio: this.profileForm.bio
      }

      updateUserProfile(this.userInfo.userId, submitData)
        .then(response => {
          const result = response.data
          if (result.success) {
            this.originalForm = JSON.parse(JSON.stringify(this.profileForm))
            this.$message.success('个人信息更新成功')
          } else {
            this.$message.error(result.message || '更新失败')
          }
        })
        .catch(error => {
          this.$message.error('更新出错')
          console.error('更新错误:', error)
        })
        .finally(() => {
          this.submitLoading = false
        })
    },
    handleReset() {
      this.profileForm = JSON.parse(JSON.stringify(this.originalForm))
      this.$message.info('已重置为上次保存的内容')
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadProfileData()
  }
}
</script>

<style scoped>
.profile-container {
  padding: 30px 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
}

/* 功能介绍Header */
.page-header {
  background: white;
  border-radius: 12px;
  padding: 30px 40px;
  margin-bottom: 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.header-content {
  max-width: 1200px;
}

.header-title {
  font-size: 28px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #1e3a8a;
}

.header-description {
  font-size: 15px;
  margin: 0;
  color: #666;
  line-height: 1.6;
}

.profile-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.profile-header {
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  padding: 40px 30px;
  display: flex;
  align-items: flex-start;
  gap: 30px;
  color: white;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.avatar-container {
  width: 120px;
  height: 120px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid rgba(255, 255, 255, 0.3);
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 60px;
  color: rgba(255, 255, 255, 0.6);
}

.avatar-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: center;
}

.upload-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 6px;
  color: white;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  white-space: nowrap;
}

.upload-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.6);
}

.remove-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 6px;
  color: white;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  white-space: nowrap;
}

.remove-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.6);
}

.user-base-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-base-info h2 {
  font-size: 28px;
  font-weight: 600;
  margin: 0;
  color: white;
}

.role-badge {
  display: inline-block;
  width: fit-content;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  margin: 0;
}

.role-badge.role-学生 {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.role-badge.role-负责人 {
  background: rgba(255, 215, 0, 0.3);
  color: #ffd700;
}

.role-badge.role-管理员 {
  background: rgba(255, 69, 0, 0.3);
  color: #ff4500;
}

.username {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
}

.profile-form {
  padding: 40px 30px;
}

.form-section {
  margin-bottom: 30px;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e3a8a;
  margin: 0 0 20px 0;
  padding-bottom: 10px;
  border-bottom: 2px solid #e5e7eb;
}

.form-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e5e7eb;
}

.submit-btn {
  min-width: 120px;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  border: none;
  color: white;
  font-weight: 600;
  padding: 10px 30px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(30, 58, 138, 0.3);
}

.submit-btn:active {
  transform: translateY(0);
}

.reset-btn {
  min-width: 120px;
  background: #f5f7fa;
  border: 1px solid #d9dcde;
  color: #666;
  font-weight: 600;
  padding: 10px 30px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
}

.reset-btn:hover {
  background: #eef2f8;
  border-color: #3b82f6;
  color: #3b82f6;
}

@media (max-width: 768px) {
  .profile-container {
    padding: 15px 10px;
  }

  .profile-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 30px 20px;
    gap: 20px;
  }

  .user-base-info {
    width: 100%;
  }

  .profile-form {
    padding: 20px 15px;
  }

  .form-actions {
    flex-wrap: wrap;
  }

  .submit-btn,
  .reset-btn {
    min-width: 100px;
    flex: 1;
    min-width: 140px;
  }
}
</style>

