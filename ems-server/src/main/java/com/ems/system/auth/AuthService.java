package com.ems.system.auth;

import java.util.List;

public interface AuthService {

	LoginResponse login(LoginRequest request);

	LoginUser profile(String username);

	List<MenuItem> menus(String username);
}
