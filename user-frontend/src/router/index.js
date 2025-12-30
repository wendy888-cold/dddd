import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/Index.vue'),
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'medicine',
        name: 'Medicine',
        component: () => import('@/views/medicine/List.vue'),
        meta: { title: '药品查询' }
      },
      {
        path: 'medicine/:id',
        name: 'MedicineDetail',
        component: () => import('@/views/medicine/Detail.vue'),
        meta: { title: '药品详情' }
      },
      {
        path: 'prescription',
        name: 'Prescription',
        component: () => import('@/views/prescription/List.vue'),
        meta: { title: '我的处方' }
      },
      {
        path: 'prescription/:id',
        name: 'PrescriptionDetail',
        component: () => import('@/views/prescription/Detail.vue'),
        meta: { title: '处方详情' }
      },
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/List.vue'),
        meta: { title: '我的订单' }
      },
      {
        path: 'order/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/Detail.vue'),
        meta: { title: '订单详情' }
      },
      {
        path: 'trace',
        name: 'Trace',
        component: () => import('@/views/trace/Index.vue'),
        meta: { title: '药品溯源' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人信息' }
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
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/')
  } else {
    next()
  }
})

export default router

