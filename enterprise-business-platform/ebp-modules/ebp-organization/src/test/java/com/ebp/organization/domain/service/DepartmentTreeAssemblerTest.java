package com.ebp.organization.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ebp.organization.domain.model.Department;
import java.util.List;
import org.junit.jupiter.api.Test;

class DepartmentTreeAssemblerTest {

    @Test
    void buildsThreeLevelTree() {
        Department hq = dept(1L, 0L, "HQ");
        Department tech = dept(2L, 1L, "TECH");
        Department platform = dept(3L, 2L, "PLATFORM");

        List<Department> tree = DepartmentTreeAssembler.build(List.of(hq, tech, platform));

        assertEquals(1, tree.size());
        Department root = tree.get(0);
        assertEquals("HQ", root.getDeptName());
        assertEquals(1, root.getChildren().size());
        assertEquals(1, root.getChildren().get(0).getChildren().size());
        assertEquals("PLATFORM", root.getChildren().get(0).getChildren().get(0).getDeptName());
    }

    @Test
    void multipleRootsAreSupported() {
        Department a = dept(1L, 0L, "A");
        Department b = dept(2L, 0L, "B");

        assertEquals(2, DepartmentTreeAssembler.build(List.of(a, b)).size());
    }

    @Test
    void orphanDeptBecomesRoot() {
        Department orphan = dept(5L, 404L, "ORPHAN");

        List<Department> tree = DepartmentTreeAssembler.build(List.of(orphan));

        assertEquals(1, tree.size());
        assertEquals("ORPHAN", tree.get(0).getDeptName());
    }

    @Test
    void emptyInputYieldsEmptyTree() {
        assertTrue(DepartmentTreeAssembler.build(List.of()).isEmpty());
    }

    private Department dept(Long id, Long parentId, String name) {
        Department dept = new Department();
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setDeptName(name);
        dept.setDeptCode(name);
        return dept;
    }
}
