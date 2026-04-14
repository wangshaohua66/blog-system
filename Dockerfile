# 多阶段构建 - 前端
FROM node:18-alpine AS frontend-builder

WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm install --registry=https://registry.npmmirror.com

COPY frontend/ ./
RUN npm run build

# 多阶段构建 - 后端
FROM maven:3.9-eclipse-temurin-17 AS backend-builder

WORKDIR /app/backend

COPY backend/pom.xml ./
RUN mvn dependency:go-offline -B

COPY backend/src ./src
RUN mvn clean package -DskipTests -B

# 最终运行镜像 - 使用 Amazon Corretto（更好的多架构支持）
FROM amazoncorretto:17-alpine

WORKDIR /app

# 安装nginx
RUN apk add --no-cache nginx

# 复制后端jar包
COPY --from=backend-builder /app/backend/target/*.jar /app/blog-backend.jar

# 复制前端构建文件到nginx
COPY --from=frontend-builder /app/frontend/dist /usr/share/nginx/html

# 配置nginx（Amazon Corretto Alpine 使用不同的配置路径）
RUN if [ -f /etc/nginx/conf.d/default.conf ]; then rm /etc/nginx/conf.d/default.conf; fi && \
    echo 'server {' > /etc/nginx/http.d/default.conf && \
    echo '    listen 80;' >> /etc/nginx/http.d/default.conf && \
    echo '    server_name localhost;' >> /etc/nginx/http.d/default.conf && \
    echo '    ' >> /etc/nginx/http.d/default.conf && \
    echo '    location /api/ {' >> /etc/nginx/http.d/default.conf && \
    echo '        proxy_pass http://localhost:8080;' >> /etc/nginx/http.d/default.conf && \
    echo '        proxy_set_header Host $host;' >> /etc/nginx/http.d/default.conf && \
    echo '        proxy_set_header X-Real-IP $remote_addr;' >> /etc/nginx/http.d/default.conf && \
    echo '        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;' >> /etc/nginx/http.d/default.conf && \
    echo '        proxy_set_header X-Forwarded-Proto $scheme;' >> /etc/nginx/http.d/default.conf && \
    echo '    }' >> /etc/nginx/http.d/default.conf && \
    echo '    ' >> /etc/nginx/http.d/default.conf && \
    echo '    location / {' >> /etc/nginx/http.d/default.conf && \
    echo '        root /usr/share/nginx/html;' >> /etc/nginx/http.d/default.conf && \
    echo '        try_files $uri $uri/ /index.html;' >> /etc/nginx/http.d/default.conf && \
    echo '    }' >> /etc/nginx/http.d/default.conf && \
    echo '}' >> /etc/nginx/http.d/default.conf

# 创建数据目录
RUN mkdir -p /app/data

# 启动脚本
RUN printf '#!/bin/sh\n\
echo "Starting Spring Boot backend..."\n\
java -jar /app/blog-backend.jar > /app/backend.log 2>&1 &\n\
BACKEND_PID=$!\n\
echo "Backend PID: $BACKEND_PID"\n\
echo "Waiting for backend to start (15 seconds)..."\n\
sleep 15\n\
echo "Starting Nginx..."\n\
nginx -g "daemon off;"\n' > /app/start.sh && \
    chmod +x /app/start.sh

EXPOSE 80

VOLUME ["/app/data"]

CMD ["/app/start.sh"]