# 博客管理系统

基于 Java + Vue 的前后端分离博客管理系统，使用文件存储数据，无需数据库。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.0
- 文件存储（JSON格式）

### 前端
- Vue 3
- Vue Router
- Axios
- Vite

## 项目结构

```
blog-system/
├── backend/              # 后端Spring Boot应用
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/blog/
│   │       │       ├── BlogApplication.java
│   │       │       ├── controller/
│   │       │       │   └── BlogController.java
│   │       │       ├── model/
│   │       │       │   └── Blog.java
│   │       │       └── service/
│   │       │           └── BlogService.java
│   │       └── resources/
│   │           ├── application.properties
│   │           └── data/          # 数据存储目录
│   └── pom.xml
├── frontend/             # 前端Vue应用
│   ├── src/
│   │   ├── views/
│   │   │   ├── Home.vue
│   │   │   ├── BlogDetail.vue
│   │   │   └── BlogForm.vue
│   │   ├── App.vue
│   │   ├── main.js
│   │   └── api.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── Dockerfile
├── docker-compose.yml
└── README.md
```

## 功能特性

- ✅ 创建博客
- ✅ 查看博客列表
- ✅ 查看博客详情
- ✅ 编辑博客
- ✅ 删除博客
- ✅ 文件存储，无需数据库
- ✅ Docker一键部署

## 快速开始

### 方式一：一键本地运行（推荐开发使用）

```bash
./run-local.sh
```

该脚本会自动：
- 编译后端代码
- 启动后端服务（端口8080）
- 安装前端依赖
- 启动前端服务（端口3000）

访问 http://localhost:3000 即可使用。

### 方式二：手动启动

#### 后端启动

```bash
cd backend
mvn clean package -DskipTests
java -jar target/blog-backend-1.0.0.jar
```

后端服务运行在 http://localhost:8080

#### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端服务运行在 http://localhost:3000

## Docker部署

### 方式一：使用构建脚本（推荐）

```bash
./build-and-run.sh
```

### 方式二：手动构建

#### 构建镜像

```bash
docker build -t blog-system .
```

#### 运行容器

```bash
docker run -d -p 80:80 -v blog-data:/app/data --name blog blog-system
```

或使用docker-compose：

```bash
docker-compose up -d
```

访问 http://localhost 即可使用博客系统。

### 停止服务

```bash
docker-compose down
```

## API接口

- `GET /api/blogs` - 获取所有博客
- `GET /api/blogs/{id}` - 获取单个博客
- `POST /api/blogs` - 创建博客
- `PUT /api/blogs/{id}` - 更新博客
- `DELETE /api/blogs/{id}` - 删除博客

## 数据存储

博客数据以JSON格式存储在容器的 `/app/data` 目录下，通过volume持久化。
# blog-system
# blog-system
