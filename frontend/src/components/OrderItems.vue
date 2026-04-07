
<template>
  <h2>订单详情</h2>

  <el-table :data="items" border v-loading="loading" empty-text="暂无明细">
    <el-table-column prop="id" label="ID"/>
    <el-table-column prop="orderId" label="订单ID"/>
    <el-table-column prop="productId" label="商品ID"/>
    <el-table-column prop="quantity" label="数量"/>
    <el-table-column prop="price" label="价格"/>
  </el-table>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import orderItemsApi from '../api/orderItems'
import { useRoute } from 'vue-router'

const route = useRoute()
const items = ref([])
const loading = ref(false)

const load = async () => {
  loading.value = true
  try {
    const res = await orderItemsApi.getItems(route.query.orderId)
    console.log("后端返回：", res) // 必须保留
    items.value = res || []
  } catch (e) {
    console.error(e)
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>

</style>