package com.ems.maintainer;

public record MaintainerResponse(
		Long id,
		Long userId,
		String employeeNo,
		String realName,
		String mobile,
		String teamName,
		String certificateNo,
		String skillTags,
		String status,
		String remark) {

	static MaintainerResponse from(MaintainerProfile maintainer) {
		return new MaintainerResponse(
				maintainer.getId(),
				maintainer.getUserId(),
				maintainer.getEmployeeNo(),
				maintainer.getRealName(),
				maintainer.getMobile(),
				maintainer.getTeamName(),
				maintainer.getCertificateNo(),
				maintainer.getSkillTags(),
				maintainer.getStatus(),
				maintainer.getRemark());
	}
}
