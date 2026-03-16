<template>
  <div class="admin-users card">
    <div class="header flex-between m-b-24">
      <h3>平台用户管理</h3>
      <div class="flex-center gap-12">
          <el-radio-group v-model="status" @change="loadUsers" class="m-r-12">
              <el-radio-button :value="''">全部</el-radio-button>
              <el-radio-button :value="1">正常</el-radio-button>
              <el-radio-button :value="2">待审核</el-radio-button>
              <el-radio-button :value="0">封禁</el-radio-button>
          </el-radio-group>
          <el-input v-model="keyword" placeholder="搜用户名/手机号..." class="w-300">
              <template #append><el-button :icon="Search" @click="loadUsers" /></template>
          </el-input>
          <el-button plain :icon="Refresh" @click="loadUsers" />
      </div>
    </div>

    <el-table :data="users" v-loading="loading" stripe border>
      <el-table-column prop="id" label="UID" width="80" align="center" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="nickname" label="昵称" width="150" />
      <el-table-column prop="phone" label="手机号码" width="150" />
      <el-table-column prop="email" label="电子邮箱" min-width="200" />
      <el-table-column prop="status" label="帐号状态" width="120">
        <template #default="{row}">
          <el-tag :type="row.status === 1 ? 'success' : (row.status === 2 ? 'warning' : 'danger')">
            {{ row.status === 1 ? '正常' : (row.status === 2 ? '待审核' : '已封禁') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="注册时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{row}">
          <template v-if="row.status === 2">
            <el-button link type="success" @click="handleToggleStatus(row, 1)">通过</el-button>
            <el-button link type="danger" @click="handleToggleStatus(row, 0)">拒绝</el-button>
          </template>
          <template v-else>
            <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '解封' }}
            </el-button>
          </template>
          <el-button link type="primary">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="m-t-24 flex-end">
        <el-pagination background layout="prev, pager, next" :total="total" @current-change="p => {page=p; loadUsers()}" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { adminApi as userApi } from '@/api'
import { Search, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const users = ref([])
const total = ref(0)
const page = ref(1)
const status = ref('')
const keyword = ref('')

const loadUsers = async () => {
    loading.value = true
    try {
        const res = await userApi.adminListUsers({ page: page.value, size: 10, keyword: keyword.value, status: status.value })
        users.value = res.data.records
        total.value = res.data.total
    } finally { loading.value = false }
}

onMounted(loadUsers)

const handleToggleStatus = (row, targetStatus) => {
    const statusVal = targetStatus !== undefined ? targetStatus : (row.status === 1 ? 0 : 1)
    const action = statusVal === 1 ? '启用/通过' : '封禁/拒绝'
    ElMessageBox.confirm(`确定要${action}该用户帐号吗？`).then(async () => {
        await userApi.adminUpdateUser(row.id, { status: statusVal })
        ElMessage.success('操作成功')
        loadUsers()
    })
}
</script>

<style scoped>
.w-300 { width: 300px; }
.m-b-24 { margin-bottom: 24px; }
.m-t-24 { margin-top: 24px; }
.flex-end { display: flex; justify-content: flex-end; }
.m-r-12 { margin-right: 12px; }
</style>
