<template>
  <div id="app-container">
    <router-view v-if="!showLayout" />
    <el-container v-else class="layout-container">
      <el-aside width="220px" class="sidebar">
        <div class="sidebar-title">财务管理后台</div>
        <el-menu
          :default-active="activeMenu"
          background-color="#1d1e2c"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          router
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><DataBoard /></el-icon><span>首页概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/approval">
            <el-icon><Select /></el-icon><span>审批管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon><span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/expenses">
            <el-icon><Coin /></el-icon><span>支出管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/incomes">
            <el-icon><Money /></el-icon><span>收入管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="header">
          <span class="header-title">{{ currentTitle }}</span>
          <div class="header-right">
            <span class="user-info">{{ userInfo?.realName || userInfo?.username }}</span>
            <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
          </div>
        </el-header>
        <el-main class="main">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { DataBoard, User, Coin, Money, Select } from '@element-plus/icons-vue'
import { logout } from '@/api/user'

const router = useRouter()
const route = useRoute()

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

const showLayout = computed(() => route.path !== '/login')

const activeMenu = computed(() => route.path)

const currentTitle = computed(() => {
  const map: Record<string, string> = {
    '/admin/dashboard': '首页概览',
    '/admin/approval': '审批管理',
    '/admin/users': '用户管理',
    '/admin/expenses': '支出管理',
    '/admin/incomes': '收入管理'
  }
  return map[route.path] || '财务管理后台'
})

async function handleLogout() {
  try {
    await logout()
  } catch {}
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  router.push('/login')
}
</script>

<style>
html, body, #app, #app-container { height: 100%; margin: 0; padding: 0; font-family: "Microsoft YaHei", sans-serif; }
.layout-container { height: 100%; }
.sidebar { background-color: #1d1e2c; overflow-y: auto; }
.sidebar-title { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 18px; font-weight: bold; letter-spacing: 2px; border-bottom: 1px solid #2d2f40; }
.el-menu { border-right: none !important; }
.header { background: #fff; border-bottom: 1px solid #e4e7ed; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; }
.header-title { font-size: 16px; font-weight: 600; color: #303133; }
.header-right { display: flex; align-items: center; gap: 12px; }
.user-info { color: #606266; font-size: 14px; }
.main { background-color: #f0f2f5; min-height: calc(100vh - 60px); }
</style>