package com.ems.customer;

public record CustomerResponse(
		Long id,
		String customerCode,
		String customerName,
		String creditCode,
		String contactName,
		String contactPhone,
		String address,
		String status,
		String remark) {

	static CustomerResponse from(CustomerUnit customer) {
		return new CustomerResponse(
				customer.getId(),
				customer.getCustomerCode(),
				customer.getCustomerName(),
				customer.getCreditCode(),
				customer.getContactName(),
				customer.getContactPhone(),
				customer.getAddress(),
				customer.getStatus(),
				customer.getRemark());
	}
}
