<template>
  <div class="system-settings-container">
    <div class="settings-card">
      <!-- 系统名称设置 -->
      <div class="form-section">
        <h3 class="section-title">
          <i class="el-icon-setting"></i>
          系统名称设置
        </h3>
        <el-form :model="systemNameForm" label-width="150px" class="settings-form">
          <el-form-item label="页面系统名称">
            <el-input
              v-model="systemNameForm.pageSystemName"
              placeholder="请输入页面中显示的系统名称"
              clearable
              maxlength="50"
            ></el-input>
            <div class="form-tip">此名称将显示在页面顶部和导航栏中</div>
          </el-form-item>
          <el-form-item label="浏览器标签名称">
            <el-input
              v-model="systemNameForm.browserTitle"
              placeholder="请输入浏览器标签中的名称"
              clearable
              maxlength="50"
            ></el-input>
            <div class="form-tip">此名称将显示在浏览器标签页中</div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveSystemName" :loading="savingSystemName">
              <i class="el-icon-check"></i>
              保存系统名称
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 轮播图设置 -->
      <div class="form-section">
        <h3 class="section-title">
          <i class="el-icon-picture"></i>
          用户端轮播图设置
        </h3>
        <el-form label-width="150px" class="settings-form">
          <el-form-item label="轮播图">
            <div class="carousel-container">
              <div
                v-for="(image, index) in carouselImages"
                :key="index"
                class="carousel-item"
              >
                <div class="image-wrapper">
                  <img v-if="image.url" :src="image.url" alt="轮播图" class="carousel-image">
                  <div v-else class="image-placeholder">
                    <i class="el-icon-picture"></i>
                    <span>点击上传图片</span>
                  </div>
                  <div class="image-actions">
                    <label class="upload-btn-small">
                      <i class="el-icon-upload"></i>
                      <input
                        type="file"
                        accept="image/*"
                        @change="handleCarouselUpload($event, index)"
                        style="display: none;"
                      >
                    </label>
                    <el-button
                      type="danger"
                      size="mini"
                      icon="el-icon-delete"
                      @click="removeCarouselImage(index)"
                      :disabled="!image.url"
                    ></el-button>
                  </div>
                </div>
                <el-input
                  v-model="image.title"
                  placeholder="大标题（可选）"
                  class="carousel-input"
                  clearable
                  maxlength="50"
                ></el-input>
                <el-input
                  v-model="image.description"
                  placeholder="副标题（可选）"
                  class="carousel-input"
                  clearable
                  maxlength="100"
                  type="textarea"
                  :rows="2"
                ></el-input>
                <el-input
                  v-model="image.link"
                  placeholder="跳转链接（可选）"
                  class="carousel-input"
                  clearable
                ></el-input>
              </div>
              <div
                v-if="carouselImages.length < 5"
                class="carousel-item add-item"
                @click="addCarouselImage"
              >
                <i class="el-icon-plus"></i>
                <span>添加轮播图</span>
              </div>
            </div>
            <div class="form-tip">最多可添加5张轮播图，建议尺寸：1920x600px</div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveCarousel" :loading="savingCarousel">
              <i class="el-icon-check"></i>
              保存轮播图设置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 修改管理员密码 -->
      <div class="form-section">
        <h3 class="section-title">
          <i class="el-icon-key"></i>
          修改管理员密码
        </h3>
        <el-form
          :model="passwordForm"
          :rules="passwordRules"
          ref="passwordFormRef"
          label-width="150px"
          class="settings-form"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input
              v-model="passwordForm.oldPassword"
              type="password"
              placeholder="请输入原密码"
              show-password
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
              placeholder="请输入新密码（至少6位）"
              show-password
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="changePassword" :loading="changingPassword">
              <i class="el-icon-check"></i>
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import { getSystemConfigs, saveSystemConfig, batchSaveSystemConfigs, uploadCarouselImage } from '../api/system'
import { changePassword } from '../api/user'

