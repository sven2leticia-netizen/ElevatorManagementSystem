# EMS 技术选型设计说明

正式技术选型文档已写入：

- `docs/technology/电梯管理系统技术选型文档.md`

## 已确认约束

1. 后端采用 Java / Spring Boot 体系。
2. PC 管理端采用 Vue 3 + TypeScript + Vite + Element Plus。
3. 小程序端采用 uni-app + Vue 3。
4. 部署方案按云服务器部署设计：阿里云/腾讯云等 ECS/CVM + 云数据库 + 云 Redis + 云对象存储。
5. 全系统不接入地图 API，不做地图展示、签到定位、位置采集、轨迹记录、电子围栏。

## 推荐架构

一期采用模块化单体：

1. 单个 Spring Boot 后端应用。
2. 内部按 system、customer、elevator、maintenance、fault、workorder、file、message、statistics 等模块划分。
3. PC 管理端和小程序端通过 REST API 访问后端。
4. MySQL 作为主数据存储。
5. Redis 作为缓存和登录辅助能力。
6. 文件存储通过适配层支持阿里云 OSS、腾讯云 COS、S3 兼容对象存储，本地仅用于开发联调。
7. 应用使用 Docker 镜像部署到云服务器，MySQL、Redis、对象存储使用云托管服务。

## 关键选型说明

1. Java 选择 21 LTS，优先稳定生态。
2. Spring Boot 一期推荐 3.5.x，暂不直接采用 4.x 作为生产首版。
3. Excel 推荐 Apache POI，不将已归档只读的 EasyExcel 作为核心依赖。
4. 一期定时任务采用 Spring Task + 数据库幂等控制，后续多实例可升级 Quartz JDBC 或分布式锁。
5. 对象存储以接口抽象，避免云厂商绑定。

## 后续步骤

1. 用户审阅技术选型文档。
2. 根据意见修订版本、部署方式或具体依赖。
3. 技术选型确认后，再进入详细设计和实施计划。
