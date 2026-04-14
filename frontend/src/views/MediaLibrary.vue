<template>
  <div class="media-library">
    <div class="header">
      <h1>媒体库</h1>
      <label class="btn btn-upload">
        上传文件
        <input type="file" @change="handleUpload" hidden accept="image/*,video/*" />
      </label>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <div v-if="mediaList.length === 0" class="empty">
        <p>暂无媒体文件，点击"上传文件"开始添加</p>
      </div>
      <div v-else class="media-grid">
        <div v-for="item in mediaList" :key="item.id" class="media-card">
          <div class="media-preview">
            <img v-if="item.fileType === 'IMAGE'" :src="'/api/media/' + item.fileName" alt="" />
            <div v-else class="file-icon">📄</div>
          </div>
          <div class="media-info">
            <div class="media-name" :title="item.originalName">{{ truncateName(item.originalName) }}</div>
            <div class="meta">
              <span>{{ formatSize(item.fileSize) }}</span>
              <span>{{ formatDate(item.uploadTime) }}</span>
            </div>
            <button @click="deleteMediaConfirm(item)" class="btn btn-delete">删除</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 确认删除 -->
    <div v-if="showDeleteConfirm" class="modal-overlay" @click="cancelDelete">
      <div class="modal" @click.stop>
        <h3>确认删除</h3>
        <p>确定要删除这个文件吗？</p>
        <div class="modal-actions">
          <button @click="cancelDelete" class="btn btn-cancel">取消</button>
          <button @click="deleteMedia" class="btn btn-delete">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mediaApi } from '../api'

export default {
  name: 'MediaLibrary',
  data() {
    return {
      mediaList: [],
      loading: true,
      showDeleteConfirm: false,
      deleteId: null
    }
  },
  created() {
    this.fetchMedia()
  },
  methods: {
    async fetchMedia() {
      this.loading = true
      try {
        const res = await mediaApi.getAllMedia()
        this.mediaList = res.data
      } catch (err) {
        console.error('获取媒体失败:', err)
      } finally {
        this.loading = false
      }
    },

    async handleUpload(e) {
      const file = e.target.files[0]
      if (!file) return
      try {
        await mediaApi.uploadFile(file)
        alert('上传成功')
        this.fetchMedia()
        e.target.value = ''
      } catch (err) {
        alert('上传失败: ' + (err.response?.data?.message || err.message))
      }
    },

    truncateName(name) {
      if (!name) return ''
      return name.length > 20 ? name.substring(0, 20) + '...' : name
    },

    formatSize(bytes) {
      if (bytes < 1024) return bytes + ' B'
      if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
      return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
    },

    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleDateString('zh-CN')
    },

    deleteMediaConfirm(item) {
      this.deleteId = item.id
      this.showDeleteConfirm = true
    },

    cancelDelete() {
      this.deleteId = null
      this.showDeleteConfirm = false
    },

    async deleteMedia() {
      if (!this.deleteId) return
      try {
        await mediaApi.deleteMedia(this.deleteId)
        this.mediaList = this.mediaList.filter(m => m.id !== this.deleteId)
        this.cancelDelete()
      } catch (err) {
        alert('删除失败')
      }
    }
  }
}
</script>

<style scoped>
.media-library h1 { color: #333; }

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.loading, .empty {
  text-align: center;
  padding: 50px;
  color: #999;
}

.btn-upload {
  background-color: #667eea;
  color: white;
  padding: 10px 20px;
  border-radius: 6px;
  cursor: pointer;
}

.media-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.media-card {
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.media-preview {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  overflow: hidden;
}

.media-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.file-icon { font-size: 48px; }

.media-info { padding: 15px; }

.media-name {
  font-weight: 500;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
  margin-bottom: 10px;
}

.btn-delete {
  width: 100%;
  padding: 8px;
  background-color: #ff7675;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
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
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
</style>
