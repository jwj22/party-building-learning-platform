<template>
  <div class="new-club-application">
    <!-- 功能介绍Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          新建板块申请
        </h2>
        <p class="header-description">
          填写完整的板块信息提交成立申请，包括板块名称、分类、简介、成立时间、负责人联系方式等。提交后请等待管理员审核。
        </p>
      </div>
    </div>

    <div class="form-wrapper">
      <h2 class="form-title">新建板块申请</h2>
      <el-form :model="form" :rules="rules" ref="form" label-width="120px" class="application-form">
        <el-form-item label="板块名称" prop="clubName">
          <el-input v-model="form.clubName" placeholder="请输入板块名称" maxlength="100"></el-input>
        </el-form-item>
        
        <el-form-item label="板块分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择板块分类" style="width: 100%">
            <el-option
              v-for="category in categoryList"
              :key="category.id"
              :label="category.categoryName"
              :value="category.id">
            </el-option>
          </el-select>
        </el-form-item>
        
        <el-form-item label="板块logo" prop="logo">
          <div class="logo-upload-wrapper">
            <div class="logo-preview-large">
              <img v-if="form.logo" :src="form.logo" alt="logo预览">
              <div v-else class="logo-placeholder">暂无logo</div>
            </div>
            <el-upload
              action=""
              :auto-upload="false"
              :on-change="handleLogoChange"
              accept="image/*"
            >
              <el-button slot="trigger" size="small" type="primary">选择图片</el-button>
              <el-button size="small" type="info" @click="handleUploadLogo" :loading="logoUploading">上传</el-button>
            </el-upload>
          </div>
        </el-form-item>
        
        <el-form-item label="板块简介" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入板块简介"
            maxlength="1000"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item label="成立时间" prop="foundingTime">
          <el-date-picker
            v-model="form.foundingTime"
            type="date"
            placeholder="请选择成立时间"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            style="width: 100%">
          </el-date-picker>
        </el-form-item>
        
        <el-form-item label="负责人联系电话" prop="presidentPhone">
          <el-input v-model="form.presidentPhone" placeholder="请输入负责人联系电话" maxlength="20"></el-input>
        </el-form-item>
        
        <el-form-item label="板块宗旨" prop="purpose">
          <el-input
            v-model="form.purpose"
            type="textarea"
            :rows="4"
            placeholder="请输入板块宗旨"
            maxlength="1000"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item label="板块章程" prop="constitution">
          <el-input
            v-model="form.constitution"
            type="textarea"
            :rows="6"
            placeholder="请输入板块章程"
            maxlength="2000"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item label="发起人信息" prop="founderInfo">
          <el-input
            v-model="form.founderInfo"
            type="textarea"
            :rows="3"
            placeholder="请输入发起人信息，包括姓名、学号、班级、专业等"
            maxlength="500"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item label="指导老师信息" prop="advisorInfo">
          <el-input
            v-model="form.advisorInfo"
            type="textarea"
            :rows="3"
            placeholder="请输入指导老师信息，包括姓名、职务、联系电话等"
            maxlength="500"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item label="板块活动计划" prop="activityPlan">
          <el-input
            v-model="form.activityPlan"
            type="textarea"
            :rows="4"
            placeholder="请输入板块活动计划"
            maxlength="1000"
            show-word-limit>
          </el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="isSubmitting">提交申请</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import { submitClubEstablishmentApplication, getAllClubCategories } from '@/api/clubEstablishment'
import { uploadClubLogo } from '@/api/club'

