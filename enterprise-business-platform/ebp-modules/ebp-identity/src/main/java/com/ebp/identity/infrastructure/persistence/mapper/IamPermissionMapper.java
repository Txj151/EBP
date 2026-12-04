package com.ebp.identity.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebp.identity.infrastructure.persistence.entity.IamPermissionEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IamPermissionMapper extends BaseMapper<IamPermissionEntity> {
}
