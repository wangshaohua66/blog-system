<template>
  <div class="blog-form">
    <h1>{{ isEdit ? '编辑博客' : '创建博客' }}</h1>
    <form @submit.prevent="submitForm" class="form">
      <div class="form-group">
        <label for="title">标题</label>
        <input
          type="text"
          id="title"
          v-model="form.title"
          placeholder="请输入博客标题"
          required
        />
      </div>

      <div class="form-group">
        <label for="author">作者</label>
        <input
          type="text"
          id="author"
          v-model="form.author"
          placeholder="请输入作者名称"
          required
        />
      </div>

      <div class="form-group">
        <label for="content">内容</label>
        <textarea
          id="content"
          v-model="form.content"
          placeholder="请输入博客内容"
          rows="15"
          required
        ></textarea>
      </div>

      <div class="form-actions">
        <button type="button" @click="goBack" class="btn btn-cancel">取消</button>
        <button type="submit" class="btn btn-submit" :disabled="submitting">
          {{ submitting ? '提交中...' : (isEdit ? '更新' : '创建') }}
        </button>
      </div>
    </form>
  </div>
</template>

<script>
import { blogApi } from '../api'

export default {
  name: 'BlogForm',
  data() {
    return {
      form: {
        title: '',
        author: '',
        content: ''
      },
      submitting: false,
      isEdit: false
    }
  },
  created() {
    if (this.$route.params.id) {
      this.isEdit = true
      this.fetchBlog()
    }
  },
  methods: {
    async fetchBlog() {
      try {
        const response = await blogApi.getBlogById(this.$route.params.id)
        const blog = response.data
        this.form = {
          title: blog.title,
          author: blog.author,
          content: blog.content
        }
      } catch (err) {
        alert('获取博客详情失败: ' + (err.response?.data?.message || err.message))
        this.$router.push('/')
      }
    },
    async submitForm() {
      this.submitting = true
      try {
        if (this.isEdit) {
          await blogApi.updateBlog(this.$route.params.id, this.form)
          alert('博客更新成功！')
        } else {
          await blogApi.createBlog(this.form)
          alert('博客创建成功！')
        }
        this.$router.push('/')
      } catch (err) {
        alert((this.isEdit ? '更新' : '创建') + '失败: ' + (err.response?.data?.message || err.message))
      } finally {
        this.submitting = false
      }
    },
    goBack() {
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.blog-form {
  max-width: 800px;
  margin: 0 auto;
}

.blog-form h1 {
  color: #333;
  margin-bottom: 30px;
}

.form {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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
.form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #667eea;
}

.form-group textarea {
  resize: vertical;
  font-family: inherit;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 30px;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
}

.btn-cancel:hover:not(:disabled) {
  background-color: #7f8c8d;
}

.btn-submit {
  background-color: #667eea;
  color: white;
}

.btn-submit:hover:not(:disabled) {
  background-color: #5568d3;
}
</style>
