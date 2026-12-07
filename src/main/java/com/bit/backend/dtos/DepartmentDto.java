package com.bit.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartmentDto {
    private Long dept_serial_id;
    private String deptCode;
    private String deptName;
    private String description;
    private Long headEmployeeId;
    private String headEmployeeName;
    private Long statusId;

    public DepartmentDto() {
    }
}
