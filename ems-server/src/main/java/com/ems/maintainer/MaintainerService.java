package com.ems.maintainer;

import java.util.List;

import com.ems.common.api.BusinessException;
import com.ems.common.api.PageQuery;
import com.ems.common.api.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaintainerService {

	private final MaintainerMapper maintainerMapper;

	public MaintainerService(MaintainerMapper maintainerMapper) {
		this.maintainerMapper = maintainerMapper;
	}

	public PageResponse<MaintainerResponse> search(String keyword, String status, Integer pageNo, Integer pageSize) {
		PageQuery page = PageQuery.of(pageNo, pageSize);
		List<MaintainerResponse> records = maintainerMapper.search(keyword, status, page.pageSize(), page.offset())
				.stream()
				.map(MaintainerResponse::from)
				.toList();
		long total = maintainerMapper.count(keyword, status);
		return new PageResponse<>(records, page.pageNo(), page.pageSize(), total);
	}

	public MaintainerResponse get(Long id) {
		return MaintainerResponse.from(requireMaintainer(id));
	}

	@Transactional
	public MaintainerResponse create(MaintainerRequest request) {
		ensureEmployeeNoAvailable(request.employeeNo(), null);
		MaintainerProfile maintainer = toEntity(new MaintainerProfile(), request);
		maintainerMapper.insert(maintainer);
		return get(maintainer.getId());
	}

	@Transactional
	public MaintainerResponse update(Long id, MaintainerRequest request) {
		requireMaintainer(id);
		ensureEmployeeNoAvailable(request.employeeNo(), id);
		MaintainerProfile maintainer = toEntity(new MaintainerProfile(), request);
		maintainer.setId(id);
		if (maintainerMapper.update(maintainer) == 0) {
			throw BusinessException.notFound("30003", "维保人员不存在或已删除");
		}
		return get(id);
	}

	@Transactional
	public void delete(Long id) {
		requireMaintainer(id);
		if (maintainerMapper.softDelete(id) == 0) {
			throw BusinessException.notFound("30003", "维保人员不存在或已删除");
		}
	}

	private MaintainerProfile requireMaintainer(Long id) {
		MaintainerProfile maintainer = maintainerMapper.findById(id);
		if (maintainer == null) {
			throw BusinessException.notFound("30003", "维保人员不存在或已删除");
		}
		return maintainer;
	}

	private void ensureEmployeeNoAvailable(String employeeNo, Long excludedId) {
		if (maintainerMapper.countByEmployeeNo(employeeNo, excludedId) > 0) {
			throw BusinessException.badRequest("30001", "维保人员工号已存在");
		}
	}

	private MaintainerProfile toEntity(MaintainerProfile maintainer, MaintainerRequest request) {
		maintainer.setUserId(request.userId());
		maintainer.setEmployeeNo(request.employeeNo());
		maintainer.setRealName(request.realName());
		maintainer.setMobile(request.mobile());
		maintainer.setTeamName(request.teamName());
		maintainer.setCertificateNo(request.certificateNo());
		maintainer.setSkillTags(request.skillTags());
		maintainer.setStatus(request.status());
		maintainer.setRemark(request.remark());
		return maintainer;
	}
}
