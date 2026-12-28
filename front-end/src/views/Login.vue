<template>
  <div class="login-container">
    <!-- 测试账号卡片 -->
    <div v-if="showTestAccounts" class="test-accounts-card">
      <div class="test-accounts-header">
        <span>测试账号</span>
        <i class="el-icon-close" @click="showTestAccounts = false"></i>
      </div>
      <div class="test-accounts-content">
        <div 
          v-for="(account, role) in testAccounts" 
          :key="role"
          class="test-account-item"
          @click="fillAccount(account.username, role)"
        >
          <div class="account-role">{{ role }}</div>
          <div class="account-info">
            <div class="account-username">账号：{{ account.username }}</div>
            <div class="account-password">密码：{{ demoPassword }}</div>
          </div>
        </div>
        <div v-if="testAccountsLoading" class="test-accounts-loading">加载中...</div>
        <div v-if="!testAccountsLoading && Object.keys(testAccounts).length === 0" class="test-accounts-empty">暂无测试账号</div>
      </div>
    </div>
    
    <!-- 背景动画层 -->
    <div class="login-background">
      <div class="pet-animation">
        <div class="paw-print paw1"></div>
        <div class="paw-print paw2"></div>
        <div class="paw-print paw3"></div>
        <div class="paw-print paw4"></div>
      </div>
    </div>
    
    <!-- 登录框 -->
    <div class="login-box">
      <!-- 头部标题 -->
      <div class="login-header">
        <h2>党建知识学习平台</h2>
        <div class="subtitle">计算机工程学院</div>
      </div>
      
      <!-- 登录表单 -->
      <el-form 
        ref="loginForm" 
        :model="loginForm" 
        :rules="rules" 
        class="login-form"
      >
        <!-- 用户名输入 -->
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            prefix-icon="el-icon-user"
            placeholder="请输入用户名"
            clearable
            @keyup.enter.native="handleLogin"
          ></el-input>
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            prefix-icon="el-icon-lock"
            type="password"
            placeholder="请输入密码"
            clearable
            @keyup.enter.native="handleLogin"
          ></el-input>
        </el-form-item>
        
        <!-- 验证码输入 -->
        <el-form-item prop="captcha">
          <div class="captcha-container">
            <el-input
              v-model="loginForm.captcha"
              prefix-icon="el-icon-picture"
              placeholder="请输入验证码"
              clearable
              maxlength="4"
              @keyup.enter.native="handleLogin"
              style="width: 60%;"
            ></el-input>
            <div class="captcha-image" @click="refreshCaptcha">
              <canvas 
                ref="captchaCanvas"
                width="170"
                height="45"
              ></canvas>
              <div class="refresh-hint">点击刷新</div>
            </div>
          </div>
        </el-form-item>
        
        <!-- 身份选择 -->
        <el-form-item prop="role">
          <div class="role-selector">
            <div
              class="role-option"
              :class="{ active: loginForm.role === '学生' }"
              @click="loginForm.role = '学生'"
            >
              <i class="el-icon-user"></i>
              <span>学生</span>
            </div>
            <div
              class="role-option"
              :class="{ active: loginForm.role === '负责人' }"
              @click="loginForm.role = '负责人'"
            >
              <i class="el-icon-s-custom"></i>
              <span>负责人</span>
            </div>
            <div
              class="role-option"
              :class="{ active: loginForm.role === '管理员' }"
              @click="loginForm.role = '管理员'"
            >
              <i class="el-icon-setting"></i>
              <span>管理员</span>
            </div>
          </div>
        </el-form-item>
        
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleLogin"
            :loading="loading"
            class="login-button"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>
        
        <!-- 注册链接 -->
        <div class="register-link">
          还没有账号？<span @click="handleRegister">立即注册</span>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { login, getTestAccounts } from '../api/user'

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: '',
        password: '',
        captcha: '',
        role: '学生'
      },
      captchaCode: '',
      loading: false,
      showTestAccounts: false, // 控制测试账号卡片显示/隐藏
      testAccounts: {}, // 测试账号数据（仅含用户名，不含密码）
      testAccountsLoading: false, // 测试账号加载状态
      demoPassword: '123456', // 演示账号默认密码与后台新增用户默认密码一致
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' }
        ],
        captcha: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { min: 4, max: 4, message: '验证码为4位', trigger: 'blur' }
        ],
        role: [
          { required: true, message: '请选择身份', trigger: 'change' }
        ]
      }
    }
  },
  mounted() {
    // 页面加载时生成验证码
    this.generateCaptcha();
    // 加载测试账号
    this.loadTestAccounts();
  },
  methods: {
    // 生成4位随机数字验证码
    generateCaptchaCode() {
      let code = '';
      for (let i = 0; i < 4; i++) {
        code += Math.floor(Math.random() * 10);
      }
      return code;
    },
    
    // 绘制验证码到Canvas
    drawCaptchaToCanvas(captchaCode) {
      const canvas = this.$refs.captchaCanvas;
      const ctx = canvas.getContext('2d');
      
      // 清空画布，填充背景色
      ctx.fillStyle = '#f5f5f5';
      ctx.fillRect(0, 0, canvas.width, canvas.height);
      
      // 绘制干扰线
      for (let i = 0; i < 2; i++) {
        ctx.strokeStyle = 'rgba(200, 200, 200, 0.3)';
        ctx.lineWidth = 1;
        ctx.beginPath();
        ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height);
        ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height);
        ctx.stroke();
      }
      
      // 绘制干扰点
      for (let i = 0; i < 10; i++) {
        ctx.fillStyle = 'rgba(100, 100, 100, 0.2)';
        ctx.fillRect(
          Math.random() * canvas.width,
          Math.random() * canvas.height,
          2,
          2
        );
      }
      
      // 绘制验证码文字
      ctx.font = 'bold 32px Arial';
      ctx.fillStyle = '#333333';
      ctx.textBaseline = 'middle';
      ctx.textAlign = 'center';
      ctx.fillText(captchaCode, canvas.width / 2, canvas.height / 2);
    },
    
    // 生成并绘制验证码
    generateCaptcha() {
      this.captchaCode = this.generateCaptchaCode();
      this.$nextTick(() => {
        this.drawCaptchaToCanvas(this.captchaCode);
      });
    },
    
    // 刷新验证码
    refreshCaptcha() {
      this.generateCaptcha();
      this.loginForm.captcha = '';
    },
    
    // 登录处理
    handleLogin() {
      this.$refs.loginForm.validate(valid => {
        if (valid) {
          // 前端验证验证码
          if (this.loginForm.captcha !== this.captchaCode) {
            this.$notify({
              title: '错误',
              message: '验证码错误，请重新输入',
              type: 'error',
              duration: 2000
            });
            this.generateCaptcha();
            this.loginForm.captcha = '';
            return;
          }
          
          // 调用后端登录接口
          this.loading = true;
          login(this.loginForm.username, this.loginForm.password, this.loginForm.role)
            .then(response => {
              this.loading = false;
              if (response.data.success) {
				const token = response.data.data.token;   // 声明 token 变量
				localStorage.setItem('token', token); 
                // 保存用户信息到localStorage
                localStorage.setItem('userInfo', JSON.stringify(response.data.data));
                
                this.$notify({
                  title: '成功',
                  message: response.data.message,
                  type: 'success',
                  duration: 2000
                });
                
                // 根据角色跳转到不同页面
                if (this.loginForm.role === '管理员') {
                  this.$router.push('/admin/home');
                } else if (this.loginForm.role === '负责人') {
                  this.$router.push('/clubManager/home');
                } else {
                  this.$router.push('/student/home');
                }
              } else {
                this.$notify({
                  title: '错误',
                  message: response.data.message,
                  type: 'error',
                  duration: 2000
                });
              }
            })
            .catch(error => {
              this.loading = false;
              this.$notify({
                title: '错误',
                message: '登录失败，请检查网络连接',
                type: 'error',
                duration: 2000
              });
              console.error(error);
            });
        }
      });
    },
    
    // 注册处理
    handleRegister() {
      this.$router.push('/register');
    },
    
    // 加载测试账号
    loadTestAccounts() {
      this.testAccountsLoading = true;
      getTestAccounts()
        .then(response => {
          this.testAccountsLoading = false;
          if (response.data.success && response.data.data && response.data.data.accounts) {
            this.testAccounts = response.data.data.accounts;
          }
        })
        .catch(error => {
          this.testAccountsLoading = false;
          console.error('加载测试账号失败', error);
        });
    },
    
    // 填充账号密码
    fillAccount(username, role) {
      this.loginForm.username = username;
      this.loginForm.password = this.demoPassword;
      this.loginForm.role = role;
    }
  }
}
</script>

