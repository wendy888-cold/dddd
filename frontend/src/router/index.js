import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/Index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'system/user',
        name: 'User',
        component: () => import('@/views/system/User.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'system/loginLog',
        name: 'LoginLog',
        component: () => import('@/views/system/LoginLog.vue'),
        meta: { title: '登录日志', icon: 'Document' }
      },
      {
        path: 'medicine/list',
        name: 'MedicineList',
        component: () => import('@/views/medicine/List.vue'),
        meta: { title: '药品列表', icon: 'Box' }
      },
      {
        path: 'purchase/order',
        name: 'PurchaseOrder',
        component: () => import('@/views/purchase/Order.vue'),
        meta: { title: '采购单', icon: 'ShoppingCart' }
      },
      {
        path: 'stock/query',
        name: 'StockQuery',
        component: () => import('@/views/stock/Query.vue'),
        meta: { title: '库存查询', icon: 'Search' }
      },
      {
        path: 'stock/expiry',
        name: 'StockExpiry',
        component: () => import('@/views/stock/Expiry.vue'),
        meta: { title: '临期预警', icon: 'Warning' }
      },
      {
        path: 'sale/order',
        name: 'SaleOrder',
        component: () => import('@/views/sale/Order.vue'),
        meta: { title: '销售单', icon: 'ShoppingBag' }
      },
      {
        path: 'prescription/list',
        name: 'PrescriptionList',
        component: () => import('@/views/prescription/List.vue'),
        meta: { title: '处方管理', icon: 'Document' }
      },
      {
        path: 'customer/list',
        name: 'CustomerList',
        component: () => import('@/views/customer/List.vue'),
        meta: { title: '客户管理', icon: 'UserFilled' }
      },
      {
        path: 'medicine/trace',
        name: 'MedicineTrace',
        component: () => import('@/views/medicine/Trace.vue'),
        meta: { title: '药品溯源', icon: 'Search' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.path === '/login') {
    next()
  } else {
    if (userStore.token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router


