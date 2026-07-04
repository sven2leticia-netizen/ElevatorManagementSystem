package com.ems.maintainer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MaintainerRequest(
		Long userId,
		@NotBlank @Size(max = 64) String employeeNo,
		@NotBlank @Size(max = 64) String realName,
		@Size(max = 32) String mobile,
		@Size(max = 64) String teamName,
		@Size(max = 128) String certificateNo,
		@Size(max = 255) String skillTags,
		@NotBlank @Size(max = 32) String status,
		@Size(max = 500) String remark) {
}
