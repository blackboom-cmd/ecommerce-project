<template>
  <h2>购物车</h2>

  <el-table :data="cartList" v-loading="loading" empty-text="购物车为空" class="cart-table">
    <el-table-column prop="id" label="ID"/>
    <el-table-column prop="productId" label="商品ID"/>
    <el-table-column label="商品名称">
      <template #default="scope">
        {{ productInfoMap[scope.row.productId]?.name || `商品${scope.row.productId}` }}
      </template>
    </el-table-column>
    <el-table-column label="单价">
      <template #default="scope">
        ¥{{ productInfoMap[scope.row.productId]?.price?.toFixed(2) || '0.00' }}
      </template>
    </el-table-column>
    <el-table-column prop="quantity" label="数量"/>
    <el-table-column prop="userId" label="用户ID"/>

    <el-table-column label="操作">
      <template #default="scope">
        <el-button size="small" @click="increase(scope.row)">+</el-button>
        <el-button size="small" @click="decrease(scope.row)">-</el-button>
        <el-button type="danger" size="small" @click="remove(scope.row.id)">删除</el-button>
      </template>
    </el-table-column>
  </el-table>

  <p v-if="cartTotal > 0" style="margin-top:12px;">预估合计：¥ {{ cartTotal.toFixed(2) }}</p>

  <el-button type="primary" style="margin-top:12px;" @click="createOrder" :disabled="!cartList.length">
    生成订单
  </el-button>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import cartApi from '../api/cart'
import ordersApi from '../api/orders'
import productsApi from '../api/products'
import { ElMessage, ElMessageBox } from 'element-plus'

const cartList = ref([])
const loading = ref(false)
const productInfoMap = ref({})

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

const cartTotal = computed(() => {
  let sum = 0
  for (const row of cartList.value) {
    const product = productInfoMap.value[row.productId]
    if (product && product.price != null && row.quantity) {
      sum += Number(product.price) * row.quantity
    }
  }
  return sum
})

const loadProductInfo = async (items) => {
  const ids = [...new Set(items.map((i) => i.productId).filter(Boolean))]
  const map = { ...productInfoMap.value }
  for (const id of ids) {
    if (map[id] != null) continue
    try {
      const res = await productsApi.getProductById(id)
      const product = res
      if (product) {
        map[id] = {
          id: product.id,
          name: product.name || `商品${id}`,
          price: product.price != null ? Number(product.price) : 0,
          imageUrl: product.imageUrl
        }
      } else {
        map[id] = { id, name: `商品${id}`, price: 0 }
      }
    } catch {
      map[id] = { id, name: `商品${id}`, price: 0 }
    }
  }
  productInfoMap.value = map
}

const loadCart = async () => {
  const uid = currentUserId()
  if (!uid) {
    ElMessage.warning('请先登录')
    cartList.value = []
    return
  }
  loading.value = true
  try {
    const res = await cartApi.getCart(uid)
    cartList.value = res || []
    await loadProductInfo(cartList.value)
  } catch (e) {
    console.error(e)
    ElMessage.error('获取购物车失败')
  } finally {
    loading.value = false
  }
}

const increase = async (row) => {
  try {
    row.quantity++
    await cartApi.updateCart(row)
    ElMessage.success('数量增加成功')
    await loadCart()
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
    await loadCart() // 重新加载以恢复状态
  }
}

const decrease = async (row) => {
  if (row.quantity > 1) {
    try {
      row.quantity--
      await cartApi.updateCart(row)
      ElMessage.success('数量减少成功')
      await loadCart()
    } catch (e) {
      console.error(e)
      ElMessage.error('操作失败')
      await loadCart()
    }
  } else {
    ElMessage.warning('数量已为最小值')
  }
}

const remove = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该购物车项吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartApi.deleteCart(id)
    ElMessage.success('删除成功')
    await loadCart()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }
}

const createOrder = async () => {
  const uid = currentUserId()
  if (!uid) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await ElMessageBox.confirm('确定生成订单吗？', '确认生成订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await ordersApi.createOrder({
      userId: uid,
      status: 0
    })
    ElMessage.success('订单创建成功！')
    await loadCart()
    window.dispatchEvent(new Event('ecommerce:stock-updated'))
    window.dispatchEvent(new Event('ecommerce:order-created'))
  } catch (e) {
    if (e !== 'cancel') {
      const msg = e.response?.data?.message || e.message || '下单失败'
      ElMessage.error(msg)
    }
  }
}

onMounted(loadCart)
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

.el-table .el-button--danger {
  background-color: #f56c6c;
  border-color: #f56c6c;
}

.el-table .el-button--danger:hover {
  background-color: #e55555;
  border-color: #e55555;
}

.el-button--primary {
  background-color: #409eff;
  border-color: #409eff;
  padding: 12px 28px;
  font-weight: 500;
}

.el-button--primary:hover {
  background-color: #3385ff;
  border-color: #3385ff;
}

.el-button--primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

p[style*="margin-top:12px"] {
  font-size: 18px;
  font-weight: 500;
  color: #f56c6c;
  margin-top: 20px;
  padding: 12px 16px;
  background-color: #fef0f0;
  border-radius: 8px;
  border-left: 4px solid #f56c6c;
}

.cart-table {
  min-width: 800px;
  max-width: 1200px;
  overflow-x: auto;
}
</style>
