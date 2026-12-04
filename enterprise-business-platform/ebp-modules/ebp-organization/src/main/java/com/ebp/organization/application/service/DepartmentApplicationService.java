package com.ebp.organization.application.service;

import com.ebp.common.exception.BusinessException;
import com.ebp.organization.domain.model.Department;
import com.ebp.organization.domain.service.DepartmentTreeAssembler;
import com.ebp.organization.infrastructure.persistence.mapper.OrgMemberMapper;
import com.ebp.organization.infrastructure.persistence.repository.DepartmentRepositoryImpl;
import com.ebp.organization.interfaces.dto.DepartmentSaveDTO;
import com.ebp.organization.interfaces.vo.DepartmentVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentApplicationService {

    private final DepartmentRepositoryImpl departmentRepository;
    private final OrgMemberMapper memberMapper;

    @Transactional(readOnly = true)
    public List<DepartmentVO> tree() {
        List<Department> flat = departmentRepository.findAll();
        return DepartmentTreeAssembler.build(flat).stream().map(DepartmentVO::from).toList();
    }

    @Transactional
    public String create(DepartmentSaveDTO dto) {
        if (departmentRepository.existsByCode(dto.getDeptCode(), null)) {
            throw new BusinessException("部门编码已存在");
        }
        Department dept = new Department();
        dept.setDeptCode(dto.getDeptCode());
        dept.setDeptName(dto.getDeptName());
        dept.setParentId(dto.getParentId());
        dept.setLeaderId(dto.getLeaderId());
        dept.setSortNo(dto.getSortNo());
        dept.setStatus(dto.getStatus());
        return String.valueOf(departmentRepository.save(dept).getId());
    }

    @Transactional
    public void update(Long id, DepartmentSaveDTO dto) {
        Department dept = requireDept(id);
        if (id.equals(dto.getParentId())) {
            throw new BusinessException("上级部门不能是自己");
        }
        if (departmentRepository.existsByCode(dto.getDeptCode(), id)) {
            throw new BusinessException("部门编码已存在");
        }
        dept.setDeptCode(dto.getDeptCode());
        dept.setDeptName(dto.getDeptName());
        dept.setParentId(dto.getParentId());
        dept.setLeaderId(dto.getLeaderId());
        dept.setSortNo(dto.getSortNo());
        dept.setStatus(dto.getStatus());
        departmentRepository.update(dept);
    }

    @Transactional
    public void delete(Long id) {
        requireDept(id);
        if (departmentRepository.countChildren(id) > 0) {
            throw new BusinessException("存在下级部门，请先移除下级部门");
        }
        if (memberMapper.countByDept(id) > 0) {
            throw new BusinessException("部门下仍有成员，请先移除成员");
        }
        departmentRepository.delete(id);
    }

    private Department requireDept(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("部门不存在"));
    }
}
