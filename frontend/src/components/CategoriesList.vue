<!-- src/components/CategoriesList.vue -->
<template>

  <h2>分类管理</h2>

  <el-button type="primary" @click="openAddDialog" v-if="isAdmin">新增分类</el-button>

  <el-table :data="categories" style="width:100%" v-loading="loading" empty-text="暂无分类">

    <el-table-column prop="id" label="ID" width="80"/>
    <el-table-column prop="name" label="分类名"/>
    <el-table-column prop="parentId" label="父分类ID"/>

    <el-table-column label="操作" width="180">
      <template #default="scope">

        <el-button size="small" @click="openEditDialog(scope.row)" v-if="isAdmin">编辑</el-button>

        <el-button size="small" type="danger" @click="deleteCategory(scope.row.id)" v-if="isAdmin">
          删除
        </el-button>

      </template>
    </el-table-column>

  </el-table>


  <el-dialog v-model="dialogVisible" :title="dialogTitle">

    <el-form :model="form">

      <el-form-item label="分类名">
        <el-input v-model="form.name"/>
      </el-form-item>

      <el-form-item label="父分类ID">
        <el-input v-model="form.parentId" type="number"/>
      </el-form-item>

    </el-form>

    <template #footer>

      <el-button @click="dialogVisible=false">取消</el-button>

      <el-button type="primary" @click="submitForm">
        提交
      </el-button>

    </template>

  </el-dialog>

</template>

<script setup>

import {ref,onMounted,computed} from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import categoriesApi from '../api/categories'

const categories = ref([])
const loading = ref(false)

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

const dialogVisible = ref(false)
const dialogTitle = ref('')

const form = ref({
  id:null,
  name:'',
  parentId:null
})

const fetchCategories = async()=>{

  loading.value=true

  try{

    const res = await categoriesApi.getAllCategories()
    categories.value=res

  }catch(e){
    console.error(e)
    ElMessage.error('获取分类列表失败')
  }finally{
    loading.value=false
  }

}

const openAddDialog = ()=>{

  dialogTitle.value='新增分类'

  form.value={
    id:null,
    name:'',
    parentId:null
  }

  dialogVisible.value=true

}

const openEditDialog = (row)=>{

  dialogTitle.value='编辑分类'
  form.value={...row}
  dialogVisible.value=true

}

const submitForm = async()=>{

  try{

    if(form.value.id){

      await categoriesApi.updateCategory(form.value)
      ElMessage.success('分类更新成功')

    }else{

      await categoriesApi.createCategory(form.value)
      ElMessage.success('分类添加成功')

    }

    dialogVisible.value=false
    fetchCategories()

  }catch(e){
    console.error(e)
    ElMessage.error('操作失败')
  }

}

const deleteCategory = async(id)=>{
  try {
    await ElMessageBox.confirm('确定删除该分类吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await categoriesApi.deleteCategory(id)
    ElMessage.success('分类删除成功')
    fetchCategories()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(fetchCategories)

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