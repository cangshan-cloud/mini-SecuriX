#!/bin/bash
# SecuriX 停止脚本
# 用法: bash stop.sh

echo "停止 SecuriX 服务..."

# 停止后端
BACKEND_PID=$(lsof -ti:8080 2>/dev/null || true)
if [ -n "$BACKEND_PID" ]; then
    kill -9 "$BACKEND_PID" 2>/dev/null
    echo "  后端已停止 ✓"
fi

# 停止前端
FRONTEND_PID=$(lsof -ti:5173 2>/dev/null || true)
if [ -n "$FRONTEND_PID" ]; then
    kill -9 "$FRONTEND_PID" 2>/dev/null
    echo "  前端已停止 ✓"
fi

echo "所有服务已停止（MySQL 容器保持运行）"
echo "如需停止 MySQL: docker-compose down"
