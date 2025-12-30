<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
        </div>
      </template>

      <div v-if="userStore.userInfo" class="profile-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">
            {{ userStore.userInfo.username }}
          </el-descriptions-item>
          <el-descriptions-item label="真实姓名">
            {{ userStore.userInfo.realName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ userStore.userInfo.phone || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            {{ userStore.userInfo.email || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            {{ getRoleName(userStore.userInfo.roleId) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag v-if="userStore.userInfo.status === 1" type="success">正常</el-tag>
            <el-tag v-else type="danger">禁用</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">
            {{ formatDate(userStore.userInfo.createTime) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const userStore = useUserStore()

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getRoleName = (roleId) => {
  const roleMap = {
    1: '超级管理员',
    2: '药师',
    3: '仓库管理员',
    4: '患者/客户'
  }
  return roleMap[roleId] || '未知'
}
</script>

<style scoped>
.profile-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.profile-content {
  padding: 20px 0;
}
</style>

