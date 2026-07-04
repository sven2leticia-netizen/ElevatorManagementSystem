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
@RequestMapping("/api/admin/elevators")
class ElevatorController {

	private final ElevatorService elevatorService;

	ElevatorController(ElevatorService elevatorService) {
		this.elevatorService = elevatorService;
	}

	@GetMapping
	ApiResponse<PageResponse<ElevatorResponse>> search(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Integer pageNo,
			@RequestParam(required = false) Integer pageSize) {
		return ApiResponse.success(elevatorService.search(keyword, status, pageNo, pageSize));
	}

	@GetMapping("/{id}")
	ApiResponse<ElevatorResponse> get(@PathVariable Long id) {
		return ApiResponse.success(elevatorService.get(id));
	}

	@PostMapping
	ApiResponse<ElevatorResponse> create(@Valid @RequestBody ElevatorRequest request) {
		return ApiResponse.success(elevatorService.create(request));
	}

	@PutMapping("/{id}")
	ApiResponse<ElevatorResponse> update(@PathVariable Long id, @Valid @RequestBody ElevatorRequest request) {
		return ApiResponse.success(elevatorService.update(id, request));
	}

	@DeleteMapping("/{id}")
	ApiResponse<Void> delete(@PathVariable Long id) {
		elevatorService.delete(id);
		return ApiResponse.success(null);
	}
}
