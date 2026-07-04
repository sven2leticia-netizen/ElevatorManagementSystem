package com.ems.maintainer;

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
@RequestMapping("/api/admin/maintainers")
class MaintainerController {

	private final MaintainerService maintainerService;

	MaintainerController(MaintainerService maintainerService) {
		this.maintainerService = maintainerService;
	}

	@GetMapping
	ApiResponse<PageResponse<MaintainerResponse>> search(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Integer pageNo,
			@RequestParam(required = false) Integer pageSize) {
		return ApiResponse.success(maintainerService.search(keyword, status, pageNo, pageSize));
	}

	@GetMapping("/{id}")
	ApiResponse<MaintainerResponse> get(@PathVariable Long id) {
		return ApiResponse.success(maintainerService.get(id));
	}

	@PostMapping
	ApiResponse<MaintainerResponse> create(@Valid @RequestBody MaintainerRequest request) {
		return ApiResponse.success(maintainerService.create(request));
	}

	@PutMapping("/{id}")
	ApiResponse<MaintainerResponse> update(@PathVariable Long id, @Valid @RequestBody MaintainerRequest request) {
		return ApiResponse.success(maintainerService.update(id, request));
	}

	@DeleteMapping("/{id}")
	ApiResponse<Void> delete(@PathVariable Long id) {
		maintainerService.delete(id);
		return ApiResponse.success(null);
	}
}
