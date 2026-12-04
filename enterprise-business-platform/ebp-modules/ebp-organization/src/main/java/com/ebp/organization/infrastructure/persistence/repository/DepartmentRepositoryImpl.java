package com.ebp.organization.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ebp.organization.domain.model.Department;
import com.ebp.organization.infrastructure.persistence.entity.OrgDepartmentEntity;
import com.ebp.organization.infrastructure.persistence.mapper.OrgDepartmentMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class DepartmentRepositoryImpl {

    private final OrgDepartmentMapper deptMapper;

    public List<Department> findAll() {
        return deptMapper.selectList(new LambdaQueryWrapper<OrgDepartmentEntity>()
                        .orderByAsc(OrgDepartmentEntity::getSortNo)
                        .orderByAsc(OrgDepartmentEntity::getId))
                .stream().map(this::toDomain).toList();
    }

    public Optional<Department> findById(Long id) {
        return Optional.ofNullable(deptMapper.selectById(id)).map(this::toDomain);
    }

    public boolean existsByCode(String code, Long excludeId) {
        LambdaQueryWrapper<OrgDepartmentEntity> wrapper =
                new LambdaQueryWrapper<OrgDepartmentEntity>()
                        .eq(OrgDepartmentEntity::getDeptCode, code);
        if (excludeId != null) {
            wrapper.ne(OrgDepartmentEntity::getId, excludeId);
        }
        return deptMapper.exists(wrapper);
    }

    public long countChildren(Long id) {
        return deptMapper.selectCount(new LambdaQueryWrapper<OrgDepartmentEntity>()
                .eq(OrgDepartmentEntity::getParentId, id));
    }

    public Department save(Department dept) {
        OrgDepartmentEntity entity = toEntity(dept);
        deptMapper.insert(entity);
        return toDomain(entity);
    }

    public void update(Department dept) {
        deptMapper.updateById(toEntity(dept));
    }

    public void delete(Long id) {
        deptMapper.deleteById(id);
    }

    private Department toDomain(OrgDepartmentEntity entity) {
        Department dept = new Department();
        dept.setId(entity.getId());
        dept.setParentId(entity.getParentId());
        dept.setDeptCode(entity.getDeptCode());
        dept.setDeptName(entity.getDeptName());
        dept.setLeaderId(entity.getLeaderId());
        dept.setSortNo(entity.getSortNo());
        dept.setStatus(entity.getStatus());
        return dept;
    }

    private OrgDepartmentEntity toEntity(Department dept) {
        OrgDepartmentEntity entity = new OrgDepartmentEntity();
        entity.setId(dept.getId());
        entity.setParentId(dept.getParentId() == null ? 0L : dept.getParentId());
        entity.setDeptCode(dept.getDeptCode());
        entity.setDeptName(dept.getDeptName());
        entity.setLeaderId(dept.getLeaderId() == null ? 0L : dept.getLeaderId());
        entity.setSortNo(dept.getSortNo());
        entity.setStatus(dept.getStatus());
        return entity;
    }
}
