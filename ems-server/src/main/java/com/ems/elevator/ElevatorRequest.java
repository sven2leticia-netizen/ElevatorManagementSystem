package com.ems.elevator;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ElevatorRequest(
		@NotBlank @Size(max = 64) String elevatorCode,
		@NotBlank @Size(max = 128) String elevatorName,
		@NotNull Long customerId,
		@NotNull Long projectId,
		@Size(max = 255) String locationText,
		@NotNull Long typeId,
		@Size(max = 64) String brand,
		@Size(max = 64) String model,
		@Size(max = 128) String registerCode,
		@Size(max = 128) String factoryCode,
		LocalDate commissionedDate,
		@NotNull Integer maintenanceCycleDays,
		LocalDate nextMaintenanceDate,
		@NotBlank @Size(max = 32) String status,
		@Size(max = 500) String remark) {
}
