import { createRouter, createWebHashHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    redirect: '/admin/dashboard'
  },
  // 管理员路由
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { role: 'admin' },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '首页概览' }
      },
      {
        path: 'approval',
        name: 'AdminApproval',
        component: () => import('@/views/admin/Approval.vue'),
        meta: { title: '审批管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'expenses',
        name: 'AdminExpenses',
        component: () => import('@/views/admin/ExpenseManagement.vue'),
        meta: { title: '支出管理' }
      },
      {
        path: 'incomes',
        name: 'AdminIncomes',
        component: () => import('@/views/admin/IncomeManagement.vue'),
        meta: { title: '收入管理' }
      }
    ]
  },
  // 普通用户路由
  {
    path: '/user',
    component: () => import('@/views/user/UserLayout.vue'),
    meta: { role: 'user' },
    children: [
      {
        path: 'dashboard',
        name: 'UserDashboard',
        component: () => import('@/views/user/Dashboard.vue'),
        meta: { title: '我的首页' }
      },
      {
        path: 'expenses',
        name: 'UserExpenses',
        component: () => import('@/views/user/Expense.vue'),
        meta: { title: '我的支出' }
      },
      {
        path: 'incomes',
        name: 'UserIncomes',
        component: () => import('@/views/user/Income.vue'),
        meta: { title: '我的收入' }
      },
      {
        path: 'charts',
        name: 'UserCharts',
        component: () => import('@/views/user/Charts.vue'),
        meta: { title: '收支图表' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  if (to.path !== '/login' && !token) {
    next('/login')
    return
  }

  if (to.path === '/login' && token) {
    if (userInfo.role === 'admin') {
      next('/admin/dashboard')
    } else {
      next('/user/dashboard')
    }
    return
  }

  // 路由角色校验
  if (to.meta.role && token) {
    const routeRole = to.meta.role as string
    if (userInfo.role !== routeRole) {
      if (userInfo.role === 'admin') {
        next('/admin/dashboard')
      } else {
        next('/user/dashboard')
      }
      return
    }
  }

  next()
})

export default router