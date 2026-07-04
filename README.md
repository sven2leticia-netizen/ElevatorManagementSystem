# 电梯管理系统 EMS

EMS 是面向电梯维保公司内部管理的一期项目，包含 PC 管理端、小程序端和 Spring Boot 后端。

## 模块

| 目录 | 说明 |
| --- | --- |
| `ems-server` | Java 21 + Spring Boot 3.5.x 后端 |
| `ems-admin-web` | Vue 3 + TypeScript + Vite + Element Plus PC 管理端 |
| `ems-miniapp` | uni-app + Vue 3 维保人员小程序端 |
| `deploy` | 云服务器部署示例 |
| `docs` | 需求、技术选型、系统设计文档 |

## 本地验证

```bash
cd ems-server
./gradlew test
```

```bash
cd ems-server
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

```bash
cd ems-admin-web
npm run build
```

```bash
cd ems-miniapp
npm run build:mp-weixin
```

## 镜像构建

```bash
cd ems-server
./gradlew bootJar
docker build -t ems-server:latest .
```

```bash
cd ems-admin-web
npm run build
cd ..
docker build -f ems-admin-web/Dockerfile -t ems-admin-web:latest .
```

## 部署方向

生产环境按云服务器部署设计：

1. ECS/CVM 部署 Nginx 和后端 Docker 容器。
2. MySQL 使用云数据库。
3. Redis 使用云 Redis。
4. 维保、报修、维修照片使用云对象存储。
5. 全系统不使用地图 API，不申请小程序定位权限。
