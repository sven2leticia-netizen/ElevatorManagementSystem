package com.ems.maintainer;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface MaintainerMapper {

	@Select("""
			select *
			from maintainer_profile
			where deleted = 0
			  and id = #{id}
			""")
	MaintainerProfile findById(@Param("id") Long id);

	@Select("""
			<script>
			select *
			from maintainer_profile
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (employee_no like concat('%', #{keyword}, '%')
			       or real_name like concat('%', #{keyword}, '%')
			       or mobile like concat('%', #{keyword}, '%'))
			</if>
			<if test="status != null and status != ''">
			  and status = #{status}
			</if>
			order by id desc
			limit #{limit} offset #{offset}
			</script>
			""")
	List<MaintainerProfile> search(@Param("keyword") String keyword, @Param("status") String status,
			@Param("limit") int limit, @Param("offset") int offset);

	@Select("""
			<script>
			select count(1)
			from maintainer_profile
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (employee_no like concat('%', #{keyword}, '%')
			       or real_name like concat('%', #{keyword}, '%')
			       or mobile like concat('%', #{keyword}, '%'))
			</if>
			<if test="status != null and status != ''">
			  and status = #{status}
			</if>
			</script>
			""")
	long count(@Param("keyword") String keyword, @Param("status") String status);

	@Select("""
			<script>
			select count(1)
			from maintainer_profile
			where deleted = 0
			  and employee_no = #{employeeNo}
			<if test="excludedId != null">
			  and id != #{excludedId}
			</if>
			</script>
			""")
	int countByEmployeeNo(@Param("employeeNo") String employeeNo, @Param("excludedId") Long excludedId);

	@Insert("""
			insert into maintainer_profile (
			    user_id, employee_no, real_name, mobile, team_name, certificate_no,
			    skill_tags, status, remark, created_at, updated_at, deleted
			)
			values (
			    #{userId}, #{employeeNo}, #{realName}, #{mobile}, #{teamName}, #{certificateNo},
			    #{skillTags}, #{status}, #{remark}, current_timestamp, current_timestamp, 0
			)
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insert(MaintainerProfile maintainer);

	@Update("""
			update maintainer_profile
			set user_id = #{userId},
			    employee_no = #{employeeNo},
			    real_name = #{realName},
			    mobile = #{mobile},
			    team_name = #{teamName},
			    certificate_no = #{certificateNo},
			    skill_tags = #{skillTags},
			    status = #{status},
			    remark = #{remark},
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int update(MaintainerProfile maintainer);

	@Update("""
			update maintainer_profile
			set deleted = 1,
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int softDelete(@Param("id") Long id);
}
