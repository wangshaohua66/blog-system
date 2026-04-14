<template>
  <div class="dashboard">
    <h1>数据仪表盘</h1>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else>
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card blue">
          <div class="stat-icon">📝</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalBlogs }}</div>
            <div class="stat-label">总文章数</div>
          </div>
        </div>
        <div class="stat-card green">
          <div class="stat-icon">✅</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.publishedBlogs }}</div>
            <div class="stat-label">已发布</div>
          </div>
        </div>
        <div class="stat-card orange">
          <div class="stat-icon">📄</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.draftBlogs }}</div>
            <div class="stat-label">草稿</div>
          </div>
        </div>
        <div class="stat-card purple">
          <div class="stat-icon">👁️</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalViews }}</div>
            <div class="stat-label">总浏览量</div>
          </div>
        </div>
        <div class="stat-card red">
          <div class="stat-icon">❤️</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalLikes }}</div>
            <div class="stat-label">总点赞数</div>
          </div>
        </div>
        <div class="stat-card teal">
          <div class="stat-icon">💬</div>
          <div class="stat-info">
            <div class="stat-value">{{ pendingComments }}</div>
            <div class="stat-label">待审评论</div>
          </div>
        </div>
      </div>

      <!-- 热门文章 -->
      <div class="section">
        <h2>热门文章 TOP 5</h2>
        <table v-if="stats.popularBlogs && stats.popularBlogs.length > 0" class="data-table">
          <thead>
            <tr>
              <th>标题</th>
              <th>作者</th>
              <th>浏览量</th>
              <th>点赞数</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="blog in stats.popularBlogs" :key="blog.id">
              <td>{{ blog.title }}</td>
              <td>{{ blog.author }}</td>
              <td>{{ blog.viewCount }}</td>
              <td>{{ blog.likeCount }}</td>
            </tr>
          </tbody>
        </table>
        <p v-else class="empty">暂无数据</p>
      </div>
    </div>
  </div>
</template>

<script>
import { blogApi, commentApi } from '../api'

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: {
        totalBlogs: 0,
        publishedBlogs: 0,
        draftBlogs: 0,
        totalViews: 0,
        totalLikes: 0,
        popularBlogs: []
      },
      pendingComments: 0,
      loading: true
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const [statsRes, pendingRes] = await Promise.all([
          blogApi.getStatistics(),
          commentApi.getPendingCount()
        ])
        this.stats = statsRes.data
        this.pendingComments = pendingRes.data.count || 0
      } catch (err) {
        console.error('获取统计数据失败:', err)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.dashboard h1 {
  color: #333;
  margin-bottom: 30px;
}

.loading {
  text-align: center;
  padding: 50px;
  font-size: 18px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.stat-card {
  background: white;
  border-radius: 10px;
  padding: 25px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 36px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #888;
}

.section {
  background: white;
  border-radius: 10px;
  padding: 25px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section h2 {
  color: #333;
  margin-bottom: 20px;
  font-size: 20px;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.data-table th {
  background-color: #f8f9fa;
  color: #666;
  font-weight: 600;
}

.data-table tbody tr:hover {
  background-color: #f8f9fa;
}

.empty {
  text-align: center;
  color: #999;
  padding: 30px;
}
</style>
