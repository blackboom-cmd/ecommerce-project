<template>
  <h2>订单列表</h2>

  <el-table :data="orders" v-loading="loading" empty-text="暂无数据">
    <el-table-column prop="id" label="订单ID"/>
    <el-table-column prop="totalPrice" label="总价">
      <template #default="scope">
        ¥{{ scope.row.totalPrice?.toFixed(2) || '0.00' }}
      </template>
    </el-table-column>
    <el-table-column prop="status" label="状态">
      <template #default="scope">
        <el-tag :type="getStatusTagType(scope.row.status)">
          {{ formatStatus(scope.row.status) }}
        </el-tag>
      </template>
    </el-table-column>
    <el-table-column prop="createTime" label="创建时间"/>

    <el-table-column label="操作" width="400">
      <template #default="scope">
        <el-button @click="showDetail(scope.row.id)">详情</el-button>
        <el-button
          type="success"
          size="small"
          @click="payOrder(scope.row.id)"
          :disabled="scope.row.status != 0"
          v-if="scope.row.status == 0"
        >
          支付
        </el-button>
        <el-button
          type="warning"
          size="small"
          @click="cancelOrder(scope.row.id)"
          :disabled="scope.row.status != 0"
          v-if="scope.row.status == 0"
        >
          取消
        </el-button>
        <el-button
          type="primary"
          size="small"
          @click="shipOrder(scope.row.id)"
          :disabled="scope.row.status != 1"
          v-if="scope.row.status == 1 && isAdmin"
        >
          发货
        </el-button>
        <el-button
          type="info"
          size="small"
          @click="completeOrder(scope.row.id)"
          :disabled="scope.row.status != 2"
          v-if="scope.row.status == 2 && isAdmin"
        >
          完成
        </el-button>
      </template>
    </el-table-column>
  </el-table>

  <el-dialog v-model="dialogVisible" title="订单详情" width="60%">

    <el-table :data="items" border empty-text="暂无明细">
      <el-table-column prop="id" label="ID"/>
      <el-table-column prop="orderId" label="订单ID"/>
      <el-table-column prop="productId" label="商品ID"/>
      <el-table-column prop="quantity" label="数量"/>
      <el-table-column prop="price" label="单价"/>
    </el-table>

  </el-dialog>

</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import ordersApi from '../api/orders'
import orderItemsApi from '../api/orderItems'
import { ElMessage, ElMessageBox } from 'element-plus'

const orders = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const items = ref([])

const currentUserId = () => {
  const raw = sessionStorage.getItem('user')
  if (!raw) return null
  try {
    const user = JSON.parse(raw)
    // 兼容 userId 和 id 字段
    return user.id || user.userId
  } catch {
    return null
  }
}

const isAdmin = computed(() => {
  const raw = sessionStorage.getItem('user')
  if (!raw) return false
  try {
    const user = JSON.parse(raw)
    return user.role === 'ADMIN'
  } catch {
    return false
  }
})

const loadOrders = async () => {
  const uid = currentUserId()
  if (!uid) {
    ElMessage.warning('请先登录')
    return
  }
  loading.value = true
  try {
    const res = await ordersApi.getOrders(uid)
    orders.value = res || []
    console.log('订单列表数据:', orders.value)
  } catch (e) {
    console.error(e)
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const showDetail = async (orderId) => {
  console.log('showDetail orderId:', orderId)
  try {
    if (orderId == null || orderId === '' || isNaN(orderId)) {
      ElMessage.error('订单ID无效')
      return
    }
    const res = await orderItemsApi.getItems(orderId)
    items.value = res || []
    dialogVisible.value = true
  } catch (e) {
    console.error(e)
    ElMessage.error('获取订单详情失败')
  }
}

const formatStatus = (status) => {
  if (status === undefined || status === null) return '未知'
  const statusNum = Number(status)
  if (isNaN(statusNum)) return `未知(${status})`
  switch (statusNum) {
    case 0: return '待支付'
    case 1: return '已支付'
    case 2: return '已发货'
    case 3: return '已完成'
    case 4: return '已取消'
    default: return `未知(${status})`
  }
}

const getStatusTagType = (status) => {
  const statusNum = Number(status)
  if (isNaN(statusNum)) return ''
  switch (statusNum) {
    case 0: return 'warning'   // 待支付
    case 1: return 'success'   // 已支付
    case 2: return 'primary'   // 已发货
    case 3: return 'info'      // 已完成
    case 4: return 'danger'    // 已取消
    default: return ''
  }
}

const payOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定支付该订单吗？', '确认支付', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await ordersApi.payOrder(id)
    ElMessage.success('支付成功')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || '支付失败'
      ElMessage.error(msg)
    }
  }
}

const cancelOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？', '确认取消', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await ordersApi.cancelOrder(id)
    ElMessage.success('取消成功')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || '取消失败'
      ElMessage.error(msg)
    }
  }
}

const shipOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定发货该订单吗？', '确认发货', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await ordersApi.shipOrder(id)
    ElMessage.success('发货成功')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || '发货失败'
      ElMessage.error(msg)
    }
  }
}

const completeOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定完成该订单吗？', '确认完成', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await ordersApi.completeOrder(id)
    ElMessage.success('订单完成')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || '操作失败'
      ElMessage.error(msg)
    }
  }
}

const onOrderCreated = () => {
  loadOrders()
}

onMounted(() => {
  loadOrders()
  window.addEventListener('ecommerce:order-created', onOrderCreated)
})

onUnmounted(() => {
  window.removeEventListener('ecommerce:order-created', onOrderCreated)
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

.el-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  margin-top: 20px;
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

.el-table .el-button--success {
  background-color: #67c23a;
  border-color: #67c23a;
}

.el-table .el-button--success:hover {
  background-color: #5daf34;
  border-color: #5daf34;
}

.el-table .el-button--warning {
  background-color: #e6a23c;
  border-color: #e6a23c;
}

.el-table .el-button--warning:hover {
  background-color: #d1932e;
  border-color: #d1932e;
}

.el-table .el-button--primary {
  background-color: #409eff;
  border-color: #409eff;
}

.el-table .el-button--primary:hover {
  background-color: #3385ff;
  border-color: #3385ff;
}

.el-table .el-button--info {
  background-color: #909399;
  border-color: #909399;
}

.el-table .el-button--info:hover {
  background-color: #82848a;
  border-color: #82848a;
}

.el-table .el-tag {
  font-weight: 500;
  padding: 4px 10px;
  border-radius: 12px;
}

.el-dialog {
  border-radius: 12px;
}

.el-dialog .el-table {
  box-shadow: none;
  border: 1px solid #dcdfe6;
}
</style>
