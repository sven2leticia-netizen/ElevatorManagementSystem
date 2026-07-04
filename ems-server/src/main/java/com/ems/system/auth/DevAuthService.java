package com.ems.system.auth;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class DevAuthService implements AuthService {

	private final Map<String, DevUser> users;
	private final TokenService tokenService;
	private final PasswordEncoder passwordEncoder;

	DevAuthService(TokenService tokenService, PasswordEncoder passwordEncoder) {
		this.tokenService = tokenService;
		this.passwordEncoder = passwordEncoder;
		this.users = Map.of(
				"admin", new DevUser(1L, "admin", "系统管理员",
						passwordEncoder.encode("admin123"), List.of("ADMIN")));
	}

	@Override
	public LoginResponse login(LoginRequest request) {
		DevUser user = Optional.ofNullable(users.get(request.username()))
				.filter(candidate -> passwordEncoder.matches(request.password(), candidate.passwordHash()))
				.orElseThrow(() -> new BadCredentialsException("Bad credentials"));

		String token = tokenService.createToken(user.username(), user.roles());
		return new LoginResponse(token, 7200L,
				new LoginUser(user.id(), user.username(), user.realName(), user.roles()));
	}

	@Override
	public LoginUser profile(String username) {
		DevUser user = Optional.ofNullable(users.get(username))
				.orElseThrow(() -> new UsernameNotFoundException(username));
		return new LoginUser(user.id(), user.username(), user.realName(), user.roles());
	}

	@Override
	public List<MenuItem> menus(String username) {
		profile(username);
		return List.of(
				new MenuItem("首页看板", "/dashboard", "statistics:overview"),
				new MenuItem("客户单位", "/customers", "customer:list"),
				new MenuItem("电梯档案", "/elevators", "elevator:list"),
				new MenuItem("维保任务", "/maintenance/tasks", "maintenance:task:list"));
	}

	private record DevUser(Long id, String username, String realName, String passwordHash, List<String> roles) {
	}
}
