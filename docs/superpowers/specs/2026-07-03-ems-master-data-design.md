# EMS 基础资料后端设计

## 背景

系统设计文档第 16 节建议在登录认证之后开发客户、项目、电梯、维保人员基础资料。当前项目已经具备 Spring Boot 后端脚手架、统一响应、异常处理、JWT 认证骨架、PC 登录页和首页骨架，但数据库迁移仍是占位表，基础业务表和后台 CRUD API 尚未实现。

本设计用于指导下一步开发：先完成基础资料后端能力，为后续维保模板、任务派发、故障报修和前端联调提供稳定数据基础。

## 范围

本轮实现以下后端能力：

1. 客户单位管理。
2. 项目/小区/楼宇管理。
3. 电梯类型管理。
4. 电梯档案管理。
5. 维保人员资料管理。

本轮不实现以下能力：

1. PC 管理端业务页面。
2. 小程序端业务页面。
3. 文件上传和对象存储。
4. 维保模板、维保任务、定时生成、Excel 导入。
5. 故障报修、维修工单、消息提醒、统计看板。
6. 完整用户、角色、菜单后台管理。

## 推荐方案

采用基础资料后端优先方案：先落库表、DTO、Mapper、Service、Controller、校验和集成测试。这样后续 PC 管理端、小程序端和业务流程可以基于真实 API 联调。

对比方案：

1. 只补数据库表：速度快，但没有可联调 API，业务价值有限。
2. 先做一个端到端页面：可见成果更快，但客户、项目、电梯、维保人员依赖尚未稳定，容易返工。
3. 基础资料后端优先：工作量适中，能为后续模块形成稳定边界，本轮采用此方案。

## 后端模块

新增模块包：

| 模块 | 包名 | 职责 |
| --- | --- | --- |
| customer | `com.ems.customer` | 客户单位、项目/楼宇 |
| elevator | `com.ems.elevator` | 电梯类型、电梯档案 |
| maintainer | `com.ems.maintainer` | 维保人员资料 |

每个模块采用轻量分层：

| 层级 | 职责 |
| --- | --- |
| Controller | 暴露 `/api/admin/...` 接口，接收请求并返回 `ApiResponse` |
| Service | 执行业务校验、逻辑删除、关联校验、重复编码校验 |
| Mapper | 使用 MyBatis 注解或 XML 访问数据库 |
| DTO | 请求、响应、分页查询参数 |

优先保持当前项目的简单风格，不引入额外框架或复杂抽象。

## 数据表

新增真实 Flyway 迁移，至少包含以下表。当前项目迁移仍是占位表且未进入生产使用时，可以将占位迁移改为真实初始 schema；如果某个环境已经执行过占位迁移，则追加新的迁移文件创建业务表。

1. `customer_unit`
2. `project_site`
3. `elevator_type`
4. `elevator`
5. `maintainer_profile`

所有业务表包含通用字段：

| 字段 | 说明 |
| --- | --- |
| `id` | 主键 |
| `created_by` | 创建人 |
| `created_at` | 创建时间 |
| `updated_by` | 更新人 |
| `updated_at` | 更新时间 |
| `deleted` | 逻辑删除标识，0 未删除，1 已删除 |

索引和约束：

1. `customer_unit.customer_code` 在未删除数据中唯一。
2. `project_site.project_code` 在未删除数据中唯一。
3. `elevator_type.type_code` 在未删除数据中唯一。
4. `elevator.elevator_code` 在未删除数据中唯一。
5. `maintainer_profile.employee_no` 在未删除数据中唯一。
6. 项目按 `customer_id` 建索引。
7. 电梯按 `customer_id`、`project_id`、`type_id`、`status` 建常用查询索引。

MySQL 的唯一约束需要结合 `deleted` 字段，例如 `(customer_code, deleted)`，以允许逻辑删除后重建同编码数据。

## 接口

接口均要求认证，沿用 `/api/admin` 前缀。

### 客户单位

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/customers` | 分页查询客户 |
| GET | `/api/admin/customers/{id}` | 查询客户详情 |
| POST | `/api/admin/customers` | 新增客户 |
| PUT | `/api/admin/customers/{id}` | 修改客户 |
| DELETE | `/api/admin/customers/{id}` | 逻辑删除客户 |

### 项目/楼宇

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/projects` | 分页查询项目 |
| GET | `/api/admin/projects/{id}` | 查询项目详情 |
| POST | `/api/admin/projects` | 新增项目 |
| PUT | `/api/admin/projects/{id}` | 修改项目 |
| DELETE | `/api/admin/projects/{id}` | 逻辑删除项目 |

