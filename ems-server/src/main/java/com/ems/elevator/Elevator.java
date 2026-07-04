package com.ems.elevator;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Elevator {

	private Long id;
	private String elevatorCode;
	private String elevatorName;
	private Long customerId;
	private Long projectId;
	private String locationText;
	private Long typeId;
	private String brand;
	private String model;
	private String registerCode;
	private String factoryCode;
	private LocalDate commissionedDate;
	private Integer maintenanceCycleDays;
	private LocalDate nextMaintenanceDate;
	private String status;
	private String remark;
	private Long createdBy;
	private LocalDateTime createdAt;
	private Long updatedBy;
	private LocalDateTime updatedAt;
	private Integer deleted;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getElevatorCode() {
		return elevatorCode;
	}

	public void setElevatorCode(String elevatorCode) {
		this.elevatorCode = elevatorCode;
	}

	public String getElevatorName() {
		return elevatorName;
	}

	public void setElevatorName(String elevatorName) {
		this.elevatorName = elevatorName;
	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public Long getProjectId() {
		return projectId;
	}

	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}

	public String getLocationText() {
		return locationText;
	}

	public void setLocationText(String locationText) {
		this.locationText = locationText;
	}

	public Long getTypeId() {
		return typeId;
	}

	public void setTypeId(Long typeId) {
		this.typeId = typeId;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public String getRegisterCode() {
		return registerCode;
	}

	public void setRegisterCode(String registerCode) {
		this.registerCode = registerCode;
	}

	public String getFactoryCode() {
		return factoryCode;
	}

	public void setFactoryCode(String factoryCode) {
		this.factoryCode = factoryCode;
	}

	public LocalDate getCommissionedDate() {
		return commissionedDate;
	}

	public void setCommissionedDate(LocalDate commissionedDate) {
		this.commissionedDate = commissionedDate;
	}

	public Integer getMaintenanceCycleDays() {
		return maintenanceCycleDays;
	}

	public void setMaintenanceCycleDays(Integer maintenanceCycleDays) {
		this.maintenanceCycleDays = maintenanceCycleDays;
	}

	public LocalDate getNextMaintenanceDate() {
		return nextMaintenanceDate;
	}

	public void setNextMaintenanceDate(LocalDate nextMaintenanceDate) {
		this.nextMaintenanceDate = nextMaintenanceDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Long getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Long createdBy) {
		this.createdBy = createdBy;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Long getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(Long updatedBy) {
		this.updatedBy = updatedBy;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Integer getDeleted() {
		return deleted;
	}

	public void setDeleted(Integer deleted) {
		this.deleted = deleted;
	}
}
