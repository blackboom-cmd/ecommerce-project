<!-- src/components/UsersList.vue -->
<template>
  <div>
    <!-- 管理员视图 -->
    <div v-if="isAdmin">
      <h2>用户管理</h2>

      <!-- 新增按钮 -->
      <el-button type="primary" @click="openAddDialog">新增用户</el-button>

      <!-- 用户表格 -->
      <el-table :data="users" style="width: 100%" v-loading="loading" empty-text="暂无用户">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" :cell-style="{ color: '#1a1a1a', fontWeight: '600' }" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机" />
        <el-table-column prop="role" label="角色">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'success'">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240">
          <template #default="scope">
            <el-button size="small" @click="openDetailDialog(scope.row)">详情</el-button>
            <el-button size="small" @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteUser(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 普通用户视图 -->
    <UserProfile v-else />

    <!-- 新增 / 编辑弹窗（管理员专用） -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" v-if="isAdmin">
      <el-form :model="form">
        <el-form-item label="用户名">
          <el-input v-model="form.username"></el-input>
        </el-form-item>
        <el-form-item label="密码" v-if="!form.id">
          <el-input type="password" v-model="form.password"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email"></el-input>
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" placeholder="请选择角色">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗（管理员专用） -->
    <el-dialog v-model="detailDialogVisible" title="用户详情" width="600px" v-if="isAdmin">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">{{ detailUser.id }}</el-descriptions-item>
        <el-descriptions-item label="用户名">{{ detailUser.username }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detailUser.email || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ detailUser.phone || '未填写' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="detailUser.role === 'ADMIN' ? 'danger' : 'success'">
            {{ detailUser.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ formatDate(detailUser.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="openEditDialog(detailUser)">编辑</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import usersApi from '../api/users.js'
import UserProfile from './UserProfile.vue'

// 获取当前用户角色
const getCurrentUser = () => {
  const userStr = sessionStorage.getItem('user')
  if (userStr) {
    try {
      return JSON.parse(userStr)
    } catch (e) {
      console.error('解析用户信息失败:', e)
    }
  }
  return null
}

const currentUser = ref(getCurrentUser())
const isAdmin = computed(() => currentUser.value?.role === 'ADMIN')

const users = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const dialogTitle = ref('')
const detailUser = ref({})
const form = ref({ id: null, username: '', password: '', email: '', phone: '', role: 'USER' })

// 获取用户列表（仅管理员调用）
const fetchUsers = async () => {
  if (!isAdmin.value) return

  loading.value = true
  try {
    const res = await usersApi.getAllUsers()
    users.value = res || []
  } catch (err) {
    console.error('获取用户列表失败:', err)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗
const openAddDialog = () => {
  dialogTitle.value = '新增用户'
  form.value = { id: null, username: '', password: '', email: '', phone: '', role: 'USER' }
  dialogVisible.value = true
}

// 打开编辑弹窗
const openEditDialog = (row) => {
  dialogTitle.value = '编辑用户'
  form.value = { ...row }
  dialogVisible.value = true
  detailDialogVisible.value = false
}

// 打开详情弹窗
const openDetailDialog = (row) => {
  detailUser.value = { ...row }
  detailDialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  try {
    if (form.value.id) {
      // 编辑
      await usersApi.updateUser(form.value)
      ElMessage.success('用户更新成功')
    } else {
      // 新增
      await usersApi.createUser(form.value)
      ElMessage.success('用户创建成功')
    }
    dialogVisible.value = false
    fetchUsers() // 刷新表格
  } catch (err) {
    console.error('提交用户表单失败:', err)
    ElMessage.error(err.response?.data?.message || '操作失败')
  }
}

// 删除用户
const deleteUser = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该用户吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await usersApi.deleteUser(id)
    ElMessage.success('删除成功')
    fetchUsers() // 刷新表格
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除用户失败:', err)
      ElMessage.error(err.response?.data?.message || '删除失败')
    }
  }
}

const formatDate = (timestamp) => {
  if (!timestamp) return '未知'
  const date = new Date(timestamp)
  return date.toLocaleString()
}

onMounted(() => {
  if (isAdmin.value) {
    fetchUsers()
  }
})
</script>

<style scoped>
h2 {
  color: #409eff;
  margin-bottom: 24px;
  font-weight: 500;
  font-size: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f0f0;
}

.el-button--primary {
  margin-bottom: 20px;
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  margin-top: 10px;
}

.el-table th {
  background-color: #f8f9fa;
  color: #606266;
  font-weight: 600;
}

.el-table .el-button {
  margin-right: 8px;
  margin-bottom: 4px;
}

.el-table .el-button--danger {
  background-color: #f56c6c;
  border-color: #f56c6c;
}

.el-table .el-button--danger:hover {
  background-color: #e55555;
  border-color: #e55555;
}

.el-table .el-tag--danger {
  background-color: #f56c6c;
  border-color: #f56c6c;
  color: #fff;
  font-weight: 600;
}

.el-table .el-tag--success {
  background-color: #67c23a;
  border-color: #67c23a;
  color: #fff;
  font-weight: 600;
}

.el-dialog {
  border-radius: 12px;
}

.el-form-item {
  margin-bottom: 20px;
}

.el-form-item__label {
  font-weight: 500;
  color: #606266;
}

.el-descriptions {
  margin-top: 10px;
}

.el-descriptions-item__label {
  font-weight: 500;
  color: #606266;
}
</style>