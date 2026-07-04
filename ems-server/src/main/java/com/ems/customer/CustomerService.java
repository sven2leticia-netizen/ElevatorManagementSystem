package com.ems.customer;

import java.util.List;

import com.ems.common.api.BusinessException;
import com.ems.common.api.PageQuery;
import com.ems.common.api.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

	private final CustomerMapper customerMapper;
	private final ProjectMapper projectMapper;

	public CustomerService(CustomerMapper customerMapper, ProjectMapper projectMapper) {
		this.customerMapper = customerMapper;
		this.projectMapper = projectMapper;
	}

	public PageResponse<CustomerResponse> search(String keyword, String status, Integer pageNo, Integer pageSize) {
		PageQuery page = PageQuery.of(pageNo, pageSize);
		List<CustomerResponse> records = customerMapper.search(keyword, status, page.pageSize(), page.offset())
				.stream()
				.map(CustomerResponse::from)
				.toList();
		long total = customerMapper.count(keyword, status);
		return new PageResponse<>(records, page.pageNo(), page.pageSize(), total);
	}

	public CustomerResponse get(Long id) {
		return CustomerResponse.from(requireCustomer(id));
	}

	@Transactional
	public CustomerResponse create(CustomerRequest request) {
		ensureCodeAvailable(request.customerCode(), null);
		CustomerUnit customer = toEntity(new CustomerUnit(), request);
		customerMapper.insert(customer);
		return get(customer.getId());
	}

	@Transactional
	public CustomerResponse update(Long id, CustomerRequest request) {
		requireCustomer(id);
		ensureCodeAvailable(request.customerCode(), id);
		CustomerUnit customer = toEntity(new CustomerUnit(), request);
		customer.setId(id);
		if (customerMapper.update(customer) == 0) {
			throw BusinessException.notFound("30003", "客户不存在或已删除");
		}
		return get(id);
	}

	@Transactional
	public void delete(Long id) {
		requireCustomer(id);
		if (projectMapper.countByCustomerId(id) > 0) {
			throw BusinessException.badRequest("30004", "存在下级项目，不能删除");
		}
		if (customerMapper.softDelete(id) == 0) {
			throw BusinessException.notFound("30003", "客户不存在或已删除");
		}
	}

	public boolean exists(Long id) {
		return id != null && customerMapper.findById(id) != null;
	}

	private CustomerUnit requireCustomer(Long id) {
		CustomerUnit customer = customerMapper.findById(id);
		if (customer == null) {
			throw BusinessException.notFound("30003", "客户不存在或已删除");
		}
		return customer;
	}

	private void ensureCodeAvailable(String customerCode, Long excludedId) {
		if (customerMapper.countByCode(customerCode, excludedId) > 0) {
			throw BusinessException.badRequest("30001", "客户编码已存在");
		}
	}

	private CustomerUnit toEntity(CustomerUnit customer, CustomerRequest request) {
		customer.setCustomerCode(request.customerCode());
		customer.setCustomerName(request.customerName());
		customer.setCreditCode(request.creditCode());
		customer.setContactName(request.contactName());
		customer.setContactPhone(request.contactPhone());
		customer.setAddress(request.address());
		customer.setStatus(request.status());
		customer.setRemark(request.remark());
		return customer;
	}
}
