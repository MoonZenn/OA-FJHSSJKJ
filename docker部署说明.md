# 宝塔面板部署指南

## 服务器信息
- 服务器IP: `http://8.130.156.175`
- 管理面板: 宝塔面板

---

## 一、本地预打包

### 1. 执行打包脚本

**Windows:**
```cmd
cd docker\deploy-runtime
build.bat
```

**Linux/Mac:**
```bash
cd docker/deploy-runtime
chmod +x build.sh
./build.sh
```

### 2. 打包完成后生成的文件
- `Frontend/dist/` - 前端静态文件
- `Backend/target/project-management-system-1.0.0.jar` - 后端JAR包

---

## 二、上传文件到服务器

### 需要上传的文件

将以下文件上传到服务器 `/www/wwwroot/pms/` 目录：

```
/www/wwwroot/pms/
├── docker-compose.yml
├── Dockerfile.backend
├── Dockerfile.frontend
├── nginx.conf
├── default.conf
├── application-prod.yml
├── deploy.sh
├── init.sql                    # 重命名自 project_management.sql
├── dist/                       # 前端打包文件
│   ├── index.html
│   ├── static/
│   └── ...
└── backend.jar                 # 后端JAR包
```

### 上传方式

**方式1: 宝塔文件管理**
1. 登录宝塔面板
2. 点击「文件」菜单
3. 进入 `/www/wwwroot/` 目录
4. 创建 `pms` 目录
5. 上传所有文件

**方式2: SCP命令**
```bash
# 在本地执行
scp -r docker/deploy-runtime/* root@8.130.156.175:/www/wwwroot/pms/
scp -r Frontend/dist root@8.130.156.175:/www/wwwroot/pms/
scp Backend/target/project-management-system-1.0.0.jar root@8.130.156.175:/www/wwwroot/pms/backend.jar
scp project_management.sql root@8.130.156.175:/www/wwwroot/pms/init.sql
```

---

## 三、宝塔面板配置

### 1. 安装 Docker

1. 登录宝塔面板
2. 点击「软件商店」
3. 搜索「Docker管理器」
4. 点击「安装」

### 2. 开放端口

1. 点击「安全」菜单
2. 放行以下端口：
   - `80` - 前端访问
   - `8080` - 后端API（可选，一般不对外开放）
   - `3306` - MySQL（可选，一般不对外开放）

---

## 四、服务器部署

### 1. SSH 登录服务器

```bash
ssh root@8.130.156.175
```

### 2. 进入部署目录

```bash
cd /www/wwwroot/pms
```

### 3. 设置脚本权限

```bash
chmod +x deploy.sh
```

### 4. 构建并启动服务

```bash
# 构建镜像
./deploy.sh build

# 启动服务
./deploy.sh start
```

### 5. 查看服务状态

```bash
./deploy.sh status
```

---

## 五、常用命令

| 命令 | 说明 |
|------|------|
| `./deploy.sh start` | 启动所有服务 |
| `./deploy.sh stop` | 停止所有服务 |
| `./deploy.sh restart` | 重启所有服务 |
| `./deploy.sh build` | 重新构建镜像 |
| `./deploy.sh logs` | 查看所有日志 |
| `./deploy.sh logs backend` | 查看后端日志 |
| `./deploy.sh logs frontend` | 查看前端日志 |
| `./deploy.sh logs mysql` | 查看数据库日志 |
| `./deploy.sh status` | 查看服务状态 |
| `./deploy.sh cleanup` | 清理所有数据 |

---

## 六、访问地址

部署完成后，通过以下地址访问：

- **前端页面**: http://8.130.156.175
- **后端API**: http://8.130.156.175/api
- **Swagger文档**: http://8.130.156.175/api/swagger-ui.html

---

## 七、数据库信息

| 配置项 | 值 |
|--------|-----|
| 主机 | mysql (容器内) 或 8.130.156.175:3306 (外部) |
| 数据库 | project_management |
| 用户名 | PMS_root |
| 密码 | 123456 |

**注意**: 生产环境请修改 `docker-compose.yml` 中的数据库密码！

---

## 八、宝塔面板 Docker 管理

### 查看容器状态
1. 宝塔面板 → Docker管理器
2. 点击「容器列表」
3. 可以看到 `pms-mysql`、`pms-backend`、`pms-frontend` 三个容器

### 查看容器日志
1. Docker管理器 → 容器列表
2. 点击对应容器的「日志」按钮

