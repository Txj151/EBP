package com.ebp.organization.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebp.organization.infrastructure.persistence.entity.OrgMemberEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrgMemberMapper extends BaseMapper<OrgMemberEntity> {

    @Select("""
            SELECT COUNT(1)
            FROM ebp_organization.org_member
            WHERE dept_id = #{deptId} AND deleted = 0
            """)
    long countByDept(@Param("deptId") Long deptId);

    @Select("""
            SELECT DISTINCT dept_id
            FROM ebp_organization.org_member
            WHERE user_id = #{userId} AND deleted = 0
            """)
    List<Long> selectDeptIdsByUser(@Param("userId") Long userId);
}
