<template>
  <div style="display:flex">

    <!-- 左侧菜单 -->
    <div class="sidebar">
      <h3>电商后台</h3>

      <p><router-link to="/users" class="nav-link nav-users">用户管理</router-link></p>
      <p><router-link to="/products" class="nav-link nav-products">商品管理</router-link></p>
      <p><router-link to="/categories" class="nav-link nav-categories">分类管理</router-link></p>
      <p><router-link to="/cart" class="nav-link nav-cart">购物车</router-link></p>
      <p><router-link to="/orders" class="nav-link nav-orders">订单管理</router-link></p>
      <p style="margin-top: 20px;">
        <el-button type="danger" plain @click="handleLogout" style="width: 100%;">退出登录</el-button>
      </p>
    </div>

    <!-- 右侧内容 -->
    <div style="flex:1;padding:20px">
      <router-view />
    </div>

  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 清除用户信息和token
    sessionStorage.removeItem('user')
    sessionStorage.removeItem('token')

    // 清除axios默认请求头（可选）
    try {
      const { default: axiosInstance } = await import('../utils/request')
      delete axiosInstance.defaults.headers.common['Authorization']
    } catch (e) {
      console.warn('清除axios请求头失败:', e)
    }

    ElMessage.success('退出登录成功')

    // 跳转到登录页面
    router.push('/login')
  } catch (error) {
    // 用户点击取消
    if (error !== 'cancel') {
      console.error('退出登录失败:', error)
      ElMessage.error('退出登录失败')
    }
  }
}
</script>

<style scoped>
/* 左侧菜单样式 */
.sidebar {
  width: 200px;
  height: 100vh;
  padding: 20px;
  background: linear-gradient(180deg, #1e3c72 0%, #2a5298 100%);
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  min-height: 100vh;
}

.sidebar h3 {
  color: white;
  text-align: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  font-weight: 500;
  font-size: 20px;
}

.sidebar p {
  margin-bottom: 0;
}

.sidebar a {
  display: block;
  padding: 12px 20px 12px 16px;
  color: #333;
  text-decoration: none;
  border-radius: 8px 0 0 8px;
  transition: all 0.3s ease;
  font-weight: 500;
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-right: none;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  background-color: rgba(255, 255, 255, 0.9);
  position: relative;
  margin-bottom: 28px;
}

.sidebar a::after {
  content: '';
  position: absolute;
  right: -10px;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 20px;
  background-color: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-left: none;
  border-radius: 0 50% 50% 0;
  box-shadow: 2px 0 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.sidebar a:hover {
  background-color: rgba(0, 150, 255, 0.1);
  color: #007acc;
  transform: translateX(5px);
  border-color: #007acc;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.sidebar a.router-link-active {
  background-color: rgba(0, 150, 255, 0.2);
  color: #007acc;
  border-left: 4px solid #409eff;
  box-shadow: inset 0 3px 6px rgba(0, 0, 0, 0.2), 0 1px 2px rgba(0, 0, 0, 0.1);
  transform: translateY(2px);
  border-color: #409eff;
}

.sidebar a.router-link-active::after {
  background-color: rgba(0, 150, 255, 0.2);
  border-color: #409eff;
  box-shadow: inset 1px 0 3px rgba(0, 0, 0, 0.2);
}

/* 退出按钮样式 */
.sidebar .el-button--danger.is-plain {
  background-color: transparent;
  border-color: rgba(255, 255, 255, 0.3);
  color: rgba(255, 255, 255, 0.8);
  margin-top: 30px;
  transition: all 0.3s ease;
}

.sidebar .el-button--danger.is-plain:hover {
  border-color: #f56c6c;
  color: #f56c6c;
  background-color: rgba(245, 108, 108, 0.2);
}

/* 右侧内容区域 */
div[style*="flex:1"] {
  background-color: #f8f9fa;
  min-height: 100vh;
  padding: 24px !important;
}

/* 导航链接图标 */
.nav-link {
  position: relative;
  padding-left: 40px !important;
}

.nav-link::before {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 16px;
  opacity: 0.8;
}

.nav-users::before {
  content: "👤";
}

.nav-products::before {
  content: "📦";
}

.nav-categories::before {
  content: "🏷️";
}

.nav-cart::before {
  content: "🛒";
}

.nav-orders::before {
  content: "📋";
}

/* 增强导航悬停效果（已由主样式覆盖） */
</style>