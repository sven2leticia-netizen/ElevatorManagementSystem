package com.ems.customer;

public record ProjectResponse(
		Long id,
		Long customerId,
		String projectCode,
		String projectName,
		String address,
		String contactName,
		String contactPhone,
		String status,
		String remark) {

	static ProjectResponse from(ProjectSite project) {
		return new ProjectResponse(
				project.getId(),
				project.getCustomerId(),
				project.getProjectCode(),
				project.getProjectName(),
				project.getAddress(),
				project.getContactName(),
				project.getContactPhone(),
				project.getStatus(),
				project.getRemark());
	}
}
