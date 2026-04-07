<!-- src/components/ProductsList.vue -->
<template>
  <h2>商品管理</h2>

  <el-input
      v-model="searchName"
      placeholder="请输入商品名"
      style="width: 200px; margin-right: 10px;"
  />

  <el-select v-model="selectedCategoryId" placeholder="全部分类" clearable style="width: 150px; margin-right: 10px;">
    <el-option label="全部分类" value="" />
    <el-option
        v-for="item in categories"
        :key="item.id"
        :label="item.name"
        :value="item.id"
    />
  </el-select>

  <el-input
      v-model="minPrice"
      placeholder="最低价"
      style="width: 100px; margin-right: 10px;"
      type="number"
      min="0"
  />

  <el-input
      v-model="maxPrice"
      placeholder="最高价"
      style="width: 100px; margin-right: 10px;"
      type="number"
      min="0"
  />

  <el-button type="primary" @click="handleSearch">搜索</el-button>

  <el-button type="primary" @click="openAddDialog" v-if="isAdmin">新增商品</el-button>

  <el-table :data="products" style="width: 100%" v-loading="loading" empty-text="暂无商品">
    <el-table-column prop="id" label="ID" width="80"/>
    <el-table-column prop="name" label="商品名"/>
    <el-table-column prop="description" label="商品描述"/>
    <el-table-column prop="price" label="价格"/>
    <el-table-column prop="stock" label="库存"/>
    <el-table-column label="分类">
      <template #default="scope">
        {{ getCategoryName(scope.row.categoryId) }}
      </template>
    </el-table-column>
    <el-table-column label="操作" width="180">
      <template #default="scope">
        <el-button size="small" @click="openEditDialog(scope.row)" v-if="isAdmin">编辑</el-button>
        <el-button size="small" type="danger" @click="deleteProduct(scope.row.id)" v-if="isAdmin">删除</el-button>

        <el-button type="success" size="small" @click="addToCart(scope.row.id)">
          加入购物车
        </el-button>

      </template>
    </el-table-column>
  </el-table>

  <el-dialog v-model="dialogVisible" :title="dialogTitle">
    <el-form :model="form">

      <el-form-item label="商品名">
        <el-input v-model="form.name"/>
      </el-form-item>

      <el-form-item label="价格">
        <el-input v-model="form.price" type="number"/>
      </el-form-item>

      <el-form-item label="库存">
        <el-input v-model="form.stock" type="number"/>
      </el-form-item>

      <el-form-item label="商品分类">

        <el-select v-model="form.categoryId" placeholder="请选择分类">

          <el-option
              v-for="item in categories"
              :key="item.id"
              :label="item.name"
              :value="item.id"
          />

        </el-select>

      </el-form-item>

    </el-form>

    <template #footer>
      <el-button @click="dialogVisible=false">取消</el-button>
      <el-button type="primary" @click="submitForm">提交</el-button>
    </template>
  </el-dialog>

  <el-pagination
      :current-page="page"
      :page-size="size"
      :total="total"
      layout="prev, pager, next"
      background
      @current-change="handlePageChange"
  />

</template>

<script setup>

import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import productsApi from '../api/products'
import categoriesApi from '../api/categories'
import cartApi from '../api/cart'

const products = ref([])
const categories = ref([])
const loading = ref(false)

const page = ref(1)
const size = ref(5)
const total = ref(0)

const searchName = ref('')
const selectedCategoryId = ref('')
const minPrice = ref('')
const maxPrice = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('')
const form = ref({
  id:null,
  name:'',
  price:0,
  stock:0,
  categoryId:null
})

const getCategoryName = (categoryId)=>{

  const category = categories.value.find(
      item => item.id === categoryId
  )

  return category ? category.name : '未知分类'

}

