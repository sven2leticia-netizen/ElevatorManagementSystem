# EMS Master Data Backend Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build authenticated backend CRUD APIs for EMS master data: customers, projects, elevator types, elevators, and maintainer profiles.

**Architecture:** Keep the existing modular Spring Boot monolith. Add focused `customer`, `elevator`, and `maintainer` packages with Controller, Service, Mapper, entity, and DTO classes. Use Flyway for schema, MyBatis for database access, Bean Validation for request validation, and MockMvc integration tests against H2 in MySQL mode.

**Tech Stack:** Java 21, Spring Boot 3.5.3, Spring Security, MyBatis, Flyway, H2 for tests, JUnit 5, MockMvc.

---

## File Structure

- Modify: `ems-server/build.gradle` to add H2 test runtime.
- Modify: `ems-server/src/main/resources/db/migration/V202607031700__init_schema.sql` to replace the placeholder with the initial EMS business schema.
- Modify: `ems-server/src/main/java/com/ems/common/api/GlobalExceptionHandler.java` to handle business exceptions.
- Create: `ems-server/src/main/java/com/ems/common/api/BusinessException.java` for coded API errors.
- Create: `ems-server/src/main/java/com/ems/common/api/PageResponse.java` for paginated responses.
- Create: `ems-server/src/main/java/com/ems/common/api/PageQuery.java` for safe page offset/limit handling.
- Create: `ems-server/src/main/java/com/ems/customer/CustomerUnit.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerRequest.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerResponse.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerMapper.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerService.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerController.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectSite.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectRequest.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectResponse.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectMapper.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectService.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectController.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorType.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeRequest.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeResponse.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeMapper.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeService.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeController.java`
- Create: `ems-server/src/main/java/com/ems/elevator/Elevator.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorRequest.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorResponse.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorMapper.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorService.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorController.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerProfile.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerRequest.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerResponse.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerMapper.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerService.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerController.java`
- Create: `ems-server/src/test/java/com/ems/masterdata/MasterDataApiIntegrationTests.java` for authenticated CRUD behavior.

## Task 1: Add Shared API Error And Pagination Support

**Files:**
- Create: `ems-server/src/main/java/com/ems/common/api/BusinessException.java`
- Create: `ems-server/src/main/java/com/ems/common/api/PageResponse.java`
- Create: `ems-server/src/main/java/com/ems/common/api/PageQuery.java`
- Modify: `ems-server/src/main/java/com/ems/common/api/GlobalExceptionHandler.java`

- [ ] **Step 1: Write the failing controller-level test expectations**

Add assertions in Task 3 and Task 4 tests that expect duplicate-code errors to return HTTP 400 with `code = "30001"` and missing related data to return HTTP 400 with `code = "30002"`.

```java
.andExpect(status().isBadRequest())
.andExpect(jsonPath("$.code", equalTo("30001")));
```

- [ ] **Step 2: Create `BusinessException`**

```java
package com.ems.common.api;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

	private final String code;
	private final HttpStatus status;

	public BusinessException(String code, String message, HttpStatus status) {
		super(message);
		this.code = code;
		this.status = status;
	}

	public static BusinessException badRequest(String code, String message) {
		return new BusinessException(code, message, HttpStatus.BAD_REQUEST);
	}

	public static BusinessException notFound(String code, String message) {
		return new BusinessException(code, message, HttpStatus.NOT_FOUND);
	}

	public String code() {
		return code;
	}

	public HttpStatus status() {
		return status;
	}
}
```

- [ ] **Step 3: Create `PageResponse`**

```java
package com.ems.common.api;

import java.util.List;

public record PageResponse<T>(List<T> records, int pageNo, int pageSize, long total) {
}
```

- [ ] **Step 4: Create `PageQuery`**

```java
package com.ems.common.api;

public record PageQuery(int pageNo, int pageSize) {

	private static final int DEFAULT_PAGE_NO = 1;
	private static final int DEFAULT_PAGE_SIZE = 10;
	private static final int MAX_PAGE_SIZE = 100;

	public static PageQuery of(Integer pageNo, Integer pageSize) {
		int safePageNo = pageNo == null || pageNo < 1 ? DEFAULT_PAGE_NO : pageNo;
		int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
		return new PageQuery(safePageNo, safePageSize);
	}

	public int offset() {
		return (pageNo - 1) * pageSize;
	}
}
```

- [ ] **Step 5: Update `GlobalExceptionHandler`**

Add this handler:

```java
@ExceptionHandler(BusinessException.class)
ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException exception) {
	return ResponseEntity.status(exception.status())
			.body(ApiResponse.error(exception.code(), exception.getMessage()));
}
```

- [ ] **Step 6: Run existing tests**

Run: `cd ems-server && ./gradlew test`

Expected: existing tests pass.

## Task 2: Add Real Initial Schema And H2 Test Runtime

