@echo off
chcp 65001 >nul
setlocal

echo ==========================================
echo   项目管理系统 - 服务器部署脚本
echo ==========================================

cd /d "%~dp0"

if "%1"=="" goto usage
if "%1"=="start" goto start
if "%1"=="stop" goto stop
if "%1"=="restart" goto restart
if "%1"=="build" goto build
if "%1"=="logs" goto logs
if "%1"=="status" goto status
if "%1"=="cleanup" goto cleanup
goto usage

:start
echo 启动服务...
docker-compose up -d
echo 服务已启动，访问地址: http://8.130.156.175
goto end

:stop
echo 停止服务...
docker-compose down
echo 服务已停止
goto end

:restart
echo 重启服务...
docker-compose down
docker-compose up -d
echo 服务已重启
goto end

:build
echo 构建镜像...
docker-compose build --no-cache
echo 镜像构建完成
goto end

:logs
docker-compose logs -f %2
goto end

:status
docker-compose ps
goto end

:cleanup
echo 清理未使用的资源...
docker-compose down -v
docker system prune -f
echo 清理完成
goto end

:usage
echo 用法: %0 {start^|stop^|restart^|build^|logs^|status^|cleanup}
echo.
echo 命令说明:
echo   start   - 启动所有服务
echo   stop    - 停止所有服务
echo   restart - 重启所有服务
echo   build   - 重新构建镜像
echo   logs    - 查看日志 (可选: logs backend/frontend/mysql)
echo   status  - 查看服务状态
echo   cleanup - 清理所有数据和未使用资源
goto end

:end
endlocal
