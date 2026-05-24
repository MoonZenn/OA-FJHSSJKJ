#!/bin/bash

echo "=========================================="
echo "  项目管理系统 - 预打包脚本"
echo "=========================================="
echo

cd "$(dirname "$0")/.."

echo "[1/2] 打包前端..."
cd Frontend
if [ ! -d "node_modules" ]; then
    echo "安装前端依赖..."
    npm install --registry=https://registry.npmmirror.com
fi
echo "构建前端..."
npm run build
if [ $? -ne 0 ]; then
    echo "前端打包失败！"
    exit 1
fi
echo "前端打包完成！"
echo

echo "[2/2] 打包后端..."
cd ../Backend
echo "构建后端..."
mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    echo "后端打包失败！"
    exit 1
fi
echo "后端打包完成！"
echo

echo "=========================================="
echo "  打包完成！"
echo "=========================================="
echo
echo "生成的文件："
echo "  前端: Frontend/dist/"
echo "  后端: Backend/target/project-management-system-1.0.0.jar"
echo
echo "下一步：将以下文件上传到服务器"
echo "  - docker/deploy-runtime/ 目录"
echo "  - Frontend/dist/ 目录"
echo "  - Backend/target/*.jar 文件"
echo "  - project_management.sql"
echo
