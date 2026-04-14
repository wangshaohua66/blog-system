<template>
  <div class="blog-detail">
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else-if="blog" class="blog-content">
      <button @click="goBack" class="btn-back">← 返回列表</button>
      <article>
        <h1>{{ blog.title }}</h1>
        <div class="blog-meta">
          <span>作者: {{ blog.author }}</span>
          <span>创建时间: {{ formatDate(blog.createTime) }}</span>
          <span v-if="blog.updateTime !== blog.createTime">更新时间: {{ formatDate(blog.updateTime) }}</span>
        </div>
        <div class="blog-body" v-html="formatContent(blog.content)"></div>
      </article>
      <div class="blog-actions">
        <button @click="editBlog" class="btn btn-edit">编辑</button>
        <button @click="confirmDelete" class="btn btn-delete">删除</button>
      </div>
    </div>

    <!-- 确认删除对话框 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="cancelDelete">
      <div class="modal" @click.stop>
        <h3>确认删除</h3>
        <p>确定要删除这篇博客吗？此操作不可恢复。</p>
        <div class="modal-actions">
          <button @click="cancelDelete" class="btn btn-cancel">取消</button>
          <button @click="deleteBlog" class="btn btn-delete">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { blogApi } from '../api'

export default {
  name: 'BlogDetail',
  data() {
    return {
      blog: null,
      loading: false,
      error: null,
      showDeleteConfirm: false
    }
  },
  created() {
    this.fetchBlog()
  },
  methods: {
    async fetchBlog() {
      this.loading = true
      this.error = null
      try {
        const response = await blogApi.getBlogById(this.$route.params.id)
        this.blog = response.data
      } catch (err) {
        this.error = '获取博客详情失败: ' + (err.response?.data?.message || err.message)
      } finally {
        this.loading = false
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    formatContent(content) {
      if (!content) return ''
      return content.replace(/\n/g, '<br>')
    },
    goBack() {
      this.$router.push('/')
    },
    editBlog() {
      this.$router.push(`/edit/${this.blog.id}`)
    },
    confirmDelete() {
      this.showDeleteConfirm = true
    },
    cancelDelete() {
      this.showDeleteConfirm = false
    },
    async deleteBlog() {
      try {
        await blogApi.deleteBlog(this.blog.id)
        this.$router.push('/')
      } catch (err) {
        alert('删除失败: ' + (err.response?.data?.message || err.message))
        this.cancelDelete()
      }
    }
  }
}
</script>

<style scoped>
.blog-detail {
  max-width: 800px;
  margin: 0 auto;
}

.loading, .error {
  text-align: center;
  padding: 50px;
  font-size: 18px;
}

.error {
  color: #e74c3c;
}

.btn-back {
  background: none;
  border: none;
  color: #667eea;
  cursor: pointer;
  font-size: 16px;
  margin-bottom: 20px;
  padding: 0;
}

.btn-back:hover {
  text-decoration: underline;
}

article {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

article h1 {
  color: #333;
  margin-bottom: 15px;
  font-size: 28px;
}

.blog-meta {
  display: flex;
  gap: 20px;
  color: #888;
  font-size: 14px;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.blog-body {
  color: #444;
  line-height: 1.8;
  font-size: 16px;
  white-space: pre-wrap;
}

.blog-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn-edit {
  background-color: #f39c12;
  color: white;
}

.btn-edit:hover {
  background-color: #e67e22;
}

.btn-delete {
  background-color: #e74c3c;
  color: white;
}

.btn-delete:hover {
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
  max-width: 400px;
  width: 90%;
}

.modal h3 {
  margin-bottom: 15px;
  color: #333;
}

.modal p {
  margin-bottom: 20px;
  color: #666;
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
