package com.bit.backend.services.impl;

import com.bit.backend.dtos.HolidayDto;
import com.bit.backend.entities.HolidayEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.HolidayMapper;
import com.bit.backend.repositories.HolidayRepository;
import com.bit.backend.services.HolidayServiceI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HolidayServiceImpl implements HolidayServiceI {

    private final HolidayRepository holidayRepository;
    private final HolidayMapper holidayMapper;

    public HolidayServiceImpl(HolidayRepository holidayRepository,
                              HolidayMapper holidayMapper) {
        this.holidayRepository = holidayRepository;
        this.holidayMapper = holidayMapper;
    }

    @Override
    @Transactional
    public HolidayDto addHoliday(HolidayDto holidayDto) {
        validate(holidayDto, null);
        HolidayEntity entity = holidayMapper.toHolidayEntity(holidayDto);
        entity.setId(null);
        entity.setHolidayType(normalizeType(holidayDto.getHolidayType()));
        entity.setIsPaid(holidayDto.getIsPaid() == null ? Boolean.TRUE : holidayDto.getIsPaid());

        HolidayEntity saved = holidayRepository.save(entity);

        return holidayMapper.toHolidayDto(saved);
    }

    @Override
    public List<HolidayDto> getAllHolidays() {
        return holidayMapper.toHolidayDtoList(holidayRepository.findAllByOrderByHolidayDateAsc());
    }

    @Override
    public HolidayDto getHolidayById(long id) {
        HolidayEntity entity = holidayRepository.findById(id)
                .orElseThrow(() -> new AppException("Holiday not found", HttpStatus.NOT_FOUND));
        return holidayMapper.toHolidayDto(entity);
    }

    @Override
    @Transactional
    public HolidayDto updateHoliday(long id, HolidayDto holidayDto) {
        HolidayEntity existing = holidayRepository.findById(id)
                .orElseThrow(() -> new AppException("Holiday not found", HttpStatus.NOT_FOUND));

        validate(holidayDto, id);
        existing.setHolidayDate(holidayDto.getHolidayDate());
        existing.setHolidayName(holidayDto.getHolidayName().trim());
        existing.setHolidayType(normalizeType(holidayDto.getHolidayType()));
        existing.setIsPaid(holidayDto.getIsPaid() == null ? Boolean.TRUE : holidayDto.getIsPaid());

        return holidayMapper.toHolidayDto(holidayRepository.save(existing));
    }

    @Override
    @Transactional
    public HolidayDto deleteHoliday(long id) {
        HolidayEntity existing = holidayRepository.findById(id)
                .orElseThrow(() -> new AppException("Holiday not found", HttpStatus.NOT_FOUND));
        HolidayDto dto = holidayMapper.toHolidayDto(existing);
        holidayRepository.delete(existing);
        return dto;
    }

    private void validate(HolidayDto holidayDto, Long currentId) {
        if (holidayDto.getHolidayDate() == null) {
            throw new AppException("Holiday date is required", HttpStatus.BAD_REQUEST);
        }
        if (holidayDto.getHolidayName() == null || holidayDto.getHolidayName().isBlank()) {
            throw new AppException("Holiday name is required", HttpStatus.BAD_REQUEST);
        }
        holidayDto.setHolidayName(holidayDto.getHolidayName().trim());
        boolean duplicate = currentId == null
                ? holidayRepository.existsByHolidayDateAndHolidayNameIgnoreCase(
                holidayDto.getHolidayDate(), holidayDto.getHolidayName())
                : holidayRepository.existsByHolidayDateAndHolidayNameIgnoreCaseAndIdNot(
                holidayDto.getHolidayDate(), holidayDto.getHolidayName(), currentId);
        if (duplicate) {
            throw new AppException("This holiday is already saved for that date", HttpStatus.BAD_REQUEST);
        }
    }

    private String normalizeType(String holidayType) {
        if (holidayType == null || holidayType.isBlank()) {
            return "PUBLIC";
        }
        String type = holidayType.trim().toUpperCase();
        if (!type.equals("PUBLIC") && !type.equals("COMPANY") && !type.equals("SPECIAL")) {
            throw new AppException("Holiday type must be Public, Company, or Special", HttpStatus.BAD_REQUEST);
        }
        return type;
    }
}
