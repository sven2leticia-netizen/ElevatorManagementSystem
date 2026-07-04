package com.ems.elevator;

import java.util.List;

import com.ems.common.api.BusinessException;
import com.ems.common.api.PageQuery;
import com.ems.common.api.PageResponse;
import com.ems.customer.CustomerMapper;
import com.ems.customer.ProjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ElevatorService {

	private final ElevatorMapper elevatorMapper;
	private final CustomerMapper customerMapper;
	private final ProjectMapper projectMapper;
	private final ElevatorTypeMapper typeMapper;

	public ElevatorService(ElevatorMapper elevatorMapper, CustomerMapper customerMapper, ProjectMapper projectMapper,
			ElevatorTypeMapper typeMapper) {
		this.elevatorMapper = elevatorMapper;
		this.customerMapper = customerMapper;
		this.projectMapper = projectMapper;
		this.typeMapper = typeMapper;
	}

	public PageResponse<ElevatorResponse> search(String keyword, String status, Integer pageNo, Integer pageSize) {
		PageQuery page = PageQuery.of(pageNo, pageSize);
		List<ElevatorResponse> records = elevatorMapper.search(keyword, status, page.pageSize(), page.offset())
				.stream()
				.map(ElevatorResponse::from)
				.toList();
		long total = elevatorMapper.count(keyword, status);
		return new PageResponse<>(records, page.pageNo(), page.pageSize(), total);
	}

	public ElevatorResponse get(Long id) {
		return ElevatorResponse.from(requireElevator(id));
	}

	@Transactional
	public ElevatorResponse create(ElevatorRequest request) {
		validateRequest(request);
		ensureCodeAvailable(request.elevatorCode(), null);
		Elevator elevator = toEntity(new Elevator(), request);
		elevatorMapper.insert(elevator);
		return get(elevator.getId());
	}

	@Transactional
	public ElevatorResponse update(Long id, ElevatorRequest request) {
		requireElevator(id);
		validateRequest(request);
		ensureCodeAvailable(request.elevatorCode(), id);
		Elevator elevator = toEntity(new Elevator(), request);
		elevator.setId(id);
		if (elevatorMapper.update(elevator) == 0) {
			throw BusinessException.notFound("30003", "电梯不存在或已删除");
		}
		return get(id);
	}

	@Transactional
	public void delete(Long id) {
		requireElevator(id);
		if (elevatorMapper.softDelete(id) == 0) {
			throw BusinessException.notFound("30003", "电梯不存在或已删除");
		}
	}

	private Elevator requireElevator(Long id) {
		Elevator elevator = elevatorMapper.findById(id);
		if (elevator == null) {
			throw BusinessException.notFound("30003", "电梯不存在或已删除");
		}
		return elevator;
	}

	private void validateRequest(ElevatorRequest request) {
		if (request.maintenanceCycleDays() == null || request.maintenanceCycleDays() <= 0) {
			throw BusinessException.badRequest("10001", "维保周期必须大于 0");
		}
		if (customerMapper.findById(request.customerId()) == null) {
			throw BusinessException.badRequest("30002", "客户不存在或已删除");
		}
		if (projectMapper.findById(request.projectId()) == null) {
			throw BusinessException.badRequest("30002", "项目不存在或已删除");
		}
		if (typeMapper.findById(request.typeId()) == null) {
			throw BusinessException.badRequest("30002", "电梯类型不存在或已删除");
		}
	}

	private void ensureCodeAvailable(String elevatorCode, Long excludedId) {
		if (elevatorMapper.countByCode(elevatorCode, excludedId) > 0) {
			throw BusinessException.badRequest("30001", "电梯编号已存在");
		}
	}

	private Elevator toEntity(Elevator elevator, ElevatorRequest request) {
		elevator.setElevatorCode(request.elevatorCode());
		elevator.setElevatorName(request.elevatorName());
		elevator.setCustomerId(request.customerId());
		elevator.setProjectId(request.projectId());
		elevator.setLocationText(request.locationText());
		elevator.setTypeId(request.typeId());
		elevator.setBrand(request.brand());
		elevator.setModel(request.model());
		elevator.setRegisterCode(request.registerCode());
		elevator.setFactoryCode(request.factoryCode());
		elevator.setCommissionedDate(request.commissionedDate());
		elevator.setMaintenanceCycleDays(request.maintenanceCycleDays());
		elevator.setNextMaintenanceDate(request.nextMaintenanceDate());
		elevator.setStatus(request.status());
		elevator.setRemark(request.remark());
		return elevator;
	}
}
