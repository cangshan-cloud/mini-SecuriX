#!/bin/bash
# SecuriX 一键启动脚本
# 用法: bash start.sh

set -e

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "======================================"
echo "  SecuriX 证券交易系统 - 启动中..."
echo "======================================"

# 1. 启动 MySQL (Docker/OrbStack)
echo ""
echo "[1/3] 启动 MySQL 数据库..."
cd "$PROJECT_DIR"
if docker ps --format '{{.Names}}' | grep -q "securix-mysql-1"; then
    echo "  MySQL 容器已在运行"
else
    docker-compose up -d
    echo "  等待 MySQL 初始化..."
    sleep 10
fi

# 2. 启动后端
echo ""
echo "[2/3] 启动后端 (Spring Boot)..."
BACKEND_PID=$(lsof -ti:8080 2>/dev/null || true)
if [ -n "$BACKEND_PID" ]; then
    echo "  端口 8080 已被占用 (PID: $BACKEND_PID)，正在清理..."
    kill -9 "$BACKEND_PID" 2>/dev/null || true
    sleep 2
fi
cd "$PROJECT_DIR/backend"
nohup mvn spring-boot:run > /tmp/securix-backend.log 2>&1 &
echo "  等待后端启动..."
sleep 25

# 检查后端是否启动成功
if curl -s "http://localhost:8080/api/stock/info?stkCode=000001" | grep -q "SUCCESS"; then
    echo "  后端启动成功 ✓"
else
    echo "  后端启动可能失败，请检查 /tmp/securix-backend.log"
fi

# 3. 启动前端
echo ""
echo "[3/3] 启动前端 (Vite)..."
FRONTEND_PID=$(lsof -ti:5173 2>/dev/null || true)
if [ -n "$FRONTEND_PID" ]; then
    echo "  端口 5173 已被占用 (PID: $FRONTEND_PID)，正在清理..."
    kill -9 "$FRONTEND_PID" 2>/dev/null || true
    sleep 2
fi
cd "$PROJECT_DIR/frontend"
nohup npm run dev > /tmp/securix-frontend.log 2>&1 &
sleep 5

# 检查前端是否启动成功
if curl -s "http://localhost:5173" | grep -q "SecuriX"; then
    echo "  前端启动成功 ✓"
else
    echo "  前端启动可能失败，请检查 /tmp/securix-frontend.log"
fi

echo ""
echo "======================================"
echo "  所有服务已启动！"
echo "======================================"
echo ""
echo "  前端地址:  http://localhost:5173"
echo "  后端地址:  http://localhost:8080"
echo ""
echo "  日志文件:"
echo "    后端: /tmp/securix-backend.log"
echo "    前端: /tmp/securix-frontend.log"
echo ""
echo "  停止服务: bash stop.sh"
echo "======================================"
