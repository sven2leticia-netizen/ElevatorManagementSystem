package com.ems.elevator;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ElevatorTypeMapper {

	@Select("""
			select *
			from elevator_type
			where deleted = 0
			  and id = #{id}
			""")
	ElevatorType findById(@Param("id") Long id);

	@Select("""
			<script>
			select *
			from elevator_type
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (type_code like concat('%', #{keyword}, '%')
			       or type_name like concat('%', #{keyword}, '%'))
			</if>
			<if test="status != null and status != ''">
			  and status = #{status}
			</if>
			order by id desc
			limit #{limit} offset #{offset}
			</script>
			""")
	List<ElevatorType> search(@Param("keyword") String keyword, @Param("status") String status,
			@Param("limit") int limit, @Param("offset") int offset);

	@Select("""
			<script>
			select count(1)
			from elevator_type
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (type_code like concat('%', #{keyword}, '%')
			       or type_name like concat('%', #{keyword}, '%'))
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
			from elevator_type
			where deleted = 0
			  and type_code = #{typeCode}
			<if test="excludedId != null">
			  and id != #{excludedId}
			</if>
			</script>
			""")
	int countByCode(@Param("typeCode") String typeCode, @Param("excludedId") Long excludedId);

	@Insert("""
			insert into elevator_type (
			    type_code, type_name, status, remark, created_at, updated_at, deleted
			)
			values (
			    #{typeCode}, #{typeName}, #{status}, #{remark}, current_timestamp, current_timestamp, 0
			)
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insert(ElevatorType type);

	@Update("""
			update elevator_type
			set type_code = #{typeCode},
			    type_name = #{typeName},
			    status = #{status},
			    remark = #{remark},
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int update(ElevatorType type);

	@Update("""
			update elevator_type
			set deleted = 1,
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int softDelete(@Param("id") Long id);
}
