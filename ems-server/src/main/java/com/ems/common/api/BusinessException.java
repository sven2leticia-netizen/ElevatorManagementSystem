package com.ems.common.api;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {

	private final String code;
	private final HttpStatus status;

	public BusinessException(String code, String message, HttpStatus status) {
		super(message);
		this.code = code;
		this.status = status;
	}

	public static BusinessException badRequest(String code, String message) {
		return new BusinessException(code, message, HttpStatus.BAD_REQUEST);
	}

	public static BusinessException notFound(String code, String message) {
		return new BusinessException(code, message, HttpStatus.NOT_FOUND);
	}

	public String code() {
		return code;
	}

	public HttpStatus status() {
		return status;
	}
}
