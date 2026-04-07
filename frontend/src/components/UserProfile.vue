<!-- src/components/UserProfile.vue -->
<template>
  <div class="user-profile">
    <h2>个人信息</h2>

    <el-card class="profile-card">
      <div class="profile-header">
        <el-avatar :size="80" class="avatar">用户</el-avatar>
        <div class="profile-info">
          <h3>{{ user.username }}</h3>
          <el-tag :type="user.role === 'ADMIN' ? 'danger' : 'success'">{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</el-tag>
        </div>
      </div>

      <el-divider />

      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户ID">{{ user.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ user.email || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ user.phone || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ user.role }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ formatDate(user.createTime) }}</el-descriptions-item>
      </el-descriptions>

      <div class="action-buttons">
        <el-button type="primary" @click="handleEdit">编辑信息</el-button>
        <el-button @click="handleChangePassword">修改密码</el-button>
      </div>
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑个人信息" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="角色" v-if="user.role === 'ADMIN'">
          <el-input v-model="editForm.role" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import usersApi from '../api/users.js'

const props = defineProps({
  userId: {
    type: Number,
    default: null
  }
})

const user = ref({})
const editDialogVisible = ref(false)
const editForm = ref({})

// 获取当前登录用户信息
const fetchUser = async () => {
  try {
    let userData
    if (props.userId) {
      // 如果传入了userId，则获取指定用户（管理员查看其他用户）
      const res = await usersApi.getUserById(props.userId)
      userData = res
    } else {
      // 否则获取当前用户（通过/users接口，后端会返回当前用户）
      const res = await usersApi.getAllUsers()
      // 对于普通用户，返回的是单元素数组；对于管理员，需要从列表中找到当前用户
      const users = res
      if (Array.isArray(users)) {
        // 尝试从sessionStorage获取当前用户ID
        const currentUserStr = sessionStorage.getItem('user')
        if (currentUserStr) {
          const currentUser = JSON.parse(currentUserStr)
          const currentUserId = currentUser.id || currentUser.userId
          userData = users.find(u => u.id === currentUserId) || users[0]
        } else {
          userData = users[0]
        }
      }
    }
    user.value = userData || {}
  } catch (err) {
    console.error('获取用户信息失败:', err)
    ElMessage.error('获取用户信息失败')
  }
}

const formatDate = (timestamp) => {
  if (!timestamp) return '未知'
  const date = new Date(timestamp)
  return date.toLocaleString()
}

const handleEdit = () => {
  editForm.value = { ...user.value }
  editDialogVisible.value = true
}

const handleChangePassword = () => {
  ElMessage.info('修改密码功能待实现')
}

const submitEdit = async () => {
  try {
    await usersApi.updateUser(editForm.value)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    fetchUser() // 刷新信息
  } catch (err) {
    console.error('更新用户信息失败:', err)
    ElMessage.error('更新失败')
  }
}

onMounted(() => {
  fetchUser()
})
</script>

<style scoped>
.user-profile {
  max-width: 800px;
  margin: 0 auto;
}

.profile-card {
  margin-top: 20px;
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.profile-info h3 {
  margin: 0 0 10px 0;
  font-size: 24px;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>