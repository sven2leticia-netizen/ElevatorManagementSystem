package com.ems.customer;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CustomerMapper {

	@Select("""
			select *
			from customer_unit
			where deleted = 0
			  and id = #{id}
			""")
	CustomerUnit findById(@Param("id") Long id);

	@Select("""
			<script>
			select *
			from customer_unit
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (customer_code like concat('%', #{keyword}, '%')
			       or customer_name like concat('%', #{keyword}, '%'))
			</if>
			<if test="status != null and status != ''">
			  and status = #{status}
			</if>
			order by id desc
			limit #{limit} offset #{offset}
			</script>
			""")
	List<CustomerUnit> search(@Param("keyword") String keyword, @Param("status") String status,
			@Param("limit") int limit, @Param("offset") int offset);

	@Select("""
			<script>
			select count(1)
			from customer_unit
			where deleted = 0
			<if test="keyword != null and keyword != ''">
			  and (customer_code like concat('%', #{keyword}, '%')
			       or customer_name like concat('%', #{keyword}, '%'))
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
			from customer_unit
			where deleted = 0
			  and customer_code = #{customerCode}
			<if test="excludedId != null">
			  and id != #{excludedId}
			</if>
			</script>
			""")
	int countByCode(@Param("customerCode") String customerCode, @Param("excludedId") Long excludedId);

	@Insert("""
			insert into customer_unit (
			    customer_code, customer_name, credit_code, contact_name, contact_phone,
			    address, status, remark, created_at, updated_at, deleted
			)
			values (
			    #{customerCode}, #{customerName}, #{creditCode}, #{contactName}, #{contactPhone},
			    #{address}, #{status}, #{remark}, current_timestamp, current_timestamp, 0
			)
			""")
	@Options(useGeneratedKeys = true, keyProperty = "id")
	void insert(CustomerUnit customer);

	@Update("""
			update customer_unit
			set customer_code = #{customerCode},
			    customer_name = #{customerName},
			    credit_code = #{creditCode},
			    contact_name = #{contactName},
			    contact_phone = #{contactPhone},
			    address = #{address},
			    status = #{status},
			    remark = #{remark},
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int update(CustomerUnit customer);

	@Update("""
			update customer_unit
			set deleted = 1,
			    updated_at = current_timestamp
			where id = #{id}
			  and deleted = 0
			""")
	int softDelete(@Param("id") Long id);
}
