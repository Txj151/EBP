package com.ebp.organization.interfaces.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentSaveDTO {

    @NotBlank(message = "部门编码不能为空")
    @Pattern(regexp = "[A-Za-z0-9_-]{2,64}", message = "部门编码只能包含字母、数字、下划线和中划线，长度 2-64")
    private String deptCode;

    @NotBlank(message = "部门名称不能为空")
    @Size(max = 128, message = "部门名称不能超过 128 个字符")
    private String deptName;

    private Long parentId = 0L;

    private Long leaderId = 0L;

    private Integer sortNo = 0;

    private Integer status = 1;
}
