package com.ems.common;

import java.util.Map;

import com.ems.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class HealthController {

	@GetMapping("/api/health")
	ApiResponse<Map<String, String>> health() {
		return ApiResponse.success(Map.of(
				"status", "UP",
				"service", "ems-server"));
	}
}