**Files:**
- Modify: `ems-server/build.gradle`
- Modify: `ems-server/src/main/resources/db/migration/V202607031700__init_schema.sql`

- [ ] **Step 1: Add H2 test dependency**

In `ems-server/build.gradle`, add:

```gradle
testRuntimeOnly 'com.h2database:h2'
```

- [ ] **Step 2: Replace placeholder migration with real schema**

Use MySQL-compatible DDL with H2-compatible syntax:

```sql
create table if not exists customer_unit (
    id bigint auto_increment primary key,
    customer_code varchar(64) not null,
    customer_name varchar(128) not null,
    credit_code varchar(64),
    contact_name varchar(64),
    contact_phone varchar(32),
    address varchar(255),
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_customer_code_deleted unique (customer_code, deleted)
);

create table if not exists project_site (
    id bigint auto_increment primary key,
    customer_id bigint not null,
    project_code varchar(64) not null,
    project_name varchar(128) not null,
    address varchar(255),
    contact_name varchar(64),
    contact_phone varchar(32),
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_project_code_deleted unique (project_code, deleted)
);

create index idx_project_customer on project_site (customer_id, deleted);
create index idx_project_name on project_site (project_name);

create table if not exists elevator_type (
    id bigint auto_increment primary key,
    type_code varchar(64) not null,
    type_name varchar(64) not null,
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_elevator_type_code_deleted unique (type_code, deleted)
);

create table if not exists elevator (
    id bigint auto_increment primary key,
    elevator_code varchar(64) not null,
    elevator_name varchar(128) not null,
    customer_id bigint not null,
    project_id bigint not null,
    location_text varchar(255),
    type_id bigint not null,
    brand varchar(64),
    model varchar(64),
    register_code varchar(128),
    factory_code varchar(128),
    commissioned_date date,
    maintenance_cycle_days int not null,
    next_maintenance_date date,
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_elevator_code_deleted unique (elevator_code, deleted)
);

create index idx_elevator_customer_project on elevator (customer_id, project_id, deleted);
create index idx_elevator_type_status on elevator (type_id, status, deleted);

create table if not exists maintainer_profile (
    id bigint auto_increment primary key,
    user_id bigint,
    employee_no varchar(64) not null,
    real_name varchar(64) not null,
    mobile varchar(32),
    team_name varchar(64),
    certificate_no varchar(128),
    skill_tags varchar(255),
    status varchar(32) not null,
    remark varchar(500),
    created_by bigint,
    created_at datetime not null default current_timestamp,
    updated_by bigint,
    updated_at datetime not null default current_timestamp,
    deleted tinyint not null default 0,
    constraint uk_maintainer_employee_no_deleted unique (employee_no, deleted)
);
```

- [ ] **Step 3: Run backend tests**

Run: `cd ems-server && ./gradlew test`

Expected: existing tests pass and Flyway syntax is not used by existing excluded-data-source tests yet.

## Task 3: Implement Customer And Project APIs

**Files:**
- Create: `ems-server/src/main/java/com/ems/customer/CustomerUnit.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerRequest.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerResponse.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerMapper.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerService.java`
- Create: `ems-server/src/main/java/com/ems/customer/CustomerController.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectSite.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectRequest.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectResponse.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectMapper.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectService.java`
- Create: `ems-server/src/main/java/com/ems/customer/ProjectController.java`
- Test: `ems-server/src/test/java/com/ems/masterdata/MasterDataApiIntegrationTests.java`

- [ ] **Step 1: Write failing tests**

Cover:

```java
@Test
void customerCrudFiltersDeletedRows() throws Exception {
	String token = loginToken();
	long id = createCustomer(token, "CUS001", "东方花园物业");

	mockMvc.perform(get("/api/admin/customers").header("Authorization", bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.total", equalTo(1)))
			.andExpect(jsonPath("$.data.records[0].customerCode", equalTo("CUS001")));

	mockMvc.perform(delete("/api/admin/customers/{id}", id).header("Authorization", bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.code", equalTo("0")));

	mockMvc.perform(get("/api/admin/customers").header("Authorization", bearer(token)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.total", equalTo(0)));
}
```

Also cover duplicate customer code and project creation with a missing customer.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd ems-server && ./gradlew test --tests com.ems.masterdata.MasterDataApiIntegrationTests`

Expected: FAIL because customer and project controllers do not exist.

- [ ] **Step 3: Implement customer and project code**

Use MyBatis annotations for CRUD queries. Services must:

```java
if (mapper.existsByCode(request.customerCode(), excludedId)) {
	throw BusinessException.badRequest("30001", "客户编码已存在");
}
```

Project service must validate customer existence:

```java
if (!customerMapper.existsById(request.customerId())) {
	throw BusinessException.badRequest("30002", "客户不存在或已删除");
}
```

Delete customer must reject existing child data:

```java
if (projectMapper.countByCustomerId(id) > 0) {
	throw BusinessException.badRequest("30004", "存在下级项目，不能删除");
}
```

- [ ] **Step 4: Run customer/project tests**

Run: `cd ems-server && ./gradlew test --tests com.ems.masterdata.MasterDataApiIntegrationTests`

Expected: customer and project API tests pass.

## Task 4: Implement Elevator Type And Elevator APIs

**Files:**
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorType.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeRequest.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeResponse.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeMapper.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeService.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorTypeController.java`
- Create: `ems-server/src/main/java/com/ems/elevator/Elevator.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorRequest.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorResponse.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorMapper.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorService.java`
- Create: `ems-server/src/main/java/com/ems/elevator/ElevatorController.java`
- Test: `ems-server/src/test/java/com/ems/masterdata/MasterDataApiIntegrationTests.java`

