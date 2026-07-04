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
@RequestMapping("/api/admin/projects")
class ProjectController {

	private final ProjectService projectService;

	ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	@GetMapping
	ApiResponse<PageResponse<ProjectResponse>> search(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Integer pageNo,
			@RequestParam(required = false) Integer pageSize) {
		return ApiResponse.success(projectService.search(keyword, status, pageNo, pageSize));
	}

	@GetMapping("/{id}")
	ApiResponse<ProjectResponse> get(@PathVariable Long id) {
		return ApiResponse.success(projectService.get(id));
	}

	@PostMapping
	ApiResponse<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
		return ApiResponse.success(projectService.create(request));
	}

	@PutMapping("/{id}")
	ApiResponse<ProjectResponse> update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
		return ApiResponse.success(projectService.update(id, request));
	}

	@DeleteMapping("/{id}")
	ApiResponse<Void> delete(@PathVariable Long id) {
		projectService.delete(id);
		return ApiResponse.success(null);
	}
}