### 电梯类型

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/elevator-types` | 查询电梯类型列表 |
| GET | `/api/admin/elevator-types/{id}` | 查询电梯类型详情 |
| POST | `/api/admin/elevator-types` | 新增电梯类型 |
| PUT | `/api/admin/elevator-types/{id}` | 修改电梯类型 |
| DELETE | `/api/admin/elevator-types/{id}` | 逻辑删除电梯类型 |

### 电梯档案

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/elevators` | 分页查询电梯 |
| GET | `/api/admin/elevators/{id}` | 查询电梯详情 |
| POST | `/api/admin/elevators` | 新增电梯 |
| PUT | `/api/admin/elevators/{id}` | 修改电梯 |
| DELETE | `/api/admin/elevators/{id}` | 逻辑删除电梯 |

### 维保人员

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/maintainers` | 分页查询维保人员 |
| GET | `/api/admin/maintainers/{id}` | 查询维保人员详情 |
| POST | `/api/admin/maintainers` | 新增维保人员资料 |
| PUT | `/api/admin/maintainers/{id}` | 修改维保人员资料 |
| DELETE | `/api/admin/maintainers/{id}` | 逻辑删除维保人员资料 |

维保人员与 `sys_user` 的完整生命周期后续由系统管理模块实现。由于当前认证服务仍是开发内存用户，本轮 `user_id` 允许为空，只保存人员资料本身，不做用户存在性校验，也不扩展完整用户表管理。后续系统管理模块落地后，再支持维保人员绑定登录账号。

## 请求和响应

分页查询统一返回：

```json
{
  "records": [],
  "pageNo": 1,
  "pageSize": 10,
  "total": 0
}
```

列表查询参数至少支持：

1. `pageNo`
2. `pageSize`
3. 名称关键字，例如 `keyword`
4. 状态，例如 `status`

写入接口使用 Bean Validation 校验必填字段、长度和基础格式。所有业务错误继续通过现有全局异常机制返回统一错误响应。

## 业务规则

1. 新增和修改时校验编码不能与未删除数据重复。
2. 删除为逻辑删除，不物理删除业务数据。
3. 查询默认只返回 `deleted = 0` 的数据。
4. 新增项目时，`customer_id` 必须指向未删除客户。
5. 新增电梯时，`customer_id`、`project_id`、`type_id` 必须指向未删除数据。
6. 电梯的 `location_text` 只保存文字位置，不保存经纬度。
7. `maintenance_cycle_days` 必须为正数。
8. 状态字段按系统设计文档使用字符串枚举，不在数据库中使用外键枚举表。
9. 删除客户、项目、电梯类型时，本轮采用保守策略：如果存在未删除下级数据，则拒绝删除，避免产生悬挂引用。

## 错误处理

基础资料错误使用 `30000-39999` 范围：

| 错误码 | 说明 |
| --- | --- |
| `30001` | 编码已存在 |
| `30002` | 关联数据不存在或已删除 |
| `30003` | 数据不存在或已删除 |
| `30004` | 存在下级数据，不能删除 |

状态码策略：

1. 参数校验错误返回 400。
2. 未认证仍返回 401。
3. 业务校验错误返回 400，并携带业务错误码。
4. 查询不存在返回 404 或业务错误响应，实施阶段按现有异常处理风格统一。

## 测试

后端测试重点：

1. 客户新增、分页查询、详情、修改、逻辑删除。
2. 重复客户编码被拒绝。
3. 项目新增时必须关联存在的客户。
4. 电梯新增时必须关联存在的客户、项目、电梯类型。
5. 电梯维保周期必须大于 0。
6. 删除客户时，如果存在未删除项目或电梯，应拒绝删除。
7. 删除后的数据不出现在默认列表中。
8. 未认证请求访问 `/api/admin/...` 返回 401。

优先使用 Spring Boot + MockMvc 集成测试覆盖 API 行为。数据库层可使用测试环境自动配置或内存数据库替代；如果 MySQL 方言影响 Flyway 语法，则测试中按当前项目惯例排除数据源相关自动配置的测试只覆盖非数据库行为，另补 Mapper/Service 层可运行测试。

## 实施边界

本轮开发完成后，应能通过后端测试，并具备可供 PC 管理端调用的基础资料 API。前端页面、维保业务和文件服务在后续规格与计划中单独推进。
