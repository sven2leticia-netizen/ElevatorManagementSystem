package com.ems.elevator;

import java.time.LocalDate;

public record ElevatorResponse(
		Long id,
		String elevatorCode,
		String elevatorName,
		Long customerId,
		Long projectId,
		String locationText,
		Long typeId,
		String brand,
		String model,
		String registerCode,
		String factoryCode,
		LocalDate commissionedDate,
		Integer maintenanceCycleDays,
		LocalDate nextMaintenanceDate,
		String status,
		String remark) {

	static ElevatorResponse from(Elevator elevator) {
		return new ElevatorResponse(
				elevator.getId(),
				elevator.getElevatorCode(),
				elevator.getElevatorName(),
				elevator.getCustomerId(),
				elevator.getProjectId(),
				elevator.getLocationText(),
				elevator.getTypeId(),
				elevator.getBrand(),
				elevator.getModel(),
				elevator.getRegisterCode(),
				elevator.getFactoryCode(),
				elevator.getCommissionedDate(),
				elevator.getMaintenanceCycleDays(),
				elevator.getNextMaintenanceDate(),
				elevator.getStatus(),
				elevator.getRemark());
	}
}
