<template>
  <div class="login-container">
    <div class="login-box">
      <h1>博客管理系统</h1>

      <!-- 切换登录/注册 -->
      <div class="tab-switcher">
        <button
          :class="{ active: isLogin }"
          @click="isLogin = true"
        >
          登录
        </button>
        <button
          :class="{ active: !isLogin }"
          @click="isLogin = false"
        >
          注册
        </button>
      </div>

      <!-- 登录表单 -->
      <form v-if="isLogin" @submit.prevent="handleLogin" class="form">
        <div class="form-group">
          <label for="username">用户名</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            placeholder="请输入用户名"
            required
          />
        </div>

        <div class="form-group">
          <label for="password">密码</label>
          <input
            type="password"
            id="password"
            v-model="form.password"
            placeholder="请输入密码"
            required
          />
        </div>

        <div v-if="error" class="error-message">{{ error }}</div>

        <button type="submit" class="btn btn-primary" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>

        <div class="default-account">
          <p>默认管理员账户：</p>
          <p>用户名: admin / 密码: admin123</p>
        </div>
      </form>

      <!-- 注册表单 -->
      <form v-else @submit.prevent="handleRegister" class="form">
        <div class="form-group">
          <label for="reg-username">用户名</label>
          <input
            type="text"
            id="reg-username"
            v-model="regForm.username"
            placeholder="请输入用户名"
            required
          />
        </div>

        <div class="form-group">
          <label for="reg-password">密码</label>
          <input
            type="password"
            id="reg-password"
            v-model="regForm.password"
            placeholder="请输入密码"
            required
          />
        </div>

        <div class="form-group">
          <label for="reg-confirm-password">确认密码</label>
          <input
            type="password"
            id="reg-confirm-password"
            v-model="regForm.confirmPassword"
            placeholder="请再次输入密码"
            required
          />
        </div>

        <div class="form-group">
          <label for="reg-email">邮箱（可选）</label>
          <input
            type="email"
            id="reg-email"
            v-model="regForm.email"
            placeholder="请输入邮箱"
          />
        </div>

        <div v-if="error" class="error-message">{{ error }}</div>

        <button type="submit" class="btn btn-primary" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script>
import { authApi } from '../api'

export default {
  name: 'Login',
  data() {
    return {
      isLogin: true,
      form: {
        username: '',
        password: ''
      },
      regForm: {
        username: '',
        password: '',
        confirmPassword: '',
        email: ''
      },
      loading: false,
      error: null
    }
  },
  methods: {
    async handleLogin() {
      this.loading = true
      this.error = null

      try {
        const response = await authApi.login(this.form.username, this.form.password)
        const { token, user } = response.data

        // 保存token和用户信息
        localStorage.setItem('token', token)
        localStorage.setItem('user', JSON.stringify(user))

        // 跳转到首页
        this.$router.push('/')
      } catch (err) {
        this.error = err.response?.data?.message || '登录失败，请检查用户名和密码'
      } finally {
        this.loading = false
      }
    },

    async handleRegister() {
      this.error = null

      // 验证密码
      if (this.regForm.password !== this.regForm.confirmPassword) {
        this.error = '两次输入的密码不一致'
        return
      }

      if (this.regForm.password.length < 6) {
        this.error = '密码长度不能少于6位'
        return
      }

      this.loading = true

      try {
        const userData = {
          username: this.regForm.username,
          password: this.regForm.password,
          email: this.regForm.email
        }

        await authApi.register(userData)

        // 注册成功，切换到登录
        alert('注册成功！请登录')
        this.isLogin = true
        this.form.username = this.regForm.username
        this.regForm = {
          username: '',
          password: '',
          confirmPassword: '',
          email: ''
        }
      } catch (err) {
        this.error = err.response?.data?.message || '注册失败，请稍后重试'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  background: white;
  border-radius: 12px;
  padding: 40px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.login-box h1 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
  font-size: 28px;
}

.tab-switcher {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 2px solid #eee;
}

.tab-switcher button {
  flex: 1;
  padding: 12px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 16px;
  color: #666;
  transition: all 0.3s;
}

.tab-switcher button.active {
  color: #667eea;
  border-bottom: 2px solid #667eea;
  margin-bottom: -2px;
}

.form {
  width: 100%;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #333;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
}

.error-message {
  background-color: #fee;
  color: #e74c3c;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 20px;
  font-size: 14px;
}

.btn {
  width: 100%;
  padding: 14px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: background-color 0.3s;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background-color: #667eea;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: #5568d3;
}

.default-account {
  margin-top: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 6px;
  text-align: center;
}

.default-account p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}

.default-account p:first-child {
  font-weight: 500;
}
</style>
