<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  DataAnalysis,
  List,
  SwitchButton,
  User as UserIcon
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const pageTitle = computed(() => String(route.meta.title || '管理后台'))
const roleLabel = computed(() => (auth.user?.role === 'ADMIN' ? '管理员' : '普通用户'))

async function logout() {
  try {
    await ElMessageBox.confirm('确定退出当前账号吗？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
    auth.logout()
    await router.replace('/login')
  } catch {
    // 用户取消
  }
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <div class="logo-mark">FS</div>
        <div>
          <div class="logo-title">全栈后台</div>
          <div class="logo-subtitle">Fullstack Admin</div>
        </div>
      </div>

      <el-menu
        :default-active="route.path"
        router
        background-color="#111827"
        text-color="#9ca3af"
        active-text-color="#ffffff"
        class="sidebar-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item v-if="auth.isAdmin" index="/users">
          <el-icon><UserIcon /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <div class="tech-stack">Spring Boot · Vue 3</div>
        <div class="tech-stack">MySQL · Redis · JWT</div>
      </div>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar-title">{{ pageTitle }}</div>
        <div class="topbar-user">
          <div class="user-meta">
            <div class="user-name">{{ auth.user?.nickname || auth.user?.username }}</div>
            <div class="user-role">{{ roleLabel }}</div>
          </div>
          <el-button text :icon="SwitchButton" class="logout-btn" @click="logout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  min-height: 100vh;
}

.sidebar {
  display: flex;
  flex-direction: column;
  background: #111827;
  color: #e5e7eb;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 70px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-mark {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  background: linear-gradient(135deg, #3b82f6, #22c55e);
  color: #ffffff;
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.logo-title {
  font-size: 15px;
  font-weight: 600;
  color: #ffffff;
}

.logo-subtitle {
  margin-top: 2px;
  font-size: 11px;
  color: #6b7280;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  padding-top: 12px;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 48px;
  margin: 4px 10px;
  border-radius: 8px;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #2563eb, #1d4ed8);
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(59, 130, 246, 0.15);
}

.sidebar-footer {
  padding: 18px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  font-size: 11px;
  color: #6b7280;
  line-height: 1.8;
}

.topbar {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
}

.topbar-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.topbar-user {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-meta {
  text-align: right;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
  color: #111827;
}

.user-role {
  margin-top: 2px;
  font-size: 11px;
  color: #6b7280;
}

.logout-btn {
  color: #4b5563;
}

.main-content {
  padding: 24px 28px 36px;
  background: #f3f5f9;
}
</style>
