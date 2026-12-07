package com.bit.backend.services.impl;

import com.bit.backend.dtos.DepartmentDto;
import com.bit.backend.entities.EmployeeEntity;
import com.bit.backend.entities.StatusEntity;
import com.bit.backend.entities.DepartmentEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.DepartmentMapper;
import com.bit.backend.repositories.EmployeeRepository;
import com.bit.backend.repositories.StatusRepository;
import com.bit.backend.repositories.DepartmentRepository;
import com.bit.backend.services.DepartmentServiceI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentServiceI {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final StatusRepository statusRepository;
    private final DepartmentMapper departmentMapper;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                 EmployeeRepository employeeRepository,
                                 StatusRepository statusRepository,
                                 DepartmentMapper departmentMapper) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.statusRepository = statusRepository;
        this.departmentMapper = departmentMapper;
    }

    @Override
    @Transactional
    public DepartmentDto addDepartment(DepartmentDto departmentDto) {
        validate(departmentDto);
        EmployeeEntity headEmployee = resolveHeadEmployee(departmentDto);
        StatusEntity status = resolveStatus(departmentDto);
        DepartmentEntity entity = departmentMapper.toDepartmentEntity(departmentDto);
        entity.setDept_serial_id(null);
        entity.setHeadEmployee(headEmployee);
        entity.setStatus(status);

        DepartmentEntity saved = departmentRepository.save(entity);
        if (saved.getDeptCode() == null || saved.getDeptCode().isBlank()) {
            saved.setDeptCode("DEPT-" + saved.getDept_serial_id());
            saved = departmentRepository.save(saved); //?
        }
        return departmentMapper.toDepartmentDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDto> getAllDepartments() {
        return departmentMapper.toDepartmentDtoList(departmentRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDto getDepartmentById(long id) {
        return departmentMapper.toDepartmentDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public DepartmentDto updateDepartment(long id, DepartmentDto departmentDto) {
        validate(departmentDto);
        DepartmentEntity existing = findOrThrow(id);

        existing.setDeptName(departmentDto.getDeptName());
        existing.setDescription(departmentDto.getDescription());
        existing.setHeadEmployee(resolveHeadEmployee(departmentDto));
        existing.setStatus(resolveStatus(departmentDto));
        if (departmentDto.getDeptCode() != null && !departmentDto.getDeptCode().isBlank()) {
            existing.setDeptCode(departmentDto.getDeptCode());
        }
        return departmentMapper.toDepartmentDto(departmentRepository.save(existing));
    }

    @Override
    @Transactional
    public DepartmentDto deleteDepartment(long id) {
        DepartmentEntity existing = findOrThrow(id);
        DepartmentDto dto = departmentMapper.toDepartmentDto(existing);
        try {
            departmentRepository.delete(existing);
            departmentRepository.flush(); // force the FK check now so we can catch it
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("Department is in use and cannot be deleted", HttpStatus.CONFLICT);
        }
        return dto;
    }

    private DepartmentEntity findOrThrow(long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new AppException("Department not found", HttpStatus.NOT_FOUND));
    }

    private void validate(DepartmentDto dto) {
        if (dto == null || dto.getDeptName() == null || dto.getDeptName().isBlank()) {
            throw new AppException("Department name is required", HttpStatus.BAD_REQUEST);
        }
    }

    private EmployeeEntity resolveHeadEmployee(DepartmentDto departmentDto) {
        if (departmentDto.getHeadEmployeeId() == null) {
            return null; //head employee is optional
        }
        return employeeRepository.findById(departmentDto.getHeadEmployeeId())
                .orElseThrow(() -> new AppException("Head Employee not found", HttpStatus.BAD_REQUEST));
    }

    private StatusEntity resolveStatus(DepartmentDto departmentDto) {
        if (departmentDto.getStatusId() == null) {
            throw new AppException("Status is required", HttpStatus.BAD_REQUEST);
        }
        return statusRepository.findById(departmentDto.getStatusId())
                .orElseThrow(() -> new AppException("Status not found", HttpStatus.BAD_REQUEST));
    }
}
