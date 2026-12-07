package com.bit.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DesignationDto {
    private Long desig_serial_id;
    private String designationName;
    private Integer gradeLevel;
    private String description;

    public DesignationDto() {
    }
}
