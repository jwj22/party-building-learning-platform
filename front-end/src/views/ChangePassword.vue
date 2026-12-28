<template>
  <div class="change-password-container">
    <!-- 页面Header -->
    <div class="page-header">
      <div class="header-content">
        <h2 class="header-title">
          修改密码
        </h2>
        <p class="header-description">
          为了保护您的账户安全，请定期更新密码。建议使用包含字母、数字和特殊字符的强密码，并定期更换。
        </p>
      </div>
    </div>

    <!-- 修改密码表单 -->
    <div class="form-wrapper">
      <el-form
        ref="changePasswordForm"
        :model="formData"
        :rules="rules"
        label-width="100px"
        class="change-password-form"
      >
        <!-- 原密码输入 -->
        <el-form-item label="原密码" prop="oldPassword">
          <el-input
            v-model="formData.oldPassword"
            type="password"
            placeholder="请输入原密码"
            prefix-icon="el-icon-lock"
            show-password
            @keyup.enter.native="handleSubmit"
          ></el-input>
        </el-form-item>

        <!-- 新密码输入 -->
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="formData.newPassword"
            type="password"
            placeholder="请输入新密码（至少6位）"
            prefix-icon="el-icon-lock"
            show-password
            @keyup.enter.native="handleSubmit"
          ></el-input>
        </el-form-item>

        <!-- 确认新密码输入 -->
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="formData.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            prefix-icon="el-icon-lock"
            show-password
            @keyup.enter.native="handleSubmit"
          ></el-input>
        </el-form-item>

        <!-- 提示信息 -->
        <div class="password-tips">
          <p>
            <i class="el-icon-info"></i>
            <span>密码应包含大小写字母、数字和特殊符号，长度不少于8位</span>
          </p>
        </div>

        <!-- 操作按钮 -->
        <el-form-item class="button-group">
          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="loading"
            class="submit-btn"
          >
            {{ loading ? '提交中...' : '提交修改' }}
          </el-button>
          <el-button @click="handleReset" :disabled="loading">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 密码强度提示 -->
    <div class="password-strength">
      <h3>密码强度要求</h3>
      <ul>
        <li :class="{ met: formData.newPassword.length >= 6 }">
          <i class="el-icon-check"></i>
          <span>长度至少6位</span>
        </li>
        <li :class="{ met: hasUpperCase(formData.newPassword) }">
          <i class="el-icon-check"></i>
          <span>包含大写字母</span>
        </li>
        <li :class="{ met: hasLowerCase(formData.newPassword) }">
          <i class="el-icon-check"></i>
          <span>包含小写字母</span>
        </li>
        <li :class="{ met: hasNumber(formData.newPassword) }">
          <i class="el-icon-check"></i>
          <span>包含数字</span>
        </li>
      </ul>
    </div>
  </div>
</template>

<script>
import { changePassword } from '../api/user'

export default {
  name: 'ChangePassword',
  data() {
    const validatePassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入新密码'))
      } else if (value.length < 6) {
        callback(new Error('密码长度不少于6位'))
      } else {
        callback()
      }
    }

    const validateConfirmPassword = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请确认密码'))
      } else if (value !== this.formData.newPassword) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }

    return {
      formData: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      loading: false,
      rules: {
        oldPassword: [
          { required: true, message: '请输入原密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, max: 50, message: '密码长度为6-50位', trigger: 'blur' },
          { validator: validatePassword, trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    hasUpperCase(str) {
      return /[A-Z]/.test(str)
    },
    hasLowerCase(str) {
      return /[a-z]/.test(str)
    },
    hasNumber(str) {
      return /[0-9]/.test(str)
    },
    handleSubmit() {
      this.$refs.changePasswordForm.validate(valid => {
        if (valid) {
          this.loading = true
          const userInfo = JSON.parse(localStorage.getItem('userInfo'))
          changePassword(userInfo.userId, this.formData.oldPassword, this.formData.newPassword)
            .then(result => {
              this.loading = false
              if (result.success) {
                this.$message.success('密码修改成功')
                this.handleReset()
              } else {
                this.$message.error(result.message)
              }
            })
            .catch(error => {
              this.loading = false
              this.$message.error('密码修改请求失败，请检查网络连接')
              console.error('修改密码错误:', error)
            })
        }
      })
    },
    handleReset() {
      this.$refs.changePasswordForm.resetFields()
    }
  }
}
</script>

<style scoped>
.change-password-container {
  min-height: 100%;
  background: #f5f7fa;
  padding: 30px;
}

.page-header {
  background: white;
  border-radius: 12px;
  padding: 30px 40px;
  margin-bottom: 40px;
  text-align: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.page-header h2 {
  font-size: 28px;
  color: #1e3a8a;
  margin: 0 0 10px;
  font-weight: 600;
}

.page-header p {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.form-wrapper {
  background: white;
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  max-width: 500px;
  margin-left: auto;
  margin-right: auto;
}

.change-password-form >>> .el-form-item {
  margin-bottom: 24px;
}

.change-password-form >>> .el-form-item__label {
  color: #333;
  font-weight: 500;
}

.change-password-form >>> .el-input__inner {
  height: 40px;
  border-radius: 6px;
  border: 1px solid #ddd;
  transition: all 0.3s;
}

.change-password-form >>> .el-input__inner:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

.change-password-form >>> .el-input__prefix {
  color: #999;
}

.password-tips {
  margin-bottom: 24px;
  padding: 12px 16px;
  background: #f0f9ff;
  border-left: 4px solid #3b82f6;
  border-radius: 4px;
  font-size: 13px;
  color: #1e40af;
}

.password-tips p {
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.password-tips i {
  font-size: 14px;
}

.button-group {
  margin-bottom: 0;
}

.button-group >>> .el-form-item__content {
  display: flex;
  gap: 12px;
}

.submit-btn {
  min-width: 120px;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(30, 58, 138, 0.3);
}

.button-group >>> .el-button--default {
  color: #666;
  border-color: #ddd;
  background: white;
}

.password-strength {
  background: white;
  border-radius: 12px;
  padding: 30px 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  max-width: 500px;
  margin: 0 auto;
}

.password-strength h3 {
  font-size: 16px;
  color: #333;
  margin: 0 0 20px;
  font-weight: 600;
}

.password-strength ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.password-strength li {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  color: #999;
  font-size: 14px;
  transition: all 0.3s;
}

.password-strength li.met {
  color: #52c41a;
}

.password-strength li i {
  font-size: 16px;
  opacity: 0.3;
}

.password-strength li.met i {
  opacity: 1;
  color: #52c41a;
}

@media (max-width: 768px) {
  .change-password-container {
    padding: 20px 15px;
  }

  .form-wrapper {
    padding: 30px 20px;
  }

  .page-header h2 {
    font-size: 24px;
  }

  .password-strength {
    padding: 25px 20px;
  }
}
</style>

