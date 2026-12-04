package com.ebp.organization.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebp.organization.infrastructure.persistence.entity.OrgDepartmentEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgDepartmentMapper extends BaseMapper<OrgDepartmentEntity> {
}
