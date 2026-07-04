package com.ems.customer;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProjectMapper {

	@Select("""
			select *
			from project_site
			where deleted = 0
			  and id = #{id}
			""")
	ProjectSite findById(@Param("id") Long id);

	@Select("""
			<script>
			select *
			from project_site
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (project_code like concat('%', #{keyword}, '%')
			       or project_name like concat('%', #{keyword}, '%'))
			</if>
			<if test="status != null and status != ''">
			  and status = #{status}
			</if>
			order by id desc
			limit #{limit} offset #{offset}
			</script>
			""")
	List<ProjectSite> search(@Param("keyword") String keyword, @Param("status") String status,
			@Param("limit") int limit, @Param("offset") int offset);

	@Select("""
			<script>
			select count(1)
			from project_site
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (project_code like concat('%', #{keyword}, '%')
			       or project_name like concat('%', #{keyword}, '%'))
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
			from project_site
			where deleted = 0
			  and project_code = #{projectCode}
			<if test="excludedId != null">
			  and id != #{excludedId}
			</if>
			</script>
			""")
	int countByCode(@Param("projectCode") String projectCode, @Param("excludedId") Long excludedId);

	@Select("""
			select count(1)
			from project_site
			where deleted = 0
			  and customer_id = #{customerId}
			""")
	int countByCustomerId(@Param("customerId") Long customerId);

	@Insert("""
			insert into project_site (
			    customer_id, project_code, project_name, address, contact_name,
			    contact_phone, status, remark, created_at, updated_at, deleted
			)
			values (
			    #{customerId}, #{projectCode}, #{projectName}, #{address}, #{contactName},
			    #{contactPhone}, #{status}, #{remark}, current_timestamp, current_timestamp, 0
			)
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insert(ProjectSite project);

	@Update("""
			update project_site
			set customer_id = #{customerId},
			    project_code = #{projectCode},
			    project_name = #{projectName},
			    address = #{address},
			    contact_name = #{contactName},
			    contact_phone = #{contactPhone},
			    status = #{status},
			    remark = #{remark},
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int update(ProjectSite project);

	@Update("""
			update project_site
			set deleted = 1,
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int softDelete(@Param("id") Long id);
}
