import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    { path: '/', name: 'home', component: () => import('@/views/HomeView.vue') },
    { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue'), meta: { guestOnly: true } },
    { path: '/register', name: 'register', component: () => import('@/views/RegisterView.vue'), meta: { guestOnly: true } },
    { path: '/publish', name: 'publish', component: () => import('@/views/PublishView.vue'), meta: { requiresAuth: true } },
    { path: '/photo/:id', name: 'photo-detail', component: () => import('@/views/PhotoDetailView.vue') },
    { path: '/spots', name: 'spots', component: () => import('@/views/SpotsView.vue') },
    { path: '/spot/:id', name: 'spot-detail', component: () => import('@/views/SpotDetailView.vue') },
    { path: '/u/:id', name: 'user-profile', component: () => import('@/views/UserProfileView.vue') },
    { path: '/me/photos', name: 'my-photos', component: () => import('@/views/MyPhotosView.vue'), meta: { requiresAuth: true } },
    { path: '/plan', name: 'plan', component: () => import('@/views/PlanView.vue'), meta: { requiresAuth: true } },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
})

// 路由守卫：未登录访问受保护页面 → 跳登录并带回跳地址
router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.requiresAuth && !store.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && store.isLoggedIn) {
    return { path: '/' }
  }
})

export default router