export default {
  name: 'AdminSystemSettings',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      userInfo: {},
      systemNameForm: {
        pageSystemName: '',
        browserTitle: ''
      },
      carouselImages: [
        { url: '', link: '', title: '', description: '' }
      ],
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入原密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度至少6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      savingSystemName: false,
      savingCarousel: false,
      changingPassword: false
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
    loadSystemConfigs() {
      getSystemConfigs()
        .then(response => {
          const result = response.data
          if (result.success) {
            const configs = result.data || {}
            
            // 加载系统名称
            this.systemNameForm.pageSystemName = configs['system.pageSystemName'] || '大学生板块活动管理系统'
            this.systemNameForm.browserTitle = configs['system.browserTitle'] || '大学生板块活动管理系统'
            
            // 加载轮播图
            const carouselConfig = configs['system.carouselImages'] || ''
            if (carouselConfig) {
              try {
                const carouselData = JSON.parse(carouselConfig)
                // 确保每个项都有title和description字段（兼容旧数据）
                const normalizedData = carouselData.map(item => ({
                  url: item.url || '',
                  link: item.link || '',
                  title: item.title || '',
                  description: item.description || ''
                }))
                this.carouselImages = normalizedData.length > 0 ? normalizedData : [{ url: '', link: '', title: '', description: '' }]
              } catch (e) {
                this.carouselImages = [{ url: '', link: '', title: '', description: '' }]
              }
            }
          }
        })
        .catch(error => {
          console.error('加载系统配置错误:', error)
        })
    },
    saveSystemName() {
      this.savingSystemName = true
      const configs = {
        'system.pageSystemName': this.systemNameForm.pageSystemName || '大学生板块活动管理系统',
        'system.browserTitle': this.systemNameForm.browserTitle || '大学生板块活动管理系统'
      }
      
      batchSaveSystemConfigs(configs)
        .then(response => {
          const result = response.data
          if (result.success) {
            this.$message.success('系统名称保存成功')
            // 更新浏览器标题
            document.title = this.systemNameForm.browserTitle
          } else {
            this.$message.error(result.message || '保存失败')
          }
        })
        .catch(error => {
          console.error('保存系统名称错误:', error)
          this.$message.error('保存系统名称失败')
        })
        .finally(() => {
          this.savingSystemName = false
        })
    },
    handleCarouselUpload(event, index) {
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

      uploadCarouselImage(file)
        .then(response => {
          const result = response.data
          if (result.success) {
            this.carouselImages[index].url = result.data.imageUrl
            this.$message.success('图片上传成功')
          } else {
            this.$message.error(result.message || '图片上传失败')
          }
        })
        .catch(error => {
          console.error('上传轮播图错误:', error)
          this.$message.error('图片上传失败')
        })
    },
    addCarouselImage() {
      if (this.carouselImages.length < 5) {
        this.carouselImages.push({ url: '', link: '', title: '', description: '' })
      } else {
        this.$message.warning('最多只能添加5张轮播图')
      }
    },
    removeCarouselImage(index) {
      this.carouselImages.splice(index, 1)
      if (this.carouselImages.length === 0) {
        this.carouselImages.push({ url: '', link: '', title: '', description: '' })
      }
    },
    saveCarousel() {
      this.savingCarousel = true
      const carouselData = JSON.stringify(this.carouselImages.filter(img => img.url))
      
      saveSystemConfig('system.carouselImages', carouselData, '用户端轮播图配置')
        .then(response => {
          const result = response.data
          if (result.success) {
            this.$message.success('轮播图设置保存成功')
          } else {
            this.$message.error(result.message || '保存失败')
          }
        })
        .catch(error => {
          console.error('保存轮播图错误:', error)
          this.$message.error('保存轮播图设置失败')
        })
        .finally(() => {
          this.savingCarousel = false
        })
    },
    changePassword() {
      this.$refs.passwordFormRef.validate(valid => {
        if (valid) {
          this.changingPassword = true
          changePassword(this.userInfo.userId, this.passwordForm.oldPassword, this.passwordForm.newPassword)
            .then(response => {
              const result = response.data
              if (result.success) {
                this.$message.success('密码修改成功')
                this.passwordForm = {
                  oldPassword: '',
                  newPassword: '',
                  confirmPassword: ''
                }
                this.$refs.passwordFormRef.resetFields()
              } else {
                this.$message.error(result.message || '密码修改失败')
              }
            })
            .catch(error => {
              console.error('修改密码错误:', error)
              this.$message.error('密码修改失败')
            })
            .finally(() => {
              this.changingPassword = false
            })
        }
      })
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadSystemConfigs()
  }
}
</script>

<style scoped>
.system-settings-container {
  padding: 30px 20px;
}

.settings-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.form-section {
  padding: 30px;
  border-bottom: 1px solid #e5e7eb;
}

.form-section:last-child {
  border-bottom: none;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c5f2d;
  margin: 0 0 20px 0;
  padding-bottom: 10px;
  border-bottom: 2px solid #e5e7eb;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title i {
  font-size: 20px;
}

.settings-form {
  max-width: 800px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.carousel-container {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 10px;
}

.carousel-item {
  width: 300px;
}

.image-wrapper {
  position: relative;
  width: 100%;
  height: 180px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
  margin-bottom: 10px;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  gap: 10px;
}

.image-placeholder i {
  font-size: 40px;
}

.image-actions {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  gap: 5px;
}

.upload-btn-small {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-btn-small:hover {
  background: white;
  border-color: #2c5f2d;
  color: #2c5f2d;
}

.carousel-input {
  width: 100%;
  margin-bottom: 10px;
}

.add-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 180px;
  border: 2px dashed #ddd;
  border-radius: 8px;
  cursor: pointer;
  color: #999;
  transition: all 0.3s;
}

.add-item:hover {
  border-color: #2c5f2d;
  color: #2c5f2d;
  background: #f0f9ff;
}

.add-item i {
  font-size: 32px;
  margin-bottom: 10px;
}

@media (max-width: 768px) {
  .system-settings-container {
    padding: 15px 10px;
  }

  .form-section {
    padding: 20px 15px;
  }

  .carousel-item {
    width: 100%;
  }
}
</style>

