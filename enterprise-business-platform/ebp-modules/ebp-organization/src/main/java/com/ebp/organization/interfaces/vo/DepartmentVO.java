package com.ebp.organization.interfaces.vo;

import com.ebp.organization.domain.model.Department;
import java.util.List;

public record DepartmentVO(String id, String parentId, String deptCode, String deptName,
                           String leaderId, Integer sortNo, Integer status,
                           List<DepartmentVO> children) {

    public static DepartmentVO from(Department dept) {
        return new DepartmentVO(
                dept.getId() == null ? null : String.valueOf(dept.getId()),
                String.valueOf(dept.getParentId() == null ? 0L : dept.getParentId()),
                dept.getDeptCode(),
                dept.getDeptName(),
                String.valueOf(dept.getLeaderId() == null ? 0L : dept.getLeaderId()),
                dept.getSortNo(),
                dept.getStatus(),
                dept.getChildren() == null ? List.of()
                        : dept.getChildren().stream().map(DepartmentVO::from).toList());
    }
}
