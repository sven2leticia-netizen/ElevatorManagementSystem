package com.ems.customer;

import com.ems.common.api.ApiResponse;
import com.ems.common.api.PageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/customers")
class CustomerController {

	private final CustomerService customerService;

	CustomerController(CustomerService customerService) {
		this.customerService = customerService;
	}

	@GetMapping
	ApiResponse<PageResponse<CustomerResponse>> search(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Integer pageNo,
			@RequestParam(required = false) Integer pageSize) {
		return ApiResponse.success(customerService.search(keyword, status, pageNo, pageSize));
	}

	@GetMapping("/{id}")
	ApiResponse<CustomerResponse> get(@PathVariable Long id) {
		return ApiResponse.success(customerService.get(id));
	}

	@PostMapping
	ApiResponse<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
		return ApiResponse.success(customerService.create(request));
	}

	@PutMapping("/{id}")
	ApiResponse<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
		return ApiResponse.success(customerService.update(id, request));
	}

	@DeleteMapping("/{id}")
	ApiResponse<Void> delete(@PathVariable Long id) {
		customerService.delete(id);
		return ApiResponse.success(null);
	}
}
