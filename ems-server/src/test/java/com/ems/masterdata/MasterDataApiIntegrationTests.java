package com.ems.masterdata;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:ems_masterdata;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.flyway.enabled=true",
		"spring.flyway.locations=classpath:db/migration"
})
@AutoConfigureMockMvc
class MasterDataApiIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void unauthenticatedAdminRequestIsRejected() throws Exception {
		mockMvc.perform(get("/api/admin/customers"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void customerCrudFiltersDeletedRows() throws Exception {
		String token = loginToken();
		long id = createCustomer(token, "CUS001", "东方花园物业");

		mockMvc.perform(get("/api/admin/customers?keyword=CUS001").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.total", greaterThan(0)))
				.andExpect(jsonPath("$.data.records[0].customerCode", equalTo("CUS001")));

		mockMvc.perform(put("/api/admin/customers/{id}", id)
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerCode": "CUS001",
								  "customerName": "东方花园物业更新",
								  "contactName": "王经理",
								  "contactPhone": "13900000000",
								  "address": "上海市浦东新区",
								  "status": "ENABLED",
								  "remark": "重点客户"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.customerName", equalTo("东方花园物业更新")));

		mockMvc.perform(delete("/api/admin/customers/{id}", id).header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code", equalTo("0")));

		mockMvc.perform(get("/api/admin/customers?keyword=CUS001").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.total", equalTo(0)));
	}

	@Test
	void duplicateCustomerCodeIsRejected() throws Exception {
		String token = loginToken();
		createCustomer(token, "CUS002", "重复编码物业");

		mockMvc.perform(post("/api/admin/customers")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerCode": "CUS002",
								  "customerName": "重复编码物业二",
								  "status": "ENABLED"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code", equalTo("30001")));
	}

	@Test
	void projectRequiresExistingCustomer() throws Exception {
		String token = loginToken();

		mockMvc.perform(post("/api/admin/projects")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerId": 999999,
								  "projectCode": "PRJ404",
								  "projectName": "不存在客户项目",
								  "status": "ENABLED"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code", equalTo("30002")));
	}

	@Test
	void projectCrudUsesCustomerRelation() throws Exception {
		String token = loginToken();
		long customerId = createCustomer(token, "CUS003", "项目关联物业");
		long projectId = createProject(token, customerId, "PRJ001", "东方花园一期");

		mockMvc.perform(get("/api/admin/projects?keyword=东方花园").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.total", greaterThan(0)))
				.andExpect(jsonPath("$.data.records[0].projectCode", equalTo("PRJ001")));

		mockMvc.perform(delete("/api/admin/projects/{id}", projectId).header("Authorization", bearer(token)))
				.andExpect(status().isOk());
	}

	@Test
	void elevatorTypeAndElevatorCrud() throws Exception {
		String token = loginToken();
		long customerId = createCustomer(token, "CUS004", "电梯物业");
		long projectId = createProject(token, customerId, "PRJ002", "电梯项目");
		long typeId = createElevatorType(token, "TYPE001", "曳引驱动乘客电梯");
		long elevatorId = createElevator(token, customerId, projectId, typeId, "ELV001");

		mockMvc.perform(get("/api/admin/elevators?keyword=ELV001").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.total", greaterThan(0)))
				.andExpect(jsonPath("$.data.records[0].elevatorCode", equalTo("ELV001")))
				.andExpect(jsonPath("$.data.records[0].locationText", equalTo("1号楼1单元")));

		mockMvc.perform(delete("/api/admin/elevators/{id}", elevatorId).header("Authorization", bearer(token)))
				.andExpect(status().isOk());
	}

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
								  "customerId": 999999,
								  "projectId": 999999,
								  "typeId": 999999,
								  "maintenanceCycleDays": 15,
								  "status": "NORMAL"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code", equalTo("30002")));
	}

	@Test
	void elevatorRejectsNonPositiveMaintenanceCycle() throws Exception {
		String token = loginToken();
		long customerId = createCustomer(token, "CUS005", "维保周期物业");
		long projectId = createProject(token, customerId, "PRJ003", "维保周期项目");
		long typeId = createElevatorType(token, "TYPE002", "自动扶梯");

		mockMvc.perform(post("/api/admin/elevators")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "elevatorCode": "ELV002",
								  "elevatorName": "2号梯",
								  "customerId": %d,
								  "projectId": %d,
								  "typeId": %d,
								  "maintenanceCycleDays": 0,
								  "status": "NORMAL"
								}
								""".formatted(customerId, projectId, typeId)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code", equalTo("10001")));
	}

	@Test
	void maintainerCrudAllowsEmptyUserIdAndFiltersDeletedRows() throws Exception {
		String token = loginToken();
		long id = createMaintainer(token, "M001", "李维保");

		mockMvc.perform(get("/api/admin/maintainers?keyword=李维保").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.total", greaterThan(0)))
				.andExpect(jsonPath("$.data.records[0].employeeNo", equalTo("M001")))
				.andExpect(jsonPath("$.data.records[0].realName", equalTo("李维保")));

		mockMvc.perform(delete("/api/admin/maintainers/{id}", id).header("Authorization", bearer(token)))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/admin/maintainers?keyword=M001").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.total", equalTo(0)));
	}

	@Test
	void duplicateEmployeeNoIsRejected() throws Exception {
		String token = loginToken();
		createMaintainer(token, "M002", "张维保");

		mockMvc.perform(post("/api/admin/maintainers")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "employeeNo": "M002",
								  "realName": "张维保二",
								  "status": "ENABLED"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code", equalTo("30001")));
	}

	private String loginToken() throws Exception {
		String response = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "username": "admin",
								  "password": "admin123"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.accessToken", not(blankOrNullString())))
				.andReturn()
				.getResponse()
				.getContentAsString();
		return objectMapper.readTree(response).path("data").path("accessToken").asText();
	}

	private long createCustomer(String token, String customerCode, String customerName) throws Exception {
		String response = mockMvc.perform(post("/api/admin/customers")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerCode": "%s",
								  "customerName": "%s",
								  "contactName": "王经理",
								  "contactPhone": "13900000000",
								  "address": "上海市浦东新区",
								  "status": "ENABLED"
								}
								""".formatted(customerCode, customerName)))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return dataId(response);
	}

	private long createProject(String token, long customerId, String projectCode, String projectName) throws Exception {
		String response = mockMvc.perform(post("/api/admin/projects")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerId": %d,
								  "projectCode": "%s",
								  "projectName": "%s",
								  "address": "上海市浦东新区",
								  "contactName": "赵主管",
								  "contactPhone": "13800000000",
								  "status": "ENABLED"
								}
								""".formatted(customerId, projectCode, projectName)))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return dataId(response);
	}

	private long createElevatorType(String token, String typeCode, String typeName) throws Exception {
		String response = mockMvc.perform(post("/api/admin/elevator-types")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "typeCode": "%s",
								  "typeName": "%s",
								  "status": "ENABLED"
								}
								""".formatted(typeCode, typeName)))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return dataId(response);
	}

	private long createElevator(String token, long customerId, long projectId, long typeId, String elevatorCode)
			throws Exception {
		String response = mockMvc.perform(post("/api/admin/elevators")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "elevatorCode": "%s",
								  "elevatorName": "1号梯",
								  "customerId": %d,
								  "projectId": %d,
								  "locationText": "1号楼1单元",
								  "typeId": %d,
								  "brand": "通力",
								  "model": "KONE-3000",
								  "registerCode": "REG-%s",
								  "factoryCode": "FAC-%s",
								  "commissionedDate": "2024-01-01",
								  "maintenanceCycleDays": 15,
								  "nextMaintenanceDate": "2026-07-15",
								  "status": "NORMAL"
								}
								""".formatted(elevatorCode, customerId, projectId, typeId, elevatorCode, elevatorCode)))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return dataId(response);
	}

	private long createMaintainer(String token, String employeeNo, String realName) throws Exception {
		String response = mockMvc.perform(post("/api/admin/maintainers")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "employeeNo": "%s",
								  "realName": "%s",
								  "mobile": "13800000000",
								  "teamName": "一班",
								  "certificateNo": "CERT-%s",
								  "skillTags": "曳引,扶梯",
								  "status": "ENABLED"
								}
								""".formatted(employeeNo, realName, employeeNo)))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		return dataId(response);
	}

	private long dataId(String response) throws Exception {
		JsonNode root = objectMapper.readTree(response);
		return root.path("data").path("id").asLong();
	}

	private String bearer(String token) {
		return "Bearer " + token;
	}
}
