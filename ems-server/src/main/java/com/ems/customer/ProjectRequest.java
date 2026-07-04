package com.ems.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
		@NotNull Long customerId,
		@NotBlank @Size(max = 64) String projectCode,
		@NotBlank @Size(max = 128) String projectName,
		@Size(max = 255) String address,
		@Size(max = 64) String contactName,
		@Size(max = 32) String contactPhone,
		@NotBlank @Size(max = 32) String status,
		@Size(max = 500) String remark) {
}
