<template>
  <div class="register-container">
    <!-- 背景动画层 -->
    <div class="register-background">
      <div class="pet-animation">
        <div class="paw-print paw1"></div>
        <div class="paw-print paw2"></div>
        <div class="paw-print paw3"></div>
        <div class="paw-print paw4"></div>
      </div>
    </div>
    
    <!-- 注册框 -->
    <div class="register-box">
      <!-- 头部标题 -->
      <div class="register-header">
        <h2>大学板块活动管理系统</h2>
        <div class="subtitle">账号注册</div>
      </div>
      
      <!-- 注册表单 -->
      <el-form 
        ref="registerForm" 
        :model="registerForm" 
        :rules="rules" 
        class="register-form"
      >
        <!-- 用户名输入 -->
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            prefix-icon="el-icon-user"
            placeholder="请输入用户名"
            clearable
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            prefix-icon="el-icon-lock"
            type="password"
            placeholder="请输入密码"
            clearable
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        
        <!-- 确认密码输入 -->
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            prefix-icon="el-icon-lock"
            type="password"
            placeholder="请再次输入密码"
            clearable
            @keyup.enter.native="handleRegister"
          ></el-input>
        </el-form-item>
        
        <!-- 验证码输入 -->
        <el-form-item prop="captcha">
          <div class="captcha-container">
            <el-input
              v-model="registerForm.captcha"
              prefix-icon="el-icon-picture"
              placeholder="请输入验证码"
              clearable
              maxlength="4"
              @keyup.enter.native="handleRegister"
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
        
        <!-- 注册按钮 -->
        <el-form-item>
          <el-button 
            type="primary" 
            @click="handleRegister"
            :loading="loading"
            class="register-button"
          >
            {{ loading ? '注册中...' : '注册' }}
          </el-button>
        </el-form-item>
        
        <!-- 登录链接 -->
        <div class="login-link">
          已有账号？<span @click="handleLogin">立即登录</span>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
import { register } from '../api/user'

export default {
  name: 'Register',
  data() {
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        captcha: '',
        role: '学生' // 默认设置为学生身份
      },
      captchaCode: '',
      loading: false,
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度至少为 6 个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          {
            validator: (rule, value, callback) => {
              if (value !== this.registerForm.password) {
                callback(new Error('两次输入的密码不一致'));
              } else {
                callback();
              }
            },
            trigger: 'blur'
          }
        ],
        captcha: [
          { required: true, message: '请输入验证码', trigger: 'blur' },
          { min: 4, max: 4, message: '验证码为4位', trigger: 'blur' }
        ]
        // 移除role验证规则
      }
    }
  },
  mounted() {
    // 页面加载时生成验证码
    this.generateCaptcha();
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
      this.registerForm.captcha = '';
    },
    
    // 注册处理
    handleRegister() {
      this.$refs.registerForm.validate(valid => {
        if (valid) {
          // 前端验证验证码
          if (this.registerForm.captcha !== this.captchaCode) {
            this.$notify({
              title: '错误',
              message: '验证码错误，请重新输入',
              type: 'error',
              duration: 2000
            });
            this.generateCaptcha();
            this.registerForm.captcha = '';
            return;
          }
          
          // 调用后端注册接口
          this.loading = true;
          register(this.registerForm.username, this.registerForm.password)
            .then(response => {
              this.loading = false;
              if (response.data.success) {
                this.$notify({
                  title: '成功',
                  message: response.data.message,
                  type: 'success',
                  duration: 2000
                });
                
                // 注册成功后跳转到登录页面
                setTimeout(() => {
                  this.$router.push('/');
                }, 2000);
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
                message: '注册失败，请检查网络连接',
                type: 'error',
                duration: 2000
              });
              console.error(error);
            });
        }
      });
    },
    
    // 登录处理
    handleLogin() {
      this.$router.push('/');
    }
  }
}
</script>

<style scoped>
/* 外层容器 */
.register-container {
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
.register-background {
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

/* 注册框 */
.register-box {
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
.register-header {
  text-align: center;
  margin-bottom: 35px;
}

.register-header h2 {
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
.register-form {
  margin-top: 20px;
}

.register-form >>> .el-input__inner {
  height: 45px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  transition: all 0.3s;
}

.register-form >>> .el-input__inner:focus {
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

/* 注册按钮样式 */
.register-button {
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

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(30, 58, 138, 0.3);
}

/* 登录链接样式 */
.login-link {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.login-link span {
  color: #1e3a8a;
  cursor: pointer;
  font-weight: 600;
  transition: color 0.3s;
}

.login-link span:hover {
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

/* 响应式设计 */
@media (max-width: 768px) {
  .register-box {
    width: 360px;
    padding: 30px 40px;
  }
}

@media (max-width: 480px) {
  .register-box {
    width: 90%;
    padding: 25px 30px;
  }
  
  .paw-print {
    width: 80px;
    height: 80px;
  }
}
</style>