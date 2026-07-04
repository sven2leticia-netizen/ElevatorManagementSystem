package com.ems.system.auth;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:ems_auth;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.flyway.enabled=true",
		"spring.flyway.locations=classpath:db/migration"
})
@AutoConfigureMockMvc
class AuthControllerIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void loginReturnsTokenForValidUser() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "username": "admin",
								  "password": "admin123"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code", equalTo("0")))
				.andExpect(jsonPath("$.data.accessToken", not(blankOrNullString())))
				.andExpect(jsonPath("$.data.user.username", equalTo("admin")))
				.andExpect(jsonPath("$.data.user.realName", equalTo("系统管理员")));
	}

	@Test
	void loginRejectsInvalidPassword() throws Exception {
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "username": "admin",
								  "password": "wrong-password"
								}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void profileReturnsCurrentUserForBearerToken() throws Exception {
		String loginResponse = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "username": "admin",
								  "password": "admin123"
								}
								"""))
				.andReturn()
				.getResponse()
				.getContentAsString();
		String token = loginResponse.split("\"accessToken\":\"")[1].split("\"")[0];

		mockMvc.perform(get("/api/auth/profile")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.code", equalTo("0")))
				.andExpect(jsonPath("$.data.username", equalTo("admin")))
				.andExpect(jsonPath("$.data.realName", equalTo("系统管理员")))
				.andExpect(jsonPath("$.data.roles[0]", equalTo("ADMIN")));
	}

	@Test
	void profileRejectsMissingToken() throws Exception {
		mockMvc.perform(get("/api/auth/profile"))
				.andExpect(status().isUnauthorized());
	}
}
