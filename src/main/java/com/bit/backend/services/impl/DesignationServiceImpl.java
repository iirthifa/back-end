package com.bit.backend.services.impl;

import com.bit.backend.dtos.DesignationDto;
import com.bit.backend.entities.DesignationEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.DesignationMapper;
import com.bit.backend.repositories.DesignationRepository;
import com.bit.backend.services.DesignationServiceI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

@Service
public class DesignationServiceImpl implements DesignationServiceI {

    private final DesignationRepository designationRepository;
    private final DesignationMapper designationMapper;

    public DesignationServiceImpl(DesignationRepository designationRepository,
                              DesignationMapper designationMapper) {
        this.designationRepository = designationRepository;
        this.designationMapper = designationMapper;
    }

    @Override
    @Transactional
    public DesignationDto addDesignation(DesignationDto designationDto) {
        validate(designationDto);
        DesignationEntity entity = designationMapper.toDesignationEntity(designationDto);
        entity.setDesig_serial_id(null);

        DesignationEntity saved = designationRepository.save(entity);

        return designationMapper.toDesignationDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DesignationDto> getAllDesignations() {
        return designationMapper.toDesignationDtoList(designationRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DesignationDto getDesignationById(long id) {
        return designationMapper.toDesignationDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public DesignationDto updateDesignation(long id, DesignationDto designationDto) {
        validate(designationDto);
        DesignationEntity existing = findOrThrow(id);

        existing.setDesignationName(designationDto.getDesignationName());
        existing.setGradeLevel(designationDto.getGradeLevel());
        existing.setDescription(designationDto.getDescription());

        return designationMapper.toDesignationDto(designationRepository.save(existing));
    }

    @Override
    @Transactional
    public DesignationDto deleteDesignation(long id) {
        DesignationEntity existing = findOrThrow(id);
        DesignationDto dto = designationMapper.toDesignationDto(existing);
        try {
            designationRepository.delete(existing);
            designationRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new AppException("Designation is in use and cannot be deleted", HttpStatus.CONFLICT);
        }
        return dto;
    }

    private void validate(DesignationDto dto) {
        if (dto == null || dto.getDesignationName() == null || dto.getDesignationName().isBlank()) {
            throw new AppException("Designation name is required", HttpStatus.BAD_REQUEST);
        }
    }

    private DesignationEntity findOrThrow(long id) {
        return designationRepository.findById(id)
                .orElseThrow(() -> new AppException("Designation not found", HttpStatus.NOT_FOUND));
    }
}
