<template>
  <div id="app">
    <header class="header" v-if="!isLoginPage">
      <div class="header-content">
        <h1>博客管理系统</h1>
        <nav>
          <router-link to="/">首页</router-link>
          <router-link to="/create">创建博客</router-link>
          <template v-if="isAdmin">
            <router-link to="/dashboard">仪表盘</router-link>
            <router-link to="/comments">评论管理</router-link>
            <router-link to="/media">媒体库</router-link>
            <router-link to="/guestbook-admin">留言板</router-link>
            <router-link to="/users">用户管理</router-link>
          </template>
        </nav>
      </div>
      <div class="user-info" v-if="currentUser">
        <span class="username">{{ currentUser.username }}</span>
        <span :class="['role-badge', currentUser.role.toLowerCase()]">
          {{ currentUser.role === 'ADMIN' ? '管理员' : '用户' }}
        </span>
        <button @click="handleLogout" class="btn-logout">退出</button>
      </div>
    </header>
    <main :class="{ container: !isLoginPage, 'login-page': isLoginPage }">
      <router-view></router-view>
    </main>
  </div>
</template>

<script>
import { getCurrentUser, isAdmin, authApi } from './api'

export default {
  name: 'App',
  data() {
    return {
      currentUser: null
    }
  },
  computed: {
    isLoginPage() {
      return this.$route.path === '/login'
    },
    isAdmin() {
      return this.currentUser && this.currentUser.role === 'ADMIN'
    }
  },
  created() {
    this.loadUser()
  },
  watch: {
    '$route'() {
      this.loadUser()
    }
  },
  methods: {
    loadUser() {
      this.currentUser = getCurrentUser()
    },
    handleLogout() {
      if (confirm('确定要退出登录吗？')) {
        authApi.logout()
        this.currentUser = null
        this.$router.push('/login')
      }
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
  background-color: #f5f5f5;
}

#app {
  min-height: 100vh;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 15px 30px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 30px;
}

.header h1 {
  font-size: 22px;
  white-space: nowrap;
}

.header nav {
  display: flex;
  gap: 15px;
}

.header nav a {
  color: white;
  text-decoration: none;
  padding: 8px 14px;
  border-radius: 4px;
  transition: background-color 0.3s;
  font-size: 14px;
}

.header nav a:hover,
.header nav a.router-link-active {
  background-color: rgba(255, 255, 255, 0.2);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.username {
  font-size: 14px;
}

.role-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 500;
}

.role-badge.admin {
  background-color: rgba(255, 234, 167, 0.9);
  color: #d63031;
}

.role-badge.user {
  background-color: rgba(223, 230, 233, 0.9);
  color: #636e72;
}

.btn-logout {
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.btn-logout:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
}

.login-page {
  padding: 0;
  max-width: none;
}
</style>
