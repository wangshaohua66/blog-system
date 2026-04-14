<template>
  <div class="user-management">
    <div class="header">
      <h1>用户管理</h1>
      <button @click="showCreateForm = true" class="btn btn-primary">
        + 创建用户
      </button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else>
      <table class="user-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>邮箱</th>
            <th>角色</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.email || '-' }}</td>
            <td>
              <span :class="['role-badge', user.role.toLowerCase()]">
                {{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </span>
            </td>
            <td>{{ formatDate(user.createTime) }}</td>
            <td>
              <button @click="editUser(user)" class="btn btn-small btn-edit">
                编辑
              </button>
              <button
                @click="confirmDelete(user)"
                class="btn btn-small btn-delete"
                :disabled="user.role === 'ADMIN'"
              >
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 创建/编辑用户表单 -->
    <div v-if="showCreateForm || showEditForm" class="modal-overlay" @click="closeForm">
      <div class="modal" @click.stop>
        <h2>{{ showCreateForm ? '创建用户' : '编辑用户' }}</h2>
        <form @submit.prevent="submitForm">
          <div class="form-group">
            <label for="username">用户名</label>
            <input
              type="text"
              id="username"
              v-model="formData.username"
              required
              :disabled="showEditForm"
            />
          </div>

          <div class="form-group">
            <label for="password">{{ showCreateForm ? '密码' : '新密码（留空则不修改）' }}</label>
            <input
              type="password"
              id="password"
              v-model="formData.password"
              :required="showCreateForm"
            />
          </div>

          <div class="form-group">
            <label for="email">邮箱</label>
            <input
              type="email"
              id="email"
              v-model="formData.email"
            />
          </div>

          <div class="form-group">
            <label for="role">角色</label>
            <select id="role" v-model="formData.role">
              <option value="USER">普通用户</option>
              <option value="ADMIN">管理员</option>
            </select>
          </div>

          <div v-if="error" class="error-message">{{ error }}</div>

          <div class="modal-actions">
            <button type="button" @click="closeForm" class="btn btn-cancel">取消</button>
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              {{ submitting ? '提交中...' : '确定' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- 确认删除对话框 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="cancelDelete">
      <div class="modal" @click.stop>
        <h3>确认删除</h3>
        <p>确定要删除用户 "{{ deleteUser?.username }}" 吗？此操作不可恢复。</p>
        <div class="modal-actions">
          <button @click="cancelDelete" class="btn btn-cancel">取消</button>
          <button @click="deleteUserConfirm" class="btn btn-delete">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { userApi } from '../api'

export default {
  name: 'UserManagement',
  data() {
    return {
      users: [],
      loading: false,
      error: null,
      showCreateForm: false,
      showEditForm: false,
      formData: {
        username: '',
        password: '',
        email: '',
        role: 'USER'
      },
      editingUserId: null,
      submitting: false,
      showDeleteConfirm: false,
      deleteUser: null
    }
  },
  created() {
    this.fetchUsers()
  },
  methods: {
    async fetchUsers() {
      this.loading = true
      this.error = null
      try {
        const response = await userApi.getAllUsers()
        this.users = response.data
      } catch (err) {
        this.error = '获取用户列表失败: ' + (err.response?.data?.message || err.message)
      } finally {
        this.loading = false
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },

    editUser(user) {
      this.formData = {
        username: user.username,
        password: '',
        email: user.email || '',
        role: user.role
      }
      this.editingUserId = user.id
      this.showEditForm = true
    },

    closeForm() {
      this.showCreateForm = false
      this.showEditForm = false
      this.formData = {
        username: '',
        password: '',
        email: '',
        role: 'USER'
      }
      this.editingUserId = null
      this.error = null
    },

    async submitForm() {
      this.submitting = true
      this.error = null

      try {
        if (this.showCreateForm) {
          await userApi.createUser(this.formData)
          alert('用户创建成功！')
        } else {
          const updateData = { ...this.formData }
          // 如果密码为空，不更新密码
          if (!updateData.password) {
            delete updateData.password
          }
          await userApi.updateUser(this.editingUserId, updateData)
          alert('用户更新成功！')
        }
        this.closeForm()
        this.fetchUsers()
      } catch (err) {
        this.error = err.response?.data?.message || '操作失败，请稍后重试'
      } finally {
        this.submitting = false
      }
    },

    confirmDelete(user) {
      this.deleteUser = user
      this.showDeleteConfirm = true
    },

    cancelDelete() {
      this.deleteUser = null
      this.showDeleteConfirm = false
    },

    async deleteUserConfirm() {
      if (!this.deleteUser) return
      try {
        await userApi.deleteUser(this.deleteUser.id)
        this.users = this.users.filter(u => u.id !== this.deleteUser.id)
        this.cancelDelete()
        alert('用户删除成功！')
      } catch (err) {
        alert('删除失败: ' + (err.response?.data?.message || err.message))
      }
    }
  }
}
</script>

<style scoped>
.user-management {
  width: 100%;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.header h1 {
  color: #333;
  font-size: 24px;
}

.loading, .error {
  text-align: center;
  padding: 50px;
  font-size: 18px;
}

.error {
  color: #e74c3c;
}

.user-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-table thead {
  background-color: #667eea;
  color: white;
}

.user-table th,
.user-table td {
  padding: 15px;
  text-align: left;
}

.user-table tbody tr:hover {
  background-color: #f8f9fa;
}

.role-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.role-badge.admin {
  background-color: #ffeaa7;
  color: #d63031;
}

.role-badge.user {
  background-color: #dfe6e9;
  color: #636e72;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary {
  background-color: #667eea;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background-color: #5568d3;
}

.btn-small {
  padding: 6px 12px;
  font-size: 12px;
  margin-right: 5px;
}

.btn-edit {
  background-color: #f39c12;
  color: white;
}

.btn-edit:hover:not(:disabled) {
  background-color: #e67e22;
}

.btn-delete {
  background-color: #e74c3c;
  color: white;
}

.btn-delete:hover:not(:disabled) {
  background-color: #c0392b;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: white;
  padding: 30px;
  border-radius: 8px;
  max-width: 450px;
  width: 90%;
}

.modal h2 {
  margin-bottom: 20px;
  color: #333;
}

.modal h3 {
  margin-bottom: 15px;
  color: #333;
}

.modal p {
  margin-bottom: 20px;
  color: #666;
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

.form-group input,
.form-group select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-group input:focus,
.form-group select:focus {
  outline: none;
  border-color: #667eea;
}

.form-group input:disabled {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.error-message {
  background-color: #fee;
  color: #e74c3c;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 15px;
  font-size: 14px;
}

.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
}

.btn-cancel:hover {
  background-color: #7f8c8d;
}
</style>
