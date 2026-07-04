# EMS 系统设计说明

正式系统设计文档已写入：

- `docs/design/电梯管理系统系统设计文档.md`

## 设计输入

1. 用户需求文档：`docs/requirements/电梯管理系统用户需求文档.md`
2. 技术选型文档：`docs/technology/电梯管理系统技术选型文档.md`
3. 云部署开发影响说明：`docs/对开发的影响.md`

## 设计结论

1. 一期采用模块化单体后端，内部按 system、customer、elevator、maintenance、fault、workorder、file、message、statistics 划分模块。
2. PC 管理端采用 Vue 3 + TypeScript + Vite + Element Plus。
3. 小程序端采用 uni-app + Vue 3 + TypeScript。
4. 后端采用 Java 21 LTS + Spring Boot 3.5.x + Spring Security + JWT + RBAC。
5. 生产部署采用云服务器 ECS/CVM + 云数据库 MySQL + 云 Redis + 云对象存储。
6. 文件存储通过 `FileStorageService` 抽象，生产使用 OSS/COS/S3，本地仅用于开发。
7. 一期无审核流程，任务提交后直接完成归档。
8. 全系统不接入地图 API，不申请小程序定位权限，不采集经纬度。

## 一期默认假设

1. 使用 EMS 自有账号体系。
2. PC 使用账号密码登录。
3. 小程序维保人员使用账号或手机号 + 密码登录。
4. 电梯维保周期按电梯档案配置。
5. 一期按单后端实例部署，定时任务用 Spring Task + 数据库幂等控制。

## 后续步骤

1. 用户审阅系统设计文档。
2. 根据意见修订表结构、接口或流程。
3. 系统设计确认后，可进入项目脚手架和实施计划阶段。

