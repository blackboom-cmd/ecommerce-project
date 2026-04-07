<template>
  <div class="login-background">
    <h1 class="login-title">电商项目</h1>
    <div class="login-container">
      <h2>{{ isRegister ? '注册' : '登录' }}</h2>

      <el-input v-model="form.username" placeholder="用户名" />
      <el-input v-model="form.password" type="password" placeholder="密码" style="margin-top:10px;" />

      <template v-if="isRegister">
        <el-input v-model="form.email" placeholder="邮箱" style="margin-top:10px;" />
        <el-input v-model="form.phone" placeholder="手机号" style="margin-top:10px;" />
      </template>

      <el-button type="primary" @click="handleSubmit" style="margin-top:15px;">
        {{ isRegister ? '注册' : '登录' }}
      </el-button>

      <el-button type="text" @click="toggleMode" style="margin-top:10px;">
        {{ isRegister ? '已有账号？登录' : '没有账号？注册' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import authApi from '../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()

const isRegister = ref(false)

const form = ref({
  username: '',
  password: '',
  email: '',
  phone: ''
})

const toggleMode = () => {
  isRegister.value = !isRegister.value
  // 清空表单
  form.value = {
    username: '',
    password: '',
    email: '',
    phone: ''
  }
}

const handleSubmit = async () => {
  if (!form.value.username.trim() || !form.value.password.trim()) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  try {
    if (isRegister.value) {
      // 注册
      const res = await authApi.register({
        username: form.value.username,
        password: form.value.password,
        email: form.value.email || '',
        phone: form.value.phone || '',
        role: 'USER'
      })
      const user = res
      ElMessage.success('注册成功，请登录')
      toggleMode() // 切换回登录
    } else {
      // 登录
      const res = await authApi.login({
        username: form.value.username,
        password: form.value.password
      })
      // res 已经是 response.data.data，即 LoginResponse 对象
      const loginData = res
      if (!loginData || !loginData.token || !loginData.userId) {
        ElMessage.error('登录返回数据异常，缺少必要字段')
        return
      }

      // 保存完整的登录响应数据到 sessionStorage
      const userData = {
        token: loginData.token,
        userId: loginData.userId,
        id: loginData.userId, // 添加 id 字段，与 userId 保持一致
        username: loginData.username || '',
        role: loginData.role || 'USER',
        email: loginData.email || '',
        phone: loginData.phone || ''
      }
      sessionStorage.setItem('user', JSON.stringify(userData))
      sessionStorage.setItem('token', loginData.token)

      // 设置 axios 默认请求头，携带 token（确保后续请求自动认证）
      import('../utils/request').then(({ default: axiosInstance }) => {
        axiosInstance.defaults.headers.common['Authorization'] = `Bearer ${loginData.token}`
      })

      ElMessage.success('登录成功')
      // 跳转到用户页面
      router.push('/users')
    }
  } catch (e) {
    const msg = e.response?.data?.message || (isRegister.value ? '注册失败' : '登录失败')
    ElMessage.error(msg)
  }
}
</script>

<style scoped>
.login-background {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #1e3c72 0%, #2a5298 100%);
  padding: 20px;
}

.login-container {
  width: 360px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10px);
}

.login-container h2 {
  color: #409eff;
  text-align: center;
  margin-bottom: 30px;
  font-weight: 500;
  font-size: 24px;
}

.login-container .el-input {
  margin-bottom: 20px;
}

.login-container .el-input:first-of-type {
  margin-top: 10px;
}

.login-container .el-button--primary {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  margin-top: 5px;
}

.login-container .el-button--text {
  width: 100%;
  text-align: center;
  margin-top: 15px;
  color: #606266;
}

.login-title {
  position: absolute;
  top: 80px;
  left: 50%;
  transform: translateX(-50%);
  color: white;
  font-size: 36px;
  font-weight: bold;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  z-index: 1;
  margin: 0;
}
</style>
