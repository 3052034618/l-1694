import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页', requiresAuth: false }
  },
  {
    path: '/itinerary',
    name: 'Itinerary',
    component: () => import('@/views/Itinerary.vue'),
    meta: { title: '行程规划', requiresAuth: false }
  },
  {
    path: '/itinerary/:id',
    name: 'ItineraryDetail',
    component: () => import('@/views/ItineraryDetail.vue'),
    meta: { title: '行程详情', requiresAuth: true }
  },
  {
    path: '/scenic-spots',
    name: 'ScenicSpots',
    component: () => import('@/views/ScenicSpots.vue'),
    meta: { title: '景点推荐', requiresAuth: false }
  },
  {
    path: '/hotels',
    name: 'Hotels',
    component: () => import('@/views/Hotels.vue'),
    meta: { title: '酒店预订', requiresAuth: false }
  },
  {
    path: '/guides',
    name: 'Guides',
    component: () => import('@/views/Guides.vue'),
    meta: { title: '导游服务', requiresAuth: false }
  },
  {
    path: '/user',
    name: 'UserLayout',
    component: () => import('@/views/user/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/user/orders'
      },
      {
        path: 'orders',
        name: 'UserOrders',
        component: () => import('@/views/user/Orders.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: 'plans',
        name: 'UserPlans',
        component: () => import('@/views/user/Plans.vue'),
        meta: { title: '我的方案', requiresAuth: true }
      },
      {
        path: 'contracts',
        name: 'UserContracts',
        component: () => import('@/views/user/Contracts.vue'),
        meta: { title: '我的合同', requiresAuth: true }
      },
      {
        path: 'complaints',
        name: 'UserComplaints',
        component: () => import('@/views/user/Complaints.vue'),
        meta: { title: '我的投诉', requiresAuth: true }
      },
      {
        path: 'messages',
        name: 'UserMessages',
        component: () => import('@/views/user/Messages.vue'),
        meta: { title: '消息中心', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  },
  {
    path: '/agency',
    name: 'AgencyLayout',
    component: () => import('@/views/agency/AgencyLayout.vue'),
    meta: { requiresAuth: true, role: 'AGENCY' },
    children: [
      {
        path: '',
        redirect: '/agency/orders'
      },
      {
        path: 'orders',
        name: 'AgencyOrders',
        component: () => import('@/views/agency/Orders.vue'),
        meta: { title: '订单管理', requiresAuth: true }
      },
      {
        path: 'contracts',
        name: 'AgencyContracts',
        component: () => import('@/views/agency/Contracts.vue'),
        meta: { title: '合同管理', requiresAuth: true }
      },
      {
        path: 'complaints',
        name: 'AgencyComplaints',
        component: () => import('@/views/agency/Complaints.vue'),
        meta: { title: '投诉处理', requiresAuth: true }
      },
      {
        path: 'guides',
        name: 'AgencyGuides',
        component: () => import('@/views/agency/Guides.vue'),
        meta: { title: '导游管理', requiresAuth: true }
      }
    ]
  },
  {
    path: '/guide',
    name: 'GuideLayout',
    component: () => import('@/views/guide/GuideLayout.vue'),
    meta: { requiresAuth: true, role: 'GUIDE' },
    children: [
      {
        path: '',
        redirect: '/guide/tasks'
      },
      {
        path: 'tasks',
        name: 'GuideTasks',
        component: () => import('@/views/guide/Tasks.vue'),
        meta: { title: '带团任务', requiresAuth: true }
      },
      {
        path: 'tasks/:id',
        name: 'GuideTaskDetail',
        component: () => import('@/views/guide/TaskDetail.vue'),
        meta: { title: '任务详情', requiresAuth: true }
      },
      {
        path: 'ratings',
        name: 'GuideRatings',
        component: () => import('@/views/guide/Ratings.vue'),
        meta: { title: '我的评价', requiresAuth: true }
      }
    ]
  },
  {
    path: '/finance',
    name: 'FinanceLayout',
    component: () => import('@/views/finance/FinanceLayout.vue'),
    meta: { requiresAuth: true, role: 'FINANCE' },
    children: [
      {
        path: '',
        redirect: '/finance/dashboard'
      },
      {
        path: 'dashboard',
        name: 'FinanceDashboard',
        component: () => import('@/views/finance/Dashboard.vue'),
        meta: { title: '财务概览', requiresAuth: true }
      },
      {
        path: 'monthly-report',
        name: 'FinanceMonthlyReport',
        component: () => import('@/views/finance/MonthlyReport.vue'),
        meta: { title: '月度报表', requiresAuth: true }
      },
      {
        path: 'agency-ranking',
        name: 'FinanceAgencyRanking',
        component: () => import('@/views/finance/AgencyRanking.vue'),
        meta: { title: '旅行社排行', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('userRole')

  if (to.meta.title) {
    document.title = to.meta.title + ' - 智游天下'
  }

  if (to.meta.requiresAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.meta.role && userRole !== to.meta.role) {
    next({ path: '/home' })
  } else {
    next()
  }
})

export default router
