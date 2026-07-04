package com.ems.elevator;

import java.util.List;

import com.ems.common.api.BusinessException;
import com.ems.common.api.PageQuery;
import com.ems.common.api.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ElevatorTypeService {

	private final ElevatorTypeMapper typeMapper;
	private final ElevatorMapper elevatorMapper;

	public ElevatorTypeService(ElevatorTypeMapper typeMapper, ElevatorMapper elevatorMapper) {
		this.typeMapper = typeMapper;
		this.elevatorMapper = elevatorMapper;
	}

	public PageResponse<ElevatorTypeResponse> search(String keyword, String status, Integer pageNo, Integer pageSize) {
		PageQuery page = PageQuery.of(pageNo, pageSize);
		List<ElevatorTypeResponse> records = typeMapper.search(keyword, status, page.pageSize(), page.offset())
				.stream()
				.map(ElevatorTypeResponse::from)
				.toList();
		long total = typeMapper.count(keyword, status);
		return new PageResponse<>(records, page.pageNo(), page.pageSize(), total);
	}

	public ElevatorTypeResponse get(Long id) {
		return ElevatorTypeResponse.from(requireType(id));
	}

	@Transactional
	public ElevatorTypeResponse create(ElevatorTypeRequest request) {
		ensureCodeAvailable(request.typeCode(), null);
		ElevatorType type = toEntity(new ElevatorType(), request);
		typeMapper.insert(type);
		return get(type.getId());
	}

	@Transactional
	public ElevatorTypeResponse update(Long id, ElevatorTypeRequest request) {
		requireType(id);
		ensureCodeAvailable(request.typeCode(), id);
		ElevatorType type = toEntity(new ElevatorType(), request);
		type.setId(id);
		if (typeMapper.update(type) == 0) {
			throw BusinessException.notFound("30003", "电梯类型不存在或已删除");
		}
		return get(id);
	}

	@Transactional
	public void delete(Long id) {
		requireType(id);
		if (elevatorMapper.countByTypeId(id) > 0) {
			throw BusinessException.badRequest("30004", "存在关联电梯，不能删除");
		}
		if (typeMapper.softDelete(id) == 0) {
			throw BusinessException.notFound("30003", "电梯类型不存在或已删除");
		}
	}

	public boolean exists(Long id) {
		return id != null && typeMapper.findById(id) != null;
	}

	private ElevatorType requireType(Long id) {
		ElevatorType type = typeMapper.findById(id);
		if (type == null) {
			throw BusinessException.notFound("30003", "电梯类型不存在或已删除");
		}
		return type;
	}

	private void ensureCodeAvailable(String typeCode, Long excludedId) {
		if (typeMapper.countByCode(typeCode, excludedId) > 0) {
			throw BusinessException.badRequest("30001", "电梯类型编码已存在");
		}
	}

	private ElevatorType toEntity(ElevatorType type, ElevatorTypeRequest request) {
		type.setTypeCode(request.typeCode());
		type.setTypeName(request.typeName());
		type.setStatus(request.status());
		type.setRemark(request.remark());
		return type;
	}
}
