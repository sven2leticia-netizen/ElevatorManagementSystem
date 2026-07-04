package com.ems.elevator;

public record ElevatorTypeResponse(
		Long id,
		String typeCode,
		String typeName,
		String status,
		String remark) {

	static ElevatorTypeResponse from(ElevatorType type) {
		return new ElevatorTypeResponse(
				type.getId(),
				type.getTypeCode(),
				type.getTypeName(),
				type.getStatus(),
				type.getRemark());
	}
}
