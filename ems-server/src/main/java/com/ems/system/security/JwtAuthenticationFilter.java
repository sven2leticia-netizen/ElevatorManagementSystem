package com.ems.system.security;

import java.io.IOException;

import com.ems.system.auth.TokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final TokenService tokenService;

	JwtAuthenticationFilter(TokenService tokenService) {
		this.tokenService = tokenService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String authorization = request.getHeader("Authorization");
		if (authorization != null && authorization.startsWith("Bearer ")) {
			tokenService.parse(authorization.substring(7))
					.ifPresent(user -> SecurityContextHolder.getContext().setAuthentication(
							new UsernamePasswordAuthenticationToken(user, null,
									user.roles().stream()
											.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
											.toList())));
		}
		filterChain.doFilter(request, response);
	}
}