### 重启单个服务
```bash
docker restart pms-frontend  # 重启前端
docker restart pms-backend   # 重启后端
docker restart pms-mysql     # 重启数据库
```

---

## 九、更新部署

当有新版本需要更新时：

### 1. 本地重新打包
```bash
./build.sh
```

### 2. 上传新文件到服务器
```bash
scp -r Frontend/dist root@8.130.156.175:/www/wwwroot/pms/
scp Backend/target/project-management-system-1.0.0.jar root@8.130.156.175:/www/wwwroot/pms/backend.jar
```

### 3. 服务器重新构建并重启
```bash
cd /www/wwwroot/pms
./deploy.sh build
./deploy.sh restart
```

---

## 十、常见问题

### 1. 端口被占用
```bash
# 查看端口占用
netstat -tlnp | grep -E '80|8080|3306'

# 如果80端口被占用，可以修改 docker-compose.yml 中的端口映射
# 例如改为 "8081:80"
```

### 2. 容器启动失败
```bash
# 查看容器日志
docker logs pms-backend
docker logs pms-frontend
docker logs pms-mysql
```

### 3. 数据库连接失败
```bash
# 检查 MySQL 是否启动
docker exec -it pms-mysql mysql -uroot -ppms_root_password_2024

# 检查网络
docker network inspect deploy-runtime_pms-network
```

### 4. 前端页面空白
检查后端API是否正常：
```bash
curl http://localhost:8080/api/health
```

### 5. 文件上传成功但无法下载

**问题现象**：可以正常上传文件，但点击下载没有反应或报错。

**问题原因**：前端代码中文件下载URL硬编码了 `http://localhost:8080`，在生产环境（Docker部署）中无法访问。

**解决方案**：
1. 修改前端下载逻辑，使用相对路径：
   ```javascript
   // src/views/document/Category.vue
   getDownloadUrl(doc) {
     return doc.fileUrl  // 如 /files/xxx.jpg
   }
   ```
2. 简化下载方式，直接使用 `<a>` 标签下载：
   ```javascript
   handleDownload(doc) {
     const url = this.getDownloadUrl(doc)
     const a = document.createElement('a')
     a.href = url
     a.download = doc.name
     document.body.appendChild(a)
     a.click()
     document.body.removeChild(a)
   }
   ```
3. 重新构建前端并部署：
   ```bash
   npm run build
   # 上传 dist/ 到服务器并重启
   ./deploy.sh build
   ./deploy.sh restart
   ```

**相关配置说明**：
- Nginx 已将 `/files/` 路径代理到后端静态资源
- Spring Security 已放行 `/files/**` 路径
- `WebMvcConfig` 将 `/files/**` 映射到文件系统

---

## 十一、文件存储说明

### 文件存储位置

上传的文件通过 Docker 卷持久化存储：

| 环境 | 实际路径 |
|------|---------|
| Docker 容器内 | `/app/files/` |
| 数据库中存储的 URL | `/files/xxx.jpg` 或 `messages/xxx.pdf` |
| Docker 卷（宿主机） | `/var/lib/docker/volumes/pms_backend_files/_data` |

### 查看宿主机上的文件

```bash
# 查看卷信息（找到 Mountpoint）
docker volume inspect pms_backend_files

# 直接查看文件
ls -la /var/lib/docker/volumes/pms_backend_files/_data/
ls -la /var/lib/docker/volumes/pms_backend_files/_data/messages/

# 进入容器查看
docker exec -it pms-backend sh
ls -la /app/files/
```

### 使用固定路径存储文件

默认使用 Docker 命名卷，路径由 Docker 自动管理。如需指定固定路径，修改 `docker-compose.yml`：

```yaml
services:
  backend:
    volumes:
      # 命名卷（默认，Docker自动管理路径）
      # - backend_files:/app/files
      
      # 绑定挂载（指定固定路径）
      - /opt/pms-files:/app/files
```

改完后重新部署：
```bash
docker-compose down
docker-compose up -d
```

### 两种挂载方式对比

| 方式 | 配置写法 | 路径谁决定 | 适合场景 |
|------|---------|-----------|---------|
| 命名卷 | `backend_files:/app/files` | Docker 自动分配 | 简单、省心 |
| 绑定挂载 | `/opt/pms-files:/app/files` | 你自己指定 | 需要直接管理文件 |

---

## 十二、安全建议

