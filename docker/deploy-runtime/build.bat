@echo off
chcp 65001 >nul
setlocal

echo ==========================================
echo   项目管理系统 - 预打包脚本
echo ==========================================
echo.

cd /d "%~dp0.."

echo [1/2] 打包前端...
cd /d "%~dp0..\Frontend"
if not exist "node_modules" (
    echo 安装前端依赖...
    call npm install --registry=https://registry.npmmirror.com
)
echo 构建前端...
call npm run build
if %ERRORLEVEL% neq 0 (
    echo 前端打包失败！
    pause
    exit /b 1
)
echo 前端打包完成！
echo.

echo [2/2] 打包后端...
cd /d "%~dp0..\Backend"
echo 构建后端...
call mvn clean package -DskipTests
if %ERRORLEVEL% neq 0 (
    echo 后端打包失败！
    pause
    exit /b 1
)
echo 后端打包完成！
echo.

echo ==========================================
echo   打包完成！
echo ==========================================
echo.
echo 生成的文件：
echo   前端: Frontend\dist\
echo   后端: Backend\target\project-management-system-1.0.0.jar
echo.
echo 下一步：将以下文件上传到服务器
echo   - docker\deploy-runtime\ 目录
echo   - Frontend\dist\ 目录
echo   - Backend\target\*.jar 文件
echo   - project_management.sql
echo.

pause
