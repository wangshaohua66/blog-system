#!/bin/bash

echo "======================================"
echo "  博客管理系统 - 本地运行脚本"
echo "======================================"
echo ""

# 检查Java是否安装
if ! command -v java &> /dev/null; then
    echo "错误: Java未安装，请先安装Java 17+"
    exit 1
fi

# 检查Node.js是否安装
if ! command -v node &> /dev/null; then
    echo "错误: Node.js未安装，请先安装Node.js"
    exit 1
fi

# 停止已占用的端口
echo "清理端口..."
lsof -ti:8080 | xargs kill -9 2>/dev/null || true
lsof -ti:3000 | xargs kill -9 2>/dev/null || true

echo ""
echo "步骤1: 编译后端..."
cd backend
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "后端编译失败！"
    exit 1
fi

echo ""
echo "步骤2: 启动后端服务（端口8080）..."
java -jar target/blog-backend-1.0.0.jar > ../backend.log 2>&1 &
BACKEND_PID=$!
echo "后端进程PID: $BACKEND_PID"

echo "等待后端启动..."
sleep 10

# 检查后端是否启动成功
if curl -s http://localhost:8080/api/blogs > /dev/null; then
    echo "✓ 后端启动成功"
else
    echo "✗ 后端启动失败，请查看backend.log日志"
    kill $BACKEND_PID 2>/dev/null
    exit 1
fi

echo ""
echo "步骤3: 安装前端依赖..."
cd ../frontend
if [ ! -d "node_modules" ]; then
    npm install
fi

echo ""
echo "步骤4: 启动前端服务（端口3000）..."
npm run dev > ../frontend.log 2>&1 &
FRONTEND_PID=$!
echo "前端进程PID: $FRONTEND_PID"

echo ""
echo "======================================"
echo "  博客系统启动成功！"
echo "======================================"
echo ""
echo "前端地址: http://localhost:3000"
echo "后端API:  http://localhost:8080/api"
echo ""
echo "进程ID:"
echo "  后端: $BACKEND_PID"
echo "  前端: $FRONTEND_PID"
echo ""
echo "按 Ctrl+C 停止所有服务"
echo ""

# 捕获退出信号
trap "kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; echo ''; echo '服务已停止'; exit" INT TERM

# 等待用户中断
wait
