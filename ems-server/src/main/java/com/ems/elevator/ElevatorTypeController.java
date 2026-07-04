package com.ems.elevator;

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
@RequestMapping("/api/admin/elevator-types")
class ElevatorTypeController {

	private final ElevatorTypeService typeService;

	ElevatorTypeController(ElevatorTypeService typeService) {
		this.typeService = typeService;
	}

	@GetMapping
	ApiResponse<PageResponse<ElevatorTypeResponse>> search(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Integer pageNo,
			@RequestParam(required = false) Integer pageSize) {
		return ApiResponse.success(typeService.search(keyword, status, pageNo, pageSize));
	}

	@GetMapping("/{id}")
	ApiResponse<ElevatorTypeResponse> get(@PathVariable Long id) {
		return ApiResponse.success(typeService.get(id));
	}

	@PostMapping
	ApiResponse<ElevatorTypeResponse> create(@Valid @RequestBody ElevatorTypeRequest request) {
		return ApiResponse.success(typeService.create(request));
	}

	@PutMapping("/{id}")
	ApiResponse<ElevatorTypeResponse> update(@PathVariable Long id,
			@Valid @RequestBody ElevatorTypeRequest request) {
		return ApiResponse.success(typeService.update(id, request));
	}

	@DeleteMapping("/{id}")
	ApiResponse<Void> delete(@PathVariable Long id) {
		typeService.delete(id);
		return ApiResponse.success(null);
	}
}
