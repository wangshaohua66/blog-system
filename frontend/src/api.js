import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 - 添加token
api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 处理401错误
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  login(username, password) {
    return api.post('/auth/login', { username, password })
  },

  register(userData) {
    return api.post('/auth/register', userData)
  },

  logout() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
}

export const userApi = {
  getAllUsers() {
    return api.get('/users')
  },

  getUserById(id) {
    return api.get(`/users/${id}`)
  },

  createUser(user) {
    return api.post('/users', user)
  },

  updateUser(id, user) {
    return api.put(`/users/${id}`, user)
  },

  deleteUser(id) {
    return api.delete(`/users/${id}`)
  }
}

export const blogApi = {
  getAllBlogs() {
    return api.get('/blogs')
  },

  getBlogById(id) {
    return api.get(`/blogs/${id}`)
  },

  createBlog(blog) {
    return api.post('/blogs', blog)
  },

  updateBlog(id, blog) {
    return api.put(`/blogs/${id}`, blog)
  },

  deleteBlog(id) {
    return api.delete(`/blogs/${id}`)
  },

  getBlogsByPage(page = 0, size = 10, keyword = '') {
    const params = { page, size }
    if (keyword) {
      params.keyword = keyword
    }
    return api.get('/blogs/page', { params })
  },

  // 新增接口
  getStatistics() {
    return api.get('/blogs/statistics')
  },

  getAllCategories() {
    return api.get('/blogs/categories')
  },

  getAllTags() {
    return api.get('/blogs/tags')
  },

  incrementView(id) {
    return api.post(`/blogs/${id}/view`)
  },

  incrementLike(id) {
    return api.post(`/blogs/${id}/like`)
  }
}

export const commentApi = {
  createComment(comment) {
    return api.post('/comments', comment)
  },

  getCommentsByBlog(blogId) {
    return api.get(`/comments/blog/${blogId}`)
  },

  getAllComments() {
    return api.get('/comments')
  },

  approveComment(id) {
    return api.put(`/comments/${id}/approve`)
  },

  rejectComment(id) {
    return api.put(`/comments/${id}/reject`)
  },

  deleteComment(id) {
    return api.delete(`/comments/${id}`)
  },

  getPendingCount() {
    return api.get('/comments/pending/count')
  }
}

export const guestbookApi = {
  createMessage(message) {
    return api.post('/guestbook', message)
  },

  getPublicMessages() {
    return api.get('/guestbook/public')
  },

  getAllMessages() {
    return api.get('/guestbook')
  },

  approveMessage(id) {
    return api.put(`/guestbook/${id}/approve`)
  },

  deleteMessage(id) {
    return api.delete(`/guestbook/${id}`)
  }
}

export const mediaApi = {
  uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/media/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  getAllMedia() {
    return api.get('/media')
  },

  deleteMedia(id) {
    return api.delete(`/media/${id}`)
  }
}

// 获取当前登录用户
export function getCurrentUser() {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      return JSON.parse(userStr)
    } catch (e) {
      return null
    }
  }
  return null
}

// 检查是否已登录
export function isAuthenticated() {
  return !!localStorage.getItem('token')
}

// 检查是否是管理员
export function isAdmin() {
  const user = getCurrentUser()
  return user && user.role === 'ADMIN'
}

export default api
