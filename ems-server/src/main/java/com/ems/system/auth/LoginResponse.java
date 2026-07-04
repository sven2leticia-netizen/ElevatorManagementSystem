package com.ems.system.auth;

public record LoginResponse(String accessToken, long expiresIn, LoginUser user) {
}
