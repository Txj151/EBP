package com.ebp.organization.domain.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Department {

    private Long id;
    private Long parentId;
    private String deptCode;
    private String deptName;
    private Long leaderId;
    private Integer sortNo;
    private Integer status;
    private List<Department> children = new ArrayList<>();
}
