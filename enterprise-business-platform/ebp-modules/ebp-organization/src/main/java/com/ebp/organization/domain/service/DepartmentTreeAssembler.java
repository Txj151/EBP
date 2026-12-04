package com.ebp.organization.domain.service;

import com.ebp.organization.domain.model.Department;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 部门树装配。纯计算，便于单测。
 */
public final class DepartmentTreeAssembler {

    private DepartmentTreeAssembler() {
    }

    public static List<Department> build(List<Department> flat) {
        Map<Long, Department> byId = new LinkedHashMap<>();
        for (Department dept : flat) {
            dept.setChildren(new ArrayList<>());
            byId.put(dept.getId(), dept);
        }

        List<Department> roots = new ArrayList<>();
        for (Department dept : flat) {
            Long parentId = dept.getParentId();
            Department parent = parentId == null || parentId == 0 ? null : byId.get(parentId);
            if (parent == null) {
                roots.add(dept);
            } else {
                parent.getChildren().add(dept);
            }
        }
        return roots;
    }
}
