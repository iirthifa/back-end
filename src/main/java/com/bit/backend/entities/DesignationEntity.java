package com.bit.backend.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "designation")
@Getter
@Setter
public class DesignationEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long desig_serial_id;

    @Column(name = "desig_name", nullable = false, unique = true, length = 100)
    private String designationName;

    @Column(name = "grade_level")
    private Integer gradeLevel;

    @Column(name = "description", length = 255)
    private String description;

    public DesignationEntity() {
    }

}