1. **修改默认密码**: 修改 `docker-compose.yml` 中的数据库密码
2. **配置防火墙**: 宝塔面板 → 安全，只开放必要端口 (80)
3. **定期备份**:
```bash
# 备份数据库
docker exec pms-mysql mysqldump -uroot -ppms_root_password_2024 project_management > /www/backup/pms_$(date +%Y%m%d).sql

# 备份文件
docker cp pms-backend:/app/files /www/backup/files_$(date +%Y%m%d)
```

---

## 十三、Redis 缓存配置

### 缓存架构

系统使用 Redis 作为缓存层，提升高并发场景下的读取性能：

```
用户请求 → Nginx → Spring Boot → Redis缓存 → (未命中) → MySQL数据库
```

### 已缓存的模块

| 模块 | 缓存键 | 过期时间 | 清理时机 |
|------|--------|---------|---------|
| 公告未读列表 | `announcement:unread:{userId}` | 3分钟 | 标记已读时清理 |
| 系统公告列表 | `notice:list` | 3分钟 | 增删改时清理 |
| 用户通知 | `notification:unread:{userId}` | 3分钟 | 标记已读/发送通知时清理 |
| 任务列表 | `task:list:project:{sql}` | 5分钟 | 增删改时清理 |
| 项目成员 | `projectMember:list:project:{sql}` | 10分钟 | 增删改时清理 |
| 文档分类 | `documentCategory:list` | 10分钟 | 增删改时清理 |

### 不缓存的模块（数据一致性要求高）

- **金额相关**：预算、成本、付款、采购
- **审批状态**：审批流程、状态变更
- **文件上传**：文件元数据、文件内容

### Redis 配置

**docker-compose.yml**：
```yaml
redis:
  image: redis:7-alpine
  container_name: pms-redis
  restart: always
  command: redis-server --requirepass pms_redis_2024 --maxmemory 256mb --maxmemory-policy allkeys-lru
  ports:
    - "6379:6379"
  volumes:
    - redis_data:/data
```

**application-prod.yml**：
```yaml
spring:
  redis:
    host: redis
    port: 6379
    password: pms_redis_2024
    timeout: 3000
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 2
        max-wait: 3000ms
```

### 连接池配置

**HikariCP（数据库连接池）**：
```yaml
spring:
  datasource:
    hikari:
      minimum-idle: 5
      maximum-pool-size: 10
      idle-timeout: 600000
      max-lifetime: 1800000
      connection-timeout: 30000
      pool-name: PMS-HikariPool
      connection-test-query: SELECT 1
```

### 查看 Redis 状态

```bash
# 进入 Redis 容器
docker exec -it pms-redis redis-cli -a pms_redis_2024

# 查看所有键
KEYS *

# 查看缓存命中率
INFO stats

# 查看内存使用
INFO memory
```

---

## 十四、Docker Compose 配置

`docker-compose.yml` 完整配置（包含 Redis 缓存）：

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: pms-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: "123456"
      MYSQL_DATABASE: project_management
      MYSQL_USER: PMS_root
      MYSQL_PASSWORD: "123456"
      MYSQL_CHARACTER_SET_SERVER: utf8mb4
      MYSQL_COLLATION_SERVER: utf8mb4_general_ci
      TZ: Asia/Shanghai
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql:ro
    command: --default-authentication-plugin=mysql_native_password --character-set-server=utf8mb4 --collation-server=utf8mb4_general_ci
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-u", "root", "-p123456"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - pms-network

  redis:
    image: redis:7-alpine
    container_name: pms-redis
    restart: always
    command: redis-server --requirepass pms_redis_2024 --maxmemory 256mb --maxmemory-policy allkeys-lru
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - pms-network

  backend:
    build:
      context: .
      dockerfile: Dockerfile.backend
    container_name: pms-backend
    restart: always
    environment:
      SPRING_PROFILES_ACTIVE: prod
      TZ: Asia/Shanghai
    ports:
      - "8080:8080"
    volumes:
      - backend_files:/app/files
      - ./application-prod.yml:/app/config/application-prod.yml:ro
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_started
    networks:
      - pms-network

  frontend:
    build:
      context: .
      dockerfile: Dockerfile.frontend
    container_name: pms-frontend
    restart: always
    ports:
      - "80:80"
    depends_on:
      - backend
    networks:
      - pms-network

volumes:
  mysql_data:
    driver: local
  backend_files:
    driver: local
  redis_data:
    driver: local

