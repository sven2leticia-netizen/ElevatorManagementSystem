package com.ems.system.auth;

import java.util.List;

public record AuthenticatedUser(String username, List<String> roles) {
}
