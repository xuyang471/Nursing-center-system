<template>
  <div class="login-container">
    <!-- 左侧背景图及蒙层 -->
    <div class="login-left">
      <div class="bg-overlay"></div>
    </div>
    
    <!-- 右侧登录卡片 -->
    <div class="login-card">
      <div class="card-header">
        <img src="@/assets/logo.png" alt="logo" class="login-logo" />
        <h2 class="login-title">东软颐养中心</h2>
        <div class="login-subtitle">关爱长者，智慧守护</div>
      </div>
      <el-form 
        ref="loginFormRef" 
        :model="loginForm" 
        :rules="rules"
        size="large"
        label-position="top"
        status-icon
      >
        <!-- 账号输入 -->
        <el-form-item prop="account" label="账号">
          <el-input
            v-model="loginForm.account"
            placeholder="请输入账号"
            clearable
            prefix-icon="User"
          />
        </el-form-item>
        
        <!-- 密码输入 -->
        <el-form-item prop="password" label="密码">
          <el-input
            v-model="loginForm.password"
            placeholder="请输入密码"
            show-password
            clearable
            prefix-icon="Lock"
          />
        </el-form-item>
        
        <!-- 验证码部分 -->
        <el-form-item prop="validCode" label="验证码">
          <div style="display: flex; align-items: center;">
            <el-input
              v-model="loginForm.validCode"
              placeholder="请输入验证码"
              clearable
              style="flex: 1; margin-right: 10px; border-radius: 8px;"
            />
            <div @click="refreshValidCode" style="cursor: pointer; border-radius: 8px; overflow: hidden; border: 1px solid #e0e0e0;">
              <canvas ref="canvasRef" width="100" height="40"></canvas>
            </div>
          </div>
        </el-form-item>
        
        <!-- 记住我 -->
        <el-form-item>
          <el-checkbox v-model="loginForm.remember" class="remember-checkbox">记住我</el-checkbox>
        </el-form-item>
        
        <!-- 登录按钮 -->
        <el-form-item>
          <el-button
            type="primary"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
        
        <!-- 错误提示 -->
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        <!-- 温馨提示 -->
        <div class="login-tip">如遇登录问题，请联系前台工作人员协助。</div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import axios from 'axios';

const router = useRouter()
const loginFormRef = ref(null)
const canvasRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')

// 生成的验证码
const validCode = ref('')

// 登录表单数据
const loginForm = reactive({
  account: '',
  password: '',
  validCode: '',
  remember: false
})

// 表单验证规则
const rules = {
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  validCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

// 生成随机验证码
const generateRandomCode = () => {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
  let code = ''
  for (let i = 0; i < 4; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  validCode.value = code
  return code
}

// 绘制验证码到 canvas
const drawCode = () => {
  if (!canvasRef.value) return

  const ctx = canvasRef.value.getContext('2d')
  if (!ctx) return

  const width = canvasRef.value.width
  const height = canvasRef.value.height

  // 清空画布
  ctx.clearRect(0, 0, width, height)

  // 填充背景色
  ctx.fillStyle = '#f0f0f0'
  ctx.fillRect(0, 0, width, height)

  // 绘制验证码文本
  const code = generateRandomCode()
  ctx.font = 'bold 24px Arial'
  ctx.fillStyle = '#333'
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  ctx.fillText(code, width / 2, height / 2)

  // 绘制干扰线
  ctx.strokeStyle = '#999'
  ctx.beginPath()
  ctx.moveTo(Math.random() * width, Math.random() * height)
  ctx.lineTo(Math.random() * width, Math.random() * height)
  ctx.stroke()

  ctx.beginPath()
  ctx.moveTo(Math.random() * width, Math.random() * height)
  ctx.lineTo(Math.random() * width, Math.random() * height)
  ctx.stroke()
}

// 刷新验证码
const refreshValidCode = () => {
  drawCode()
}

// 初始化验证码
onMounted(() => {
  drawCode()
})

// 登录处理
const handleLogin = () => {
  if (!loginFormRef.value) return
  loginFormRef.value.validate((valid) => {
    if (valid) {
      loading.value = true
      errorMessage.value = ''

      // 判断验证码是否正确
      if (loginForm.validCode.toLowerCase() !== validCode.value.toLowerCase()) {
        errorMessage.value = '验证码错误'
        refreshValidCode() // 刷新验证码
        loading.value = false
        return
      }

      const loginData = {
        account: loginForm.account,
        password: loginForm.password,
      }
      axios.post('/user/login', loginData)
        .then(response => {
          const data = response.data
          if (data.states === 200) {
            const userId = data.data.userId
            const userType = data.data.type

            console.log(userId,userType)

            // 将 userId 和 type 存储到 localStorage
            localStorage.setItem('userId', userId)
            localStorage.setItem('userType', userType)

       localStorage.setItem('token',data.data.token);


            // 如果记住我勾选，则存储账号和密码
            if (loginForm.remember) {
              localStorage.setItem('account', loginForm.account)
              localStorage.setItem('password', loginForm.password)
            } else {
              localStorage.removeItem('account')
              localStorage.removeItem('password')
            }

            // 显示成功消息
            ElMessage.success('登录成功！')

            // 根据身份类型跳转到不同的页面
            if (userType == 0) {
              
              router.push('/admin/')
            } else if (userType == 1) {
              router.push('/nursing/service')
            }
          } else {
            // 处理后端返回的错误信息
            refreshValidCode()
            errorMessage.value = data.msg
          }
        })
        .catch(error => {
          errorMessage.value = error.response ? error.response.data.msg : '登录失败，请检查网络或联系管理员'
        })
        .finally(() => {
          loading.value = false
        })
    }
  })
}
</script>

<style scoped>
.login-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.login-left {
  flex: 1;
  background-image: url('@/assets/background.png');
  background-size: cover;
  background-position: center;
  position: relative;
}

.bg-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(255,255,255,0.35);
  z-index: 1;
}

.login-card {
  width: 500px;
  padding: 48px 40px 32px 40px;
  background-color: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.10);
  border: 1.5px solid #e0eaff;
  margin: auto 0;
  animation: slideIn 0.5s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.login-logo {
  width: 120px;
  height: 120px;
  margin-bottom: 10px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(42,124,255,0.08);
}

.login-title {
  margin-bottom: 6px;
  color: #2a7cff;
  font-size: 2.1rem;
  font-weight: bold;
  letter-spacing: 1px;
  text-align: center;
}

.login-subtitle {
  font-size: 1.1rem;
  color: #6ad1e3;
  margin-bottom: 18px;
  text-align: center;
}

.el-form {
  width: 100%;
  font-size: 1.1rem;
}

.error-message {
  color: #f56c6c;
  margin-top: 10px;
  font-size: 1.05rem;
  text-align: center;
}

.login-btn {
  width: 100%;
  font-size: 1.2rem;
  height: 48px;
  border-radius: 8px;
  background: linear-gradient(90deg, #2a7cff 0%, #6ad1e3 100%);
  border: none;
}

.login-btn:hover {
  filter: brightness(1.08);
}

.remember-checkbox {
  font-size: 1.05rem;
  color: #2a7cff;
}

.login-tip {
  margin-top: 18px;
  color: #888;
  font-size: 1rem;
  text-align: center;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
  font-size: 1.1rem;
}

:deep(.el-input__inner) {
  border-radius: 8px;
  font-size: 1.1rem;
  height: 44px;
}

:deep(.el-checkbox__label) {
  font-size: 1.05rem;
}

:deep(.el-button) {
  border-radius: 8px;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}
</style>