package com.ems.elevator;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ElevatorTypeRequest(
		@NotBlank @Size(max = 64) String typeCode,
		@NotBlank @Size(max = 64) String typeName,
		@NotBlank @Size(max = 32) String status,
		@Size(max = 500) String remark) {
}