const fetchProducts = async ()=>{

  loading.value = true

  // 构建查询参数，只包含后端支持的参数
  const params = {
    page: page.value,
    size: size.value
  }
  const name = searchName.value.trim()
  if (name) {
    params.name = name
  }
  // 注意：后端目前不支持 categoryId, minPrice, maxPrice 参数
  // 因此不传递这些过滤条件，以免影响分页结果

  try{
    const res = await productsApi.page(params)
    console.log('分页响应数据:', res) // 调试用

    // 处理两种可能的响应结构：
    // 1. 直接返回 Map {data: [...], total: N}（page 接口可能未包装 Result）
    // 2. 返回 Result {code:200, data: {data: [...], total: N}, message: 'success'}
    if (res && typeof res === 'object') {
      if (Array.isArray(res.data)) {
        // 情况1: res.data 是数组，res.total 是总数
        products.value = res.data
        total.value = res.total || 0
      } else if (res.data && Array.isArray(res.data.data)) {
        // 情况2: res.data 是对象，包含 data 和 total
        products.value = res.data.data
        total.value = res.data.total || 0
      } else if (Array.isArray(res)) {
        // 情况3: 直接返回数组（无分页信息）
        products.value = res
        total.value = res.length
      } else {
        console.error('未知的响应结构:', res)
        ElMessage.error('数据格式错误')
      }
    } else {
      console.error('无效的响应:', res)
      ElMessage.error('获取商品列表失败')
    }
  }catch(e){
    console.error(e)
    ElMessage.error('获取商品列表失败')
  }finally{
    loading.value = false
  }

  try{
    const catRes = await categoriesApi.getAllCategories()
    console.log('分类响应数据:', catRes) // 调试用

    // 处理分类响应数据：可能直接返回数组，也可能是 Result 包装
    if (Array.isArray(catRes)) {
      categories.value = catRes
    } else if (catRes && Array.isArray(catRes.data)) {
      categories.value = catRes.data
    } else if (catRes && catRes.data && Array.isArray(catRes.data)) {
      categories.value = catRes.data
    } else {
      console.error('未知的分类响应结构:', catRes)
      categories.value = []
    }
  }catch(e){
    console.error(e)
    ElMessage.error('获取分类列表失败')
  }

}

const openAddDialog = ()=>{

  dialogTitle.value = '新增商品'

  form.value={
    id:null,
    name:'',
    price:0,
    stock:0,
    categoryId:null
  }

  dialogVisible.value = true

}

const openEditDialog = (row)=>{

  dialogTitle.value='编辑商品'
  form.value={...row}
  dialogVisible.value=true

}

const submitForm = async ()=>{

  try{

    if(form.value.id){

      await productsApi.updateProduct(form.value)
      ElMessage.success('商品更新成功')

    }else{

      await productsApi.createProduct(form.value)
      ElMessage.success('商品添加成功')

    }

    dialogVisible.value=false
    fetchProducts()

  }catch(e){
    console.error(e)
    ElMessage.error('操作失败')
  }

}

const deleteProduct = async(id)=>{
  try {
    await ElMessageBox.confirm('确定删除该商品吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await productsApi.deleteProduct(id)
    ElMessage.success('商品删除成功')
    fetchProducts()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }
}

const handleSearch = () => {
  page.value = 1   // 回到第一页
  fetchProducts()
}

const handlePageChange = (newPage) => {
  page.value = newPage
  fetchProducts()
}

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

const addToCart = async (productId) => {
  const uid = currentUserId()
  if (!uid) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await cartApi.addCart({
      productId: productId,
      quantity: 1,
      userId: uid
    })
    ElMessage.success('加入购物车成功')
  } catch (e) {
    const msg = e.response?.data?.message || e.message || '加入失败'
    ElMessage.error(msg)
  }
}

const onStockUpdated = () => {
  fetchProducts()
}

onMounted(() => {
  fetchProducts()
  window.addEventListener('ecommerce:stock-updated', onStockUpdated)
})

onUnmounted(() => {
  window.removeEventListener('ecommerce:stock-updated', onStockUpdated)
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

/* 搜索区域样式 */
.el-input,
.el-select,
.el-button {
  margin-bottom: 16px;
}

.el-input[placeholder="最低价"],
.el-input[placeholder="最高价"] {
  width: 120px;
}

.el-button--primary {
  margin-right: 8px;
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

.el-table .el-button--success {
  background-color: #67c23a;
  border-color: #67c23a;
}

.el-table .el-button--success:hover {
  background-color: #5daf34;
  border-color: #5daf34;
}

.el-pagination {
  margin-top: 28px;
  justify-content: center;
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

</style>