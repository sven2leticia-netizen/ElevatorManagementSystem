package com.ems.elevator;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ElevatorMapper {

	@Select("""
			select *
			from elevator
			where deleted = 0
			  and id = #{id}
			""")
	Elevator findById(@Param("id") Long id);

	@Select("""
			<script>
			select *
			from elevator
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (elevator_code like concat('%', #{keyword}, '%')
			       or elevator_name like concat('%', #{keyword}, '%'))
			</if>
			<if test="status != null and status != ''">
			  and status = #{status}
			</if>
			order by id desc
			limit #{limit} offset #{offset}
			</script>
			""")
	List<Elevator> search(@Param("keyword") String keyword, @Param("status") String status,
			@Param("limit") int limit, @Param("offset") int offset);

	@Select("""
			<script>
			select count(1)
			from elevator
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (elevator_code like concat('%', #{keyword}, '%')
			       or elevator_name like concat('%', #{keyword}, '%'))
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
			from elevator
			where deleted = 0
			  and elevator_code = #{elevatorCode}
			<if test="excludedId != null">
			  and id != #{excludedId}
			</if>
			</script>
			""")
	int countByCode(@Param("elevatorCode") String elevatorCode, @Param("excludedId") Long excludedId);

	@Select("""
			select count(1)
			from elevator
			where deleted = 0
			  and type_id = #{typeId}
			""")
	int countByTypeId(@Param("typeId") Long typeId);

	@Select("""
			select count(1)
			from elevator
			where deleted = 0
			  and project_id = #{projectId}
			""")
	int countByProjectId(@Param("projectId") Long projectId);

	@Insert("""
			insert into elevator (
			    elevator_code, elevator_name, customer_id, project_id, location_text, type_id,
			    brand, model, register_code, factory_code, commissioned_date, maintenance_cycle_days,
			    next_maintenance_date, status, remark, created_at, updated_at, deleted
			)
			values (
			    #{elevatorCode}, #{elevatorName}, #{customerId}, #{projectId}, #{locationText}, #{typeId},
			    #{brand}, #{model}, #{registerCode}, #{factoryCode}, #{commissionedDate}, #{maintenanceCycleDays},
			    #{nextMaintenanceDate}, #{status}, #{remark}, current_timestamp, current_timestamp, 0
			)
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insert(Elevator elevator);

	@Update("""
			update elevator
			set elevator_code = #{elevatorCode},
			    elevator_name = #{elevatorName},
			    customer_id = #{customerId},
			    project_id = #{projectId},
			    location_text = #{locationText},
			    type_id = #{typeId},
			    brand = #{brand},
			    model = #{model},
			    register_code = #{registerCode},
			    factory_code = #{factoryCode},
			    commissioned_date = #{commissionedDate},
			    maintenance_cycle_days = #{maintenanceCycleDays},
			    next_maintenance_date = #{nextMaintenanceDate},
			    status = #{status},
			    remark = #{remark},
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int update(Elevator elevator);

	@Update("""
			update elevator
			set deleted = 1,
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int softDelete(@Param("id") Long id);
}
