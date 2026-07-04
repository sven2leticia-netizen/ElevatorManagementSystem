package com.ems.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
		@NotBlank @Size(max = 64) String customerCode,
		@NotBlank @Size(max = 128) String customerName,
		@Size(max = 64) String creditCode,
		@Size(max = 64) String contactName,
		@Size(max = 32) String contactPhone,
		@Size(max = 255) String address,
		@NotBlank @Size(max = 32) String status,
		@Size(max = 500) String remark) {
}
