package com.ems.system.auth;

import java.util.List;

import com.ems.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

	private final AuthService authService;

	AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/login")
	ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		return ApiResponse.success(authService.login(request));
	}

	@GetMapping("/profile")
	ApiResponse<LoginUser> profile(@AuthenticationPrincipal AuthenticatedUser user) {
		return ApiResponse.success(authService.profile(user.username()));
	}

	@GetMapping("/menus")
	ApiResponse<List<MenuItem>> menus(@AuthenticationPrincipal AuthenticatedUser user) {
		return ApiResponse.success(authService.menus(user.username()));
	}
}
