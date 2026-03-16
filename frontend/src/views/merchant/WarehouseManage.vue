<template>
  <div class="merchant-warehouse card">
    <div class="header flex-between m-b-24">
      <h3>仓库库存详情</h3>
      <el-button type="primary" :icon="Plus" @click="handleCreate">入库记录</el-button>
    </div>

    <el-table :data="warehouseList" v-loading="loading" stripe>
      <el-table-column prop="productName" label="产品名称" />
      <el-table-column prop="batchNo" label="批次号" width="180" />
      <el-table-column prop="quantity" label="当前库存" width="120" />
      <el-table-column prop="location" label="存放货位" width="150" />
      <el-table-column prop="entryDate" label="入库日期" width="150" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleOutbound(row)">出库处理</el-button>
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 入库弹窗 -->
    <el-dialog v-model="dialogVisible" title="仓储记录维护" width="500px">
      <el-form :model="form" label-width="100px" label-position="top">
        <el-form-item label="产品名称" required><el-input v-model="form.productName" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="批次号"><el-input v-model="form.batchNo" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="库存数量" required><el-input-number v-model="form.quantity" class="w-full" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
            <el-col :span="12"><el-form-item label="货位"><el-input v-model="form.location" /></el-form-item></el-col>
            <el-col :span="12"><el-form-item label="入库时间"><el-date-picker v-model="form.entryDate" type="date" value-format="YYYY-MM-DD" class="w-full" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确认保存</el-button>
      </template>
    </el-dialog>

    <!-- 出库弹窗 -->
    <el-dialog v-model="outDialogVisible" title="出库处理" width="450px">
      <div class="m-b-20">正在处理：<span class="font-700">{{ selectedItem?.productName }}</span> (当前余量: {{ selectedItem?.quantity }})</div>
      <el-form :model="outForm" label-position="top">
        <el-form-item label="出库数量" required><el-input-number v-model="outForm.quantity" :max="selectedItem?.quantity" class="w-full" /></el-form-item>
        <el-form-item label="出库原因"><el-input v-model="outForm.reason" type="textarea" placeholder="填写损耗、样品领取或线上订单发货等原因" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="outDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmOutbound">确认出库</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { warehouseApi } from '@/api'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const warehouseList = ref([])
const dialogVisible = ref(false)
const outDialogVisible = ref(false)
const selectedItem = ref(null)
const form = ref({})
const outForm = ref({ quantity: 1, reason: '线上处理' })

const loadData = async () => {
    loading.value = true
    try {
        const res = await warehouseApi.merchantList({ page: 1, size: 50 })
        warehouseList.value = res.data.records
    } finally { loading.value = false }
}

onMounted(loadData)

const handleCreate = () => { form.value = { quantity: 0, entryDate: new Date().toISOString().split('T')[0] }; dialogVisible.value = true }
const handleEdit = (row) => { form.value = { ...row }; dialogVisible.value = true }
const handleSave = async () => {
    await warehouseApi.merchantSave(form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
}
const handleOutbound = (row) => { selectedItem.value = row; outForm.value = { quantity: 1, reason: '线上处理' }; outDialogVisible.value = true }
const confirmOutbound = async () => {
    await warehouseApi.outbound(selectedItem.value.id, outForm.value)
    ElMessage.success('出库成功')
    outDialogVisible.value = false
    loadData()
}
const handleDelete = (id) => {
    ElMessageBox.confirm('确定删除该仓库记录？').then(async () => {
        await warehouseApi.merchantDelete(id)
        ElMessage.success('已删除')
        loadData()
    })
}
</script>

<style scoped>
.w-full { width: 100%; }
.m-b-24 { margin-bottom: 24px; }
.m-b-20 { margin-bottom: 20px; }
.font-700 { font-weight: 700; }
</style>
