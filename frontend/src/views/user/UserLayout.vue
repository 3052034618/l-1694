<template>
  <div class="user-layout">
    <el-container>
      <el-aside width="220px" class="sidebar">
        <div class="logo">
          <el-icon size="24"><Promotion /></el-icon>
          <span class="logo-text">用户中心</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#fff"
          text-color="#606266"
          active-text-color="#409eff"
          class="menu"
        >
          <el-menu-item index="/user/orders">
            <el-icon><Document /></el-icon>
            <span>我的订单</span>
          </el-menu-item>
          <el-menu-item index="/user/plans">
            <el-icon><Management /></el-icon>
            <span>我的方案</span>
          </el-menu-item>
          <el-menu-item index="/user/contracts">
            <el-icon><Tickets /></el-icon>
            <span>我的合同</span>
          </el-menu-item>
          <el-menu-item index="/user/complaints">
            <el-icon><ChatDotRound /></el-icon>
            <span>我的投诉</span>
          </el-menu-item>
          <el-menu-item index="/user/messages">
            <el-icon><Bell /></el-icon>
            <span>消息中心</span>
          </el-menu-item>
          <el-menu-item index="/user/profile">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-tooltip content="返回首页" placement="bottom">
              <el-icon class="header-icon" @click="goHome"><HomeFilled /></el-icon>
            </el-tooltip>
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                  {{ userStore.userInfo?.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Promotion,
  Document,
  Management,
  Tickets,
  ChatDotRound,
  Bell,
  User,
  HomeFilled,
  ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => route.meta.title || '用户中心')

const goHome = () => {
  router.push('/home')
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'orders':
      router.push('/user/orders')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await userStore.logout()
        ElMessage.success('退出成功')
        router.push('/home')
      } catch (e) {
        if (e !== 'cancel') {
          console.error(e)
        }
      }
      break
  }
}
</script>

<style lang="scss" scoped>
.user-layout {
  min-height: 100vh;
  background: #f5f7fa;
}

.sidebar {
  background: #fff;
  border-right: 1px solid #e4e7ed;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid #e4e7ed;
  color: #409eff;

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.menu {
  border-right: none;

  :deep(.el-menu-item) {
    height: 50px;
    line-height: 50px;

    &:hover {
      background: #ecf5ff;
    }

    &.is-active {
      background: #ecf5ff;
    }
  }
}

.header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: fixed;
  top: 0;
  right: 0;
  left: 220px;
  z-index: 99;
  height: 60px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-icon {
  font-size: 20px;
  color: #606266;
  cursor: pointer;
  transition: color 0.3s;

  &:hover {
    color: #409eff;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;

  .username {
    font-size: 14px;
    color: #606266;
  }

  .el-icon {
    font-size: 12px;
    color: #909399;
  }
}

.main-content {
  margin-top: 60px;
  margin-left: 220px;
  padding: 24px;
  min-height: calc(100vh - 60px);
}

:deep(.el-container) {
  height: 100%;
}

:deep(.el-header) {
  --el-header-padding: 0;
}

:deep(.el-aside) {
  --el-aside-width: 220px;
}
</style>
