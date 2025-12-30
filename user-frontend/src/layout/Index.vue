<template>
  <div class="layout-container">
    <!-- 顶部标题栏 -->
    <div class="top-header">
      <div class="header-content">
        <h1 class="system-title">基于SpringBoot的智慧药店药品信息管理系统</h1>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userStore.userName || '未登录' }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <!-- 导航栏 -->
    <div class="nav-bar">
      <div class="nav-content">
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          class="nav-menu"
        >
          <el-menu-item index="/home">
            <span>系统首页</span>
          </el-menu-item>
          <el-menu-item index="/medicine">
            <span>药品信息</span>
          </el-menu-item>
          <el-menu-item index="/prescription">
            <span>我的处方</span>
          </el-menu-item>
          <el-menu-item index="/order">
            <span>我的订单</span>
          </el-menu-item>
          <el-menu-item index="/trace">
            <span>药品溯源</span>
          </el-menu-item>
        </el-menu>
      </div>
    </div>

    <!-- 面包屑导航 -->
    <div class="breadcrumb-bar" v-if="showBreadcrumb">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="breadcrumbText">{{ breadcrumbText }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <router-view />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/medicine')) return '/medicine'
  if (path.startsWith('/prescription')) return '/prescription'
  if (path.startsWith('/order')) return '/order'
  if (path.startsWith('/trace')) return '/trace'
  return path
})

const showBreadcrumb = computed(() => {
  return route.path !== '/home'
})

const breadcrumbText = computed(() => {
  const path = route.path
  if (path.startsWith('/medicine')) {
    return path.includes('/detail') || path.match(/\/medicine\/\d+/) ? '药品信息 > 详情' : '药品信息'
  }
  if (path.startsWith('/prescription')) {
    return path.includes('/detail') || path.match(/\/prescription\/\d+/) ? '我的处方 > 详情' : '我的处方'
  }
  if (path.startsWith('/order')) {
    return path.includes('/detail') || path.match(/\/order\/\d+/) ? '我的订单 > 详情' : '我的订单'
  }
  if (path.startsWith('/trace')) return '药品溯源'
  if (path.startsWith('/profile')) return '个人信息'
  return ''
})

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await userStore.logout()
    } catch (error) {
      // 用户取消
    }
  }
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.top-header {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
  padding: 15px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.system-title {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
  color: white;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: white;
  font-size: 14px;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.1);
}

.user-info .el-icon {
  margin-right: 5px;
}

.nav-bar {
  background: #66b1ff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.nav-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
}

.nav-menu {
  background: transparent;
  border-bottom: none;
}

.nav-menu :deep(.el-menu-item) {
  color: rgba(255, 255, 255, 0.9);
  border-bottom: 3px solid transparent;
  padding: 0 30px;
  height: 50px;
  line-height: 50px;
}

.nav-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.1);
  color: white;
}

.nav-menu :deep(.el-menu-item.is-active) {
  background: #409eff;
  color: white;
  border-bottom-color: white;
}

.breadcrumb-bar {
  background: white;
  padding: 15px 0;
  border-bottom: 1px solid #e6e6e6;
}

.breadcrumb-bar :deep(.el-breadcrumb) {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
  min-height: calc(100vh - 180px);
}
</style>

