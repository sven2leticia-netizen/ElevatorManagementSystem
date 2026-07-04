package com.ems.customer;

import java.util.List;

import com.ems.common.api.BusinessException;
import com.ems.common.api.PageQuery;
import com.ems.common.api.PageResponse;
import com.ems.elevator.ElevatorMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

	private final ProjectMapper projectMapper;
	private final CustomerMapper customerMapper;
	private final ElevatorMapper elevatorMapper;

	public ProjectService(ProjectMapper projectMapper, CustomerMapper customerMapper, ElevatorMapper elevatorMapper) {
		this.projectMapper = projectMapper;
		this.customerMapper = customerMapper;
		this.elevatorMapper = elevatorMapper;
	}

	public PageResponse<ProjectResponse> search(String keyword, String status, Integer pageNo, Integer pageSize) {
		PageQuery page = PageQuery.of(pageNo, pageSize);
		List<ProjectResponse> records = projectMapper.search(keyword, status, page.pageSize(), page.offset())
				.stream()
				.map(ProjectResponse::from)
				.toList();
		long total = projectMapper.count(keyword, status);
		return new PageResponse<>(records, page.pageNo(), page.pageSize(), total);
	}

	public ProjectResponse get(Long id) {
		return ProjectResponse.from(requireProject(id));
	}

	@Transactional
	public ProjectResponse create(ProjectRequest request) {
		ensureCustomerExists(request.customerId());
		ensureCodeAvailable(request.projectCode(), null);
		ProjectSite project = toEntity(new ProjectSite(), request);
		projectMapper.insert(project);
		return get(project.getId());
	}

	@Transactional
	public ProjectResponse update(Long id, ProjectRequest request) {
		requireProject(id);
		ensureCustomerExists(request.customerId());
		ensureCodeAvailable(request.projectCode(), id);
		ProjectSite project = toEntity(new ProjectSite(), request);
		project.setId(id);
		if (projectMapper.update(project) == 0) {
			throw BusinessException.notFound("30003", "项目不存在或已删除");
		}
		return get(id);
	}

	@Transactional
	public void delete(Long id) {
		requireProject(id);
		if (elevatorMapper.countByProjectId(id) > 0) {
			throw BusinessException.badRequest("30004", "存在关联电梯，不能删除");
		}
		if (projectMapper.softDelete(id) == 0) {
			throw BusinessException.notFound("30003", "项目不存在或已删除");
		}
	}

	public boolean exists(Long id) {
		return id != null && projectMapper.findById(id) != null;
	}

	private ProjectSite requireProject(Long id) {
		ProjectSite project = projectMapper.findById(id);
		if (project == null) {
			throw BusinessException.notFound("30003", "项目不存在或已删除");
		}
		return project;
	}

	private void ensureCustomerExists(Long customerId) {
		if (customerId == null || customerMapper.findById(customerId) == null) {
			throw BusinessException.badRequest("30002", "客户不存在或已删除");
		}
	}

	private void ensureCodeAvailable(String projectCode, Long excludedId) {
		if (projectMapper.countByCode(projectCode, excludedId) > 0) {
			throw BusinessException.badRequest("30001", "项目编码已存在");
		}
	}

	private ProjectSite toEntity(ProjectSite project, ProjectRequest request) {
		project.setCustomerId(request.customerId());
		project.setProjectCode(request.projectCode());
		project.setProjectName(request.projectName());
		project.setAddress(request.address());
		project.setContactName(request.contactName());
		project.setContactPhone(request.contactPhone());
		project.setStatus(request.status());
		project.setRemark(request.remark());
		return project;
	}
}
