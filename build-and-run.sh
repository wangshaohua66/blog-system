#!/bin/bash

echo "======================================"
echo "  博客管理系统 - Docker构建脚本"
echo "======================================"
echo ""

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

# 检查Docker是否运行
if ! docker info &> /dev/null; then
    echo "错误: Docker未运行，请先启动Docker"
    exit 1
fi

echo "步骤1: 构建Docker镜像..."
docker build -t blog-system .

if [ $? -ne 0 ]; then
    echo ""
    echo "======================================"
    echo "  Docker构建失败！"
    echo "======================================"
    echo ""
    echo "可能的原因："
    echo "1. 网络连接问题，无法下载Docker镜像"
    echo "2. Docker服务未正常运行"
    echo ""
    echo "解决方案："
    echo "1. 检查网络连接"
    echo "2. 重启Docker Desktop"
    echo "3. 尝试使用本地运行方式（见README.md）"
    echo ""
    exit 1
fi

echo ""
echo "======================================"
echo "  Docker镜像构建成功！"
echo "======================================"
echo ""
echo "步骤2: 启动容器..."
docker-compose up -d

if [ $? -eq 0 ]; then
    echo ""
    echo "======================================"
    echo "  博客系统启动成功！"
    echo "======================================"
    echo ""
    echo "访问地址: http://localhost"
    echo ""
    echo "常用命令："
    echo "  查看日志: docker-compose logs -f"
    echo "  停止服务: docker-compose down"
    echo "  重启服务: docker-compose restart"
    echo ""
else
    echo ""
    echo "======================================"
    echo "  容器启动失败！"
    echo "======================================"
    echo ""
    echo "请使用以下命令查看日志："
    echo "  docker-compose logs"
    echo ""
fi
