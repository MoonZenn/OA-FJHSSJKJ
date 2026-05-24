#!/bin/bash

echo "=========================================="
echo "  项目管理系统 - 服务器部署脚本"
echo "=========================================="

cd "$(dirname "$0")"

case "$1" in
    start)
        echo "启动服务..."
        docker-compose up -d
        echo "服务已启动，访问地址: http://8.130.156.175"
        ;;
    stop)
        echo "停止服务..."
        docker-compose down
        echo "服务已停止"
        ;;
    restart)
        echo "重启服务..."
        docker-compose down
        docker-compose up -d
        echo "服务已重启"
        ;;
    build)
        echo "构建镜像..."
        docker-compose build --no-cache
        echo "镜像构建完成"
        ;;
    logs)
        docker-compose logs -f ${2:-}
        ;;
    status)
        docker-compose ps
        ;;
    cleanup)
        echo "清理未使用的资源..."
        docker-compose down -v
        docker system prune -f
        echo "清理完成"
        ;;
    *)
        echo "用法: $0 {start|stop|restart|build|logs|status|cleanup}"
        echo ""
        echo "命令说明:"
        echo "  start   - 启动所有服务"
        echo "  stop    - 停止所有服务"
        echo "  restart - 重启所有服务"
        echo "  build   - 重新构建镜像"
        echo "  logs    - 查看日志 (可选: logs backend/frontend/mysql)"
        echo "  status  - 查看服务状态"
        echo "  cleanup - 清理所有数据和未使用资源"
        exit 1
        ;;
esac
