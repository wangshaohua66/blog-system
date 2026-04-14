#!/bin/bash

echo "======================================"
echo "  Docker 网络诊断"
echo "======================================"
echo ""

# 1. 检查 Docker 是否运行
echo "1. Docker 状态:"
docker info >/dev/null 2>&1 && echo "   ✓ Docker 正在运行" || echo "   ✗ Docker 未运行"

# 2. 检查当前镜像源配置
echo ""
echo "2. 当前镜像源配置:"
if [ -f ~/Library/Group\ Containers/group.com.docker/settings.json ]; then
    grep -A 5 "registry-mirrors" ~/Library/Group\ Containers/group.com.docker/settings.json 2>/dev/null || echo "   未配置镜像源"
else
    echo "   配置文件不存在"
fi

# 3. 测试网络连接
echo ""
echo "3. 测试 Docker Hub 连接:"
timeout 5 docker pull hello-world >/dev/null 2>&1 && echo "   ✓ 可以访问 Docker Hub" || echo "   ✗ 无法访问 Docker Hub"

# 4. 检查 Dockerfile
echo ""
echo "4. Dockerfile 中的镜像源:"
grep "^FROM" /Users/paul/github/blog-system/Dockerfile

echo ""
echo "======================================"
echo "  建议操作"
echo "======================================"
echo "1. 在 Docker Desktop 中配置可用的镜像加速器"
echo "2. 重启 Docker Desktop"
echo "3. 重新运行构建命令"