import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import Home from './views/Home.vue'
import BlogDetail from './views/BlogDetail.vue'
import BlogForm from './views/BlogForm.vue'
import Login from './views/Login.vue'
import UserManagement from './views/UserManagement.vue'
import Dashboard from './views/Dashboard.vue'
import CommentManagement from './views/CommentManagement.vue'
import MediaLibrary from './views/MediaLibrary.vue'
import GuestbookManagement from './views/GuestbookManagement.vue'
import { isAuthenticated, isAdmin } from './api'

const routes = [
  { path: '/login', component: Login, meta: { requiresAuth: false } },
  { path: '/', component: Home, meta: { requiresAuth: true } },
  { path: '/dashboard', component: Dashboard, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/create', component: BlogForm, meta: { requiresAuth: true } },
  { path: '/blog/:id', component: BlogDetail, meta: { requiresAuth: true } },
  { path: '/edit/:id', component: BlogForm, meta: { requiresAuth: true } },
  { path: '/users', component: UserManagement, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/comments', component: CommentManagement, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/media', component: MediaLibrary, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/guestbook-admin', component: GuestbookManagement, meta: { requiresAuth: true, requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const requiresAuth = to.meta.requiresAuth !== false
  const requiresAdmin = to.meta.requiresAdmin === true

  if (requiresAuth && !isAuthenticated()) {
    next('/login')
  } else if (requiresAdmin && !isAdmin()) {
    next('/')
  } else if (to.path === '/login' && isAuthenticated()) {
    next('/')
  } else {
    next()
  }
})

const app = createApp(App)
app.use(router)
app.mount('#app')