- [ ] **Step 1: Write failing tests**

Cover:

```java
@Test
void elevatorRequiresExistingCustomerProjectAndType() throws Exception {
	String token = loginToken();
	mockMvc.perform(post("/api/admin/elevators")
					.header("Authorization", bearer(token))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "elevatorCode": "ELV404",
							  "elevatorName": "1号梯",
							  "customerId": 999,
							  "projectId": 999,
							  "typeId": 999,
							  "maintenanceCycleDays": 15,
							  "status": "NORMAL"
							}
							"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code", equalTo("30002")));
}
```

Also cover successful elevator type creation, elevator creation, duplicate elevator code, and invalid `maintenanceCycleDays = 0`.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd ems-server && ./gradlew test --tests com.ems.masterdata.MasterDataApiIntegrationTests`

Expected: FAIL because elevator controllers do not exist.

- [ ] **Step 3: Implement elevator type and elevator code**

Services must reject duplicate codes, missing relationships, and invalid maintenance cycle:

```java
if (request.maintenanceCycleDays() == null || request.maintenanceCycleDays() <= 0) {
	throw BusinessException.badRequest("10001", "维保周期必须大于 0");
}
```

Delete elevator type must reject existing elevators:

```java
if (elevatorMapper.countByTypeId(id) > 0) {
	throw BusinessException.badRequest("30004", "存在关联电梯，不能删除");
}
```

- [ ] **Step 4: Run elevator tests**

Run: `cd ems-server && ./gradlew test --tests com.ems.masterdata.MasterDataApiIntegrationTests`

Expected: customer, project, elevator type, and elevator tests pass.

## Task 5: Implement Maintainer APIs

**Files:**
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerProfile.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerRequest.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerResponse.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerMapper.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerService.java`
- Create: `ems-server/src/main/java/com/ems/maintainer/MaintainerController.java`
- Test: `ems-server/src/test/java/com/ems/masterdata/MasterDataApiIntegrationTests.java`

- [ ] **Step 1: Write failing tests**

Cover:

```java
@Test
void maintainerCrudAllowsEmptyUserId() throws Exception {
	String token = loginToken();
	mockMvc.perform(post("/api/admin/maintainers")
					.header("Authorization", bearer(token))
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "employeeNo": "M001",
							  "realName": "李维保",
							  "mobile": "13800000000",
							  "teamName": "一班",
							  "status": "ENABLED"
							}
							"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.employeeNo", equalTo("M001")))
			.andExpect(jsonPath("$.data.realName", equalTo("李维保")));
}
```

Also cover duplicate employee number and deleted maintainers not appearing in lists.

- [ ] **Step 2: Run tests to verify failure**

Run: `cd ems-server && ./gradlew test --tests com.ems.masterdata.MasterDataApiIntegrationTests`

Expected: FAIL because maintainer controller does not exist.

- [ ] **Step 3: Implement maintainer code**

The request must allow `userId` to be omitted:

```java
public record MaintainerRequest(
		Long userId,
		@NotBlank @Size(max = 64) String employeeNo,
		@NotBlank @Size(max = 64) String realName,
		@Size(max = 32) String mobile,
		@Size(max = 64) String teamName,
		@Size(max = 128) String certificateNo,
		@Size(max = 255) String skillTags,
		@NotBlank @Size(max = 32) String status,
		@Size(max = 500) String remark) {
}
```

- [ ] **Step 4: Run maintainer tests**

Run: `cd ems-server && ./gradlew test --tests com.ems.masterdata.MasterDataApiIntegrationTests`

Expected: all master data API tests pass.

## Task 6: Full Verification

**Files:**
- Modify only files needed to fix verification failures.

- [ ] **Step 1: Run full backend test suite**

Run: `cd ems-server && ./gradlew test`

Expected: all tests pass.

- [ ] **Step 2: Run admin web build as regression check**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

- [ ] **Step 3: Run miniapp build as regression check**

Run: `cd ems-miniapp && npm run build:mp-weixin`

Expected: build exits 0.

- [ ] **Step 4: Summarize implementation**

Report changed backend files, API coverage, and verification results. Note that no git commit was created if the workspace is still not a git repository.
