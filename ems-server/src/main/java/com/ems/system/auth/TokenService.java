package com.ems.system.auth;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

	private static final String HMAC_ALGORITHM = "HmacSHA256";

	private final ObjectMapper objectMapper;
	private final byte[] secret;

	TokenService(ObjectMapper objectMapper,
			@Value("${ems.security.jwt-secret:ems-dev-secret-change-me}") String secret) {
		this.objectMapper = objectMapper;
		this.secret = secret.getBytes(StandardCharsets.UTF_8);
	}

	String createToken(String username, List<String> roles) {
		Instant now = Instant.now();
		String header = encodeJson(Map.of("alg", "HS256", "typ", "JWT"));
		String payload = encodeJson(Map.of(
				"sub", username,
				"roles", roles,
				"iat", now.getEpochSecond(),
				"exp", now.plusSeconds(7200).getEpochSecond()));
		String signature = sign(header + "." + payload);
		return header + "." + payload + "." + signature;
	}

	public Optional<AuthenticatedUser> parse(String token) {
		String[] parts = token.split("\\.");
		if (parts.length != 3) {
			return Optional.empty();
		}
		String signedValue = parts[0] + "." + parts[1];
		if (!sign(signedValue).equals(parts[2])) {
			return Optional.empty();
		}
		try {
			byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
			Map<String, Object> payload = objectMapper.readValue(payloadBytes, new TypeReference<>() {
			});
			long expiresAt = ((Number) payload.get("exp")).longValue();
			if (Instant.now().getEpochSecond() >= expiresAt) {
				return Optional.empty();
			}
			String username = String.valueOf(payload.get("sub"));
			@SuppressWarnings("unchecked")
			List<String> roles = ((List<Object>) payload.get("roles")).stream()
					.map(String::valueOf)
					.toList();
			return Optional.of(new AuthenticatedUser(username, roles));
		}
		catch (Exception exception) {
			return Optional.empty();
		}
	}

	private String encodeJson(Map<String, ?> value) {
		try {
			return Base64.getUrlEncoder().withoutPadding()
					.encodeToString(objectMapper.writeValueAsBytes(value));
		}
		catch (JsonProcessingException exception) {
			throw new IllegalStateException("Unable to create token", exception);
		}
	}

	private String sign(String value) {
		try {
			Mac mac = Mac.getInstance(HMAC_ALGORITHM);
			mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
			byte[] signature = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
			return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
		}
		catch (Exception exception) {
			throw new IllegalStateException("Unable to sign token", exception);
		}
	}
}