export default {
  name: 'StudentNewClubApplication',
  data() {
    return {
      form: {
        clubName: '',
        categoryId: null,
        logo: '',
        description: '',
        foundingTime: '',
        presidentPhone: '',
        purpose: '',
        constitution: '',
        founderInfo: '',
        advisorInfo: '',
        activityPlan: ''
      },
      rules: {
        clubName: [
          { required: true, message: '请输入板块名称', trigger: 'blur' }
        ],
        categoryId: [
          { required: true, message: '请选择板块分类', trigger: 'change' }
        ],
        description: [
          { required: true, message: '请输入板块简介', trigger: 'blur' }
        ],
        foundingTime: [
          { required: true, message: '请选择成立时间', trigger: 'change' }
        ],
        presidentPhone: [
          { required: true, message: '请输入负责人联系电话', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ],
        purpose: [
          { required: true, message: '请输入板块宗旨', trigger: 'blur' }
        ],
        constitution: [
          { required: true, message: '请输入板块章程', trigger: 'blur' }
        ],
        founderInfo: [
          { required: true, message: '请输入发起人信息', trigger: 'blur' }
        ],
        advisorInfo: [
          { required: true, message: '请输入指导老师信息', trigger: 'blur' }
        ],
        activityPlan: [
          { required: true, message: '请输入板块活动计划', trigger: 'blur' }
        ]
      },
      categoryList: [],
      isSubmitting: false,
      userInfo: {},
      logoFile: null,
      logoUploading: false
    }
  },
  mounted() {
    this.loadUserInfo()
    this.loadCategoryList()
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
    loadCategoryList() {
      getAllClubCategories()
        .then(response => {
          if (response.data.success) {
            this.categoryList = response.data.data || []
          } else {
            this.$message.error('加载分类列表失败')
          }
        })
        .catch(error => {
          this.$message.error('加载分类列表异常')
          console.error(error)
        })
    },
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (!valid) {
          return false
        }
        
        if (!this.userInfo.userId) {
          this.$message.error('请先登录')
          return
        }
        
        this.isSubmitting = true
        const params = {
          studentId: this.userInfo.userId,
          clubName: this.form.clubName,
          categoryId: this.form.categoryId,
          logo: this.form.logo,
          description: this.form.description,
          foundingTime: this.form.foundingTime,
          presidentPhone: this.form.presidentPhone,
          purpose: this.form.purpose,
          constitution: this.form.constitution,
          founderInfo: this.form.founderInfo,
          advisorInfo: this.form.advisorInfo,
          activityPlan: this.form.activityPlan
        }
        
        submitClubEstablishmentApplication(params)
          .then(response => {
            if (response.data.success) {
              this.$message.success('申请提交成功，请等待管理员审核')
              this.$router.push('/student/clubEstablishmentList')
            } else {
              this.$message.error(response.data.message || '申请提交失败')
            }
          })
          .catch(error => {
            this.$message.error('申请提交异常')
            console.error(error)
          })
          .finally(() => {
            this.isSubmitting = false
          })
      })
    },
    handleReset() {
      this.$refs.form.resetFields()
    },
    handleCancel() {
      this.$router.push('/student/clubEstablishmentList')
    },
    handleLogoChange(file) {
      this.logoFile = file
    },
    handleUploadLogo() {
      if (!this.logoFile) {
        this.$message.error('请先选择图片')
        return
      }

      this.logoUploading = true
      uploadClubLogo(this.logoFile.raw)
        .then(response => {
          if (response.data.success) {
            this.form.logo = response.data.data.logoUrl
            this.$message.success('logo上传成功')
            this.logoFile = null
          } else {
            this.$message.error('logo上传失败：' + response.data.message)
          }
        })
        .catch(error => {
          this.$message.error('logo上传异常')
          console.error(error)
        })
        .finally(() => {
          this.logoUploading = false
        })
    }
  }
}
</script>

<style scoped>
.new-club-application {
  background: #f5f7fa;
  padding: 30px 20px;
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

.form-wrapper {
  max-width: 900px;
  margin: 0 auto;
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.form-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 30px;
  text-align: center;
}

.application-form {
  margin-top: 20px;
}

.application-form >>> .el-form-item__label {
  font-weight: 500;
  color: #606266;
}

.application-form >>> .el-input__inner,
.application-form >>> .el-textarea__inner {
  border-radius: 6px;
}

.application-form >>> .el-button {
  border-radius: 6px;
  padding: 10px 20px;
}

.logo-upload-wrapper {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.logo-preview-large {
  width: 150px;
  height: 150px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #f5f7fa;
}

.logo-preview-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.logo-placeholder {
  color: #909399;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .new-club-application {
    padding: 15px 10px;
  }

  .form-wrapper {
    padding: 20px 15px;
  }

  .form-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
}
</style>

