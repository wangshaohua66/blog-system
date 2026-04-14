<template>
  <div class="comment-management">
    <h1>评论管理</h1>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>文章ID</th>
            <th>评论者</th>
            <th>内容</th>
            <th>状态</th>
            <th>时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="comment in comments" :key="comment.id">
            <td>{{ comment.id }}</td>
            <td>{{ comment.blogId }}</td>
            <td>{{ comment.authorName }}</td>
            <td class="content-cell">{{ truncateContent(comment.content) }}</td>
            <td>
              <span :class="['status-badge', comment.status.toLowerCase()]">
                {{ getStatusText(comment.status) }}
              </span>
            </td>
            <td>{{ formatDate(comment.createTime) }}</td>
            <td>
              <button
                v-if="comment.status === 'PENDING'"
                @click="approveComment(comment.id)"
                class="btn btn-approve"
              >
                通过
              </button>
              <button
                v-if="comment.status === 'PENDING'"
                @click="rejectComment(comment.id)"
                class="btn btn-reject"
              >
                拒绝
              </button>
              <button @click="deleteCommentConfirm(comment)" class="btn btn-delete">
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-if="comments.length === 0" class="empty">暂无评论</p>
    </div>

    <!-- 确认删除对话框 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="cancelDelete">
      <div class="modal" @click.stop>
        <h3>确认删除</h3>
        <p>确定要删除这条评论吗？</p>
        <div class="modal-actions">
          <button @click="cancelDelete" class="btn btn-cancel">取消</button>
          <button @click="deleteComment" class="btn btn-delete">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { commentApi } from '../api'

export default {
  name: 'CommentManagement',
  data() {
    return {
      comments: [],
      loading: true,
      showDeleteConfirm: false,
      deleteId: null
    }
  },
  created() {
    this.fetchComments()
  },
  methods: {
    async fetchComments() {
      this.loading = true
      try {
        const res = await commentApi.getAllComments()
        this.comments = res.data
      } catch (err) {
        console.error('获取评论失败:', err)
      } finally {
        this.loading = false
      }
    },

    truncateContent(content) {
      if (!content) return ''
      return content.length > 50 ? content.substring(0, 50) + '...' : content
    },

    getStatusText(status) {
      const map = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已拒绝' }
      return map[status] || status
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN')
    },

    async approveComment(id) {
      try {
        await commentApi.approveComment(id)
        this.fetchComments()
      } catch (err) {
        alert('操作失败')
      }
    },

    async rejectComment(id) {
      try {
        await commentApi.rejectComment(id)
        this.fetchComments()
      } catch (err) {
        alert('操作失败')
      }
    },

    deleteCommentConfirm(comment) {
      this.deleteId = comment.id
      this.showDeleteConfirm = true
    },

    cancelDelete() {
      this.deleteId = null
      this.showDeleteConfirm = false
    },

    async deleteComment() {
      if (!this.deleteId) return
      try {
        await commentApi.deleteComment(this.deleteId)
        this.comments = this.comments.filter(c => c.id !== this.deleteId)
        this.cancelDelete()
      } catch (err) {
        alert('删除失败')
      }
    }
  }
}
</script>

<style scoped>
.comment-management h1 {
  color: #333;
  margin-bottom: 30px;
}

.loading, .empty {
  text-align: center;
  padding: 50px;
  font-size: 18px;
  color: #999;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.data-table th,
.data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background-color: #667eea;
  color: white;
  font-weight: 600;
}

.content-cell {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
}

.status-badge.pending {
  background-color: #ffeaa7;
  color: #d63031;
}

.status-badge.approved {
  background-color: #55efc4;
  color: #00b894;
}

.status-badge.rejected {
  background-color: #fab1a0;
  color: #e17055;
}

.btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 5px;
}

.btn-approve {
  background-color: #55efc4;
  color: #00b894;
}

.btn-reject {
  background-color: #fab1a0;
  color: #e17055;
}

.btn-delete {
  background-color: #ff7675;
  color: white;
}

.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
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

.modal h3 { margin-bottom: 15px; }
.modal p { margin-bottom: 20px; color: #666; }

.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.btn-cancel {
  background-color: #95a5a6;
  color: white;
}
</style>
