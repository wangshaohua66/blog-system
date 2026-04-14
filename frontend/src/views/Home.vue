<template>
  <div class="home">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <input
        type="text"
        v-model="searchKeyword"
        placeholder="搜索博客（标题、内容、作者）..."
        @keyup.enter="handleSearch"
      />
      <button @click="handleSearch" class="btn btn-search">搜索</button>
      <button @click="clearSearch" class="btn btn-clear" v-if="searchKeyword">清除</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="error" class="error">{{ error }}</div>
    <div v-else>
      <div v-if="blogs.length === 0" class="empty">
        <p>暂无博客，点击"创建博客"开始写作吧！</p>
      </div>
      <div v-else class="blog-list">
        <div v-for="blog in blogs" :key="blog.id" class="blog-card">
          <h2>{{ blog.title }}</h2>
          <div class="blog-meta">
            <span>作者: {{ blog.author }}</span>
            <span>创建时间: {{ formatDate(blog.createTime) }}</span>
          </div>
          <p class="blog-content">{{ truncateContent(blog.content) }}</p>
          <div class="blog-actions">
            <button @click="viewBlog(blog.id)" class="btn btn-view">查看</button>
            <button @click="editBlog(blog.id)" class="btn btn-edit">编辑</button>
            <button @click="confirmDelete(blog.id)" class="btn btn-delete">删除</button>
          </div>
        </div>
      </div>

      <!-- 分页控件 -->
      <div v-if="totalPages > 1" class="pagination">
        <button
          @click="goToPage(0)"
          :disabled="currentPage === 0"
          class="btn btn-page"
        >
          首页
        </button>
        <button
          @click="goToPage(currentPage - 1)"
          :disabled="currentPage === 0"
          class="btn btn-page"
        >
          上一页
        </button>

        <span class="page-info">
          第 {{ currentPage + 1 }} / {{ totalPages }} 页 (共 {{ totalElements }} 条)
        </span>

        <button
          @click="goToPage(currentPage + 1)"
          :disabled="currentPage >= totalPages - 1"
          class="btn btn-page"
        >
          下一页
        </button>
        <button
          @click="goToPage(totalPages - 1)"
          :disabled="currentPage >= totalPages - 1"
          class="btn btn-page"
        >
          末页
        </button>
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
  name: 'Home',
  data() {
    return {
      blogs: [],
      loading: false,
      error: null,
      showDeleteConfirm: false,
      deleteId: null,
      // 分页相关
      currentPage: 0,
      pageSize: 10,
      totalPages: 0,
      totalElements: 0,
      searchKeyword: ''
    }
  },
  created() {
    this.fetchBlogs()
  },
  methods: {
    async fetchBlogs() {
      this.loading = true
      this.error = null
      try {
        const response = await blogApi.getBlogsByPage(
          this.currentPage,
          this.pageSize,
          this.searchKeyword
        )
        const pageData = response.data
        this.blogs = pageData.content
        this.currentPage = pageData.pageNumber
        this.totalPages = pageData.totalPages
        this.totalElements = pageData.totalElements
      } catch (err) {
        this.error = '获取博客列表失败: ' + (err.response?.data?.message || err.message)
      } finally {
        this.loading = false
      }
    },

    handleSearch() {
      this.currentPage = 0
      this.fetchBlogs()
    },

    clearSearch() {
      this.searchKeyword = ''
      this.currentPage = 0
      this.fetchBlogs()
    },

    goToPage(page) {
      if (page >= 0 && page < this.totalPages) {
        this.currentPage = page
        this.fetchBlogs()
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },

    truncateContent(content) {
      if (!content) return ''
      return content.length > 200 ? content.substring(0, 200) + '...' : content
    },

    viewBlog(id) {
      this.$router.push(`/blog/${id}`)
    },

    editBlog(id) {
      this.$router.push(`/edit/${id}`)
    },

    confirmDelete(id) {
      this.deleteId = id
      this.showDeleteConfirm = true
    },

    cancelDelete() {
      this.deleteId = null
      this.showDeleteConfirm = false
    },

    async deleteBlog() {
      if (!this.deleteId) return
      try {
        await blogApi.deleteBlog(this.deleteId)
        this.fetchBlogs() // 重新加载数据
        this.cancelDelete()
      } catch (err) {
        alert('删除失败: ' + (err.response?.data?.message || err.message))
      }
    }
  }
}
</script>

<style scoped>
.home {
  width: 100%;
}

.search-bar {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-bar input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 6px;
  font-size: 14px;
}

.search-bar input:focus {
  outline: none;
  border-color: #667eea;
}

.loading, .error, .empty {
  text-align: center;
  padding: 50px;
  font-size: 18px;
}

.error {
  color: #e74c3c;
}

.empty {
  color: #666;
}

.blog-list {
  display: grid;
  gap: 20px;
}

.blog-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;
}

.blog-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.blog-card h2 {
  color: #333;
  margin-bottom: 10px;
}

.blog-meta {
  display: flex;
  gap: 20px;
  color: #888;
  font-size: 14px;
  margin-bottom: 15px;
}

.blog-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.blog-actions {
  display: flex;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn-search {
  background-color: #667eea;
  color: white;
}

.btn-search:hover {
  background-color: #5568d3;
}

.btn-clear {
  background-color: #95a5a6;
  color: white;
}

.btn-clear:hover {
  background-color: #7f8c8d;
}

.btn-view {
  background-color: #3498db;
  color: white;
}

.btn-view:hover {
  background-color: #2980b9;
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

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-top: 30px;
  padding: 20px;
}

.btn-page {
  background-color: #667eea;
  color: white;
  padding: 8px 16px;
}

.btn-page:hover:not(:disabled) {
  background-color: #5568d3;
}

.btn-page:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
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
