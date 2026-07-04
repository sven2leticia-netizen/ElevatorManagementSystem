package com.ems.system.auth;

import java.util.List;

public record LoginUser(Long id, String username, String realName, List<String> roles) {
}