networks:
  pms-network:
    driver: bridge
```

**端口说明：**

| 服务 | 容器端口 | 宿主机端口 | 说明 |
|------|---------|-----------|------|
| MySQL | 3306 | 3306 | 数据库访问 |
| Redis | 6379 | 6379 | 缓存服务（仅容器内访问） |
| 后端 | 8080 | 8080 | API 接口 |
| 前端 | 80 | 80 | Web 页面 |

**服务依赖关系：**

```
前端 (80) → 后端 (8080) → Redis (6379)
                      → MySQL (3306)
```

---

## 十五、性能优化配置

### 15.1 数据库连接池 (HikariCP)

生产环境优化配置（`application-prod.yml`）：

```yaml
spring:
  datasource:
    hikari:
      minimum-idle: 5              # 最小空闲连接数
      maximum-pool-size: 10        # 最大连接数（4GB内存建议10）
      idle-timeout: 600000         # 空闲超时10分钟
      max-lifetime: 1800000       # 最大生命周期30分钟
      connection-timeout: 30000    # 连接超时30秒
      pool-name: PMS-HikariPool   # 连接池名称
      connection-test-query: SELECT 1  # 连接测试查询
```

### 15.2 Redis 缓存配置

```yaml
spring:
  redis:
    host: redis                    # 容器内服务名
    port: 6379
    password: pms_redis_2024
    timeout: 3000                 # 连接超时3秒
    lettuce:
      pool:
        max-active: 8             # 最大连接数
        max-idle: 8                # 最大空闲连接
        min-idle: 2                # 最小空闲连接
        max-wait: 3000ms          # 最大等待时间
```

### 15.3 缓存策略

| 数据类型 | 缓存时间 | 清理策略 |
|---------|---------|---------|
| 公告列表 | 3分钟 | 发布/编辑时清理 |
| 通知列表 | 3分钟 | 发送/读取时清理 |
| 任务列表 | 5分钟 | 增删改时清理 |
| 项目成员 | 10分钟 | 增删改时清理 |
| 文档分类 | 10分钟 | 增删改时清理 |

### 15.4 不缓存的数据

为保证数据一致性，以下数据不进入缓存：
- 金额相关：预算、成本、付款、采购
- 审批状态：审批流程、状态变更
- 文件上传：文件元数据

---

## 十六、运维监控命令

### 16.1 查看所有容器状态

```bash
docker ps
```

### 16.2 查看服务日志

```bash
# 查看所有服务日志
docker-compose logs -f

# 查看后端日志
docker logs -f pms-backend

# 查看Redis日志
docker logs -f pms-redis

# 查看MySQL日志
docker logs -f pms-mysql

# 查看前端日志
docker logs -f pms-frontend
```

### 16.3 Redis 运维

```bash
# 进入Redis容器
docker exec -it pms-redis redis-cli -a pms_redis_2024

# 查看所有缓存键
KEYS *

# 查看缓存命中率
INFO stats

# 查看内存使用
INFO memory

# 清除所有缓存（谨慎操作）
FLUSHALL
```

### 16.4 数据库运维

```bash
# 进入MySQL容器
docker exec -it pms-mysql mysql -uroot -p123456

# 备份数据库
docker exec pms-mysql mysqldump -uroot -p123456 project_management > /www/backup/pms_$(date +%Y%m%d).sql

# 恢复数据库
docker exec -i pms-mysql mysql -uroot -p123456 project_management < /www/backup/pms_20240521.sql
```

### 16.5 重启服务

```bash
# 重启所有服务
docker-compose restart

# 重启后端（代码更新后）
docker-compose restart backend

# 重启Redis
docker-compose restart redis

# 强制重建并启动
docker-compose up -d --build
```

---

## 十七、文件目录结构

```
/www/wwwroot/pms/
├── docker-compose.yml      # Docker Compose 配置
├── Dockerfile.backend      # 后端镜像配置
├── Dockerfile.frontend     # 前端镜像配置
├── nginx.conf              # Nginx 主配置
├── default.conf            # Nginx 站点配置
├── application-prod.yml    # 后端生产环境配置
├── deploy.sh               # 部署脚本
├── init.sql                # 数据库初始化脚本
├── dist/                   # 前端静态文件
│   ├── index.html
│   ├── favicon.ico
│   ├── static/
│   │   ├── js/
│   │   ├── css/
│   │   └── ...
│   └── ...
└── backend.jar             # 后端JAR包
```