<style scoped>
/* 外层容器 */
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  overflow: hidden;
  position: relative;
}

/* 背景动画层 */
.login-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.pet-animation {
  position: relative;
  width: 100%;
  height: 100%;
}

.paw-print {
  position: absolute;
  width: 100px;
  height: 100px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='white' opacity='0.1'%3E%3Cpath d='M12 2C10.3431 2 9 3.34315 9 5V7H7C5.34315 7 4 8.34315 4 10V12C4 13.6569 5.34315 15 7 15H9V17C9 18.6569 10.3431 20 12 20C13.6569 20 15 18.6569 15 17V15H17C18.6569 15 20 13.6569 20 12V10C20 8.34315 18.6569 7 17 7H15V5C15 3.34315 13.6569 2 12 2Z'/%3E%3C/svg%3E");
  background-size: contain;
  background-repeat: no-repeat;
  animation: pawAnimation 20s infinite;
}

.paw1 {
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.paw2 {
  top: 10%;
  right: 10%;
  animation-delay: 5s;
}

.paw3 {
  bottom: 10%;
  left: 10%;
  animation-delay: 10s;
}

.paw4 {
  bottom: 10%;
  right: 10%;
  animation-delay: 15s;
}

/* 登录框 */
.login-box {
  position: relative;
  z-index: 1;
  width: 420px;
  background: white;
  padding: 40px 50px;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  animation: slideIn 0.6s ease-out;
}

/* 头部样式 */
.login-header {
  text-align: center;
  margin-bottom: 35px;
}

.login-header h2 {
  color: #1e3a8a;
  font-size: 26px;
  font-weight: 600;
  margin: 10px 0;
}

.subtitle {
  color: #3b82f6;
  font-size: 14px;
  margin: 5px 0;
}

/* 表单样式 */
.login-form {
  margin-top: 20px;
}

.login-form >>> .el-input__inner {
  height: 45px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
}

.login-form >>> .el-input__inner:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

/* 验证码样式 */
.captcha-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.captcha-image {
  width: 38%;
  height: 45px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.captcha-image:hover {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

.captcha-image canvas {
  width: 100%;
  height: 100%;
  display: block;
}

.refresh-hint {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  font-size: 10px;
  text-align: center;
  padding: 2px 0;
  opacity: 0;
  transition: opacity 0.3s;
}

.captcha-image:hover .refresh-hint {
  opacity: 1;
}

/* 身份选择样式 */
.role-selector {
  display: flex;
  gap: 15px;
  width: 100%;
}

.role-option {
  flex: 1;
  height: 70px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.role-option:hover {
  border-color: #3b82f6;
  background: rgba(59, 130, 246, 0.05);
}

.role-option.active {
  border-color: #1e3a8a;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  color: white;
}

.role-option i {
  font-size: 24px;
}

.role-option span {
  font-size: 14px;
  font-weight: 500;
}

/* 登录按钮样式 */
.login-button {
  width: 100%;
  height: 45px;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s;
  padding: 0;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(30, 58, 138, 0.3);
}

/* 注册链接样式 */
.register-link {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.register-link span {
  color: #1e3a8a;
  cursor: pointer;
  font-weight: 600;
  transition: color 0.3s;
}

.register-link span:hover {
  color: #3b82f6;
  text-decoration: underline;
}

/* 动画定义 */
@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pawAnimation {
  0%, 100% {
    opacity: 0;
    transform: scale(0.5) rotate(0deg);
  }
  50% {
    opacity: 1;
    transform: scale(1) rotate(360deg);
  }
}

/* 测试账号卡片样式 */
.test-accounts-card {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  min-width: 240px;
  max-width: 280px;
  overflow: hidden;
}

.test-accounts-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: linear-gradient(135deg, #1e3a8a 0%, #3b82f6 100%);
  color: white;
  font-size: 14px;
  font-weight: 600;
}

.test-accounts-header .el-icon-close {
  cursor: pointer;
  font-size: 16px;
  transition: transform 0.2s;
}

.test-accounts-header .el-icon-close:hover {
  transform: scale(1.2);
}

.test-accounts-content {
  padding: 8px;
  max-height: 400px;
  overflow-y: auto;
}

.test-account-item {
  padding: 8px 10px;
  margin-bottom: 6px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  background: #f9f9f9;
}

.test-account-item:hover {
  border-color: #3b82f6;
  background: rgba(59, 130, 246, 0.05);
  transform: translateX(2px);
}

.test-account-item:last-child {
  margin-bottom: 0;
}

.account-role {
  font-size: 13px;
  font-weight: 600;
  color: #1e3a8a;
  margin-bottom: 4px;
}

.account-info {
  font-size: 12px;
  color: #666;
}

.account-username {
  margin-bottom: 2px;
}

.account-password {
  color: #999;
}

.test-accounts-loading,
.test-accounts-empty {
  padding: 20px;
  text-align: center;
  color: #999;
  font-size: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-box {
    width: 360px;
    padding: 30px 40px;
  }
  
  .test-accounts-card {
    top: 10px;
    left: 10px;
    min-width: 200px;
    max-width: 240px;
  }
}

@media (max-width: 480px) {
  .login-box {
    width: 90%;
    padding: 25px 30px;
  }
  
  .role-selector {
    flex-direction: column;
    gap: 10px;
  }
  
  .role-option {
    height: 60px;
  }
  
  .paw-print {
    width: 80px;
    height: 80px;
  }
  
  .test-accounts-card {
    top: 10px;
    left: 10px;
    min-width: 180px;
    max-width: 220px;
  }
  
  .test-accounts-header {
    padding: 8px 10px;
    font-size: 12px;
  }
  
  .test-account-item {
    padding: 6px 8px;
  }
  
  .account-role {
    font-size: 12px;
  }
  
  .account-info {
    font-size: 11px;
  }
}
</style>