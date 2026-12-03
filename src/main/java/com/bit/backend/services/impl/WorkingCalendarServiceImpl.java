package com.bit.backend.services.impl;

import com.bit.backend.dtos.WorkingCalendarDto;
import com.bit.backend.entities.WorkingCalendarEntity;
import com.bit.backend.exceptions.AppException;
import com.bit.backend.mappers.WorkingCalendarMapper;
import com.bit.backend.repositories.WorkingCalendarRepository;
import com.bit.backend.services.WorkingCalendarServiceI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkingCalendarServiceImpl implements WorkingCalendarServiceI {

    private final WorkingCalendarRepository workingCalendarRepository;
    private final WorkingCalendarMapper workingCalendarMapper;

    public WorkingCalendarServiceImpl(WorkingCalendarRepository workingCalendarRepository,
                              WorkingCalendarMapper workingCalendarMapper) {
        this.workingCalendarRepository = workingCalendarRepository;
        this.workingCalendarMapper = workingCalendarMapper;
    }

    @Override
    @Transactional
    public WorkingCalendarDto addWorkingCalendar(WorkingCalendarDto workingCalendarDto) {
        Integer day = requireDay(workingCalendarDto.getDayOfWeek());
        boolean working = workingCalendarDto.getIsWorkingDay() != null && workingCalendarDto.getIsWorkingDay();
        WorkingCalendarEntity existing = workingCalendarRepository.findByDayOfWeek(day).orElse(null);
        if (existing != null) {
            existing.setIsWorkingDay(working);
            return workingCalendarMapper.toWorkingCalendarDto(workingCalendarRepository.save(existing));
        }

        WorkingCalendarEntity entity = workingCalendarMapper.toWorkingCalendarEntity(workingCalendarDto);
        entity.setId(null);
        entity.setDayOfWeek(day);
        entity.setIsWorkingDay(working);
        return workingCalendarMapper.toWorkingCalendarDto(workingCalendarRepository.save(entity));
    }

    @Override
    @Transactional
    public List<WorkingCalendarDto> getAllWorkingCalendars() {
        ensureDefaultWeek();
        return workingCalendarMapper.toWorkingCalendarDtoList(workingCalendarRepository.findAll());
    }

    @Override
    public WorkingCalendarDto getWorkingCalendarById(long id) {
        WorkingCalendarEntity entity = workingCalendarRepository.findById(id)
                .orElseThrow(() -> new AppException("WorkingCalendar not found", HttpStatus.NOT_FOUND));
        return workingCalendarMapper.toWorkingCalendarDto(entity);
    }

    @Override
    @Transactional
    public WorkingCalendarDto updateWorkingCalendar(long id, WorkingCalendarDto workingCalendarDto) {
        WorkingCalendarEntity existing = workingCalendarRepository.findById(id)
                .orElseThrow(() -> new AppException("WorkingCalendar not found", HttpStatus.NOT_FOUND));

        Integer day = requireDay(workingCalendarDto.getDayOfWeek());
        workingCalendarRepository.findByDayOfWeek(day).ifPresent(other -> {
            if (!other.getId().equals(existing.getId())) {
                throw new AppException("This weekday is already on the working calendar", HttpStatus.BAD_REQUEST);
            }
        });
        existing.setDayOfWeek(day);
        existing.setIsWorkingDay(workingCalendarDto.getIsWorkingDay() != null && workingCalendarDto.getIsWorkingDay());

        return workingCalendarMapper.toWorkingCalendarDto(workingCalendarRepository.save(existing));
    }

    @Override
    @Transactional
    public WorkingCalendarDto deleteWorkingCalendar(long id) {
        WorkingCalendarEntity existing = workingCalendarRepository.findById(id)
                .orElseThrow(() -> new AppException("WorkingCalendar not found", HttpStatus.NOT_FOUND));
        WorkingCalendarDto dto = workingCalendarMapper.toWorkingCalendarDto(existing);
        workingCalendarRepository.delete(existing);
        return dto;
    }

    private void ensureDefaultWeek() {
        for (int day = 1; day <= 7; day++) {
            if (workingCalendarRepository.findByDayOfWeek(day).isEmpty()) {
                WorkingCalendarEntity entity = new WorkingCalendarEntity();
                entity.setDayOfWeek(day);
                entity.setIsWorkingDay(day <= 5);
                workingCalendarRepository.save(entity);
            }
        }
    }

    private Integer requireDay(Integer dayOfWeek) {
        if (dayOfWeek == null || dayOfWeek < 1 || dayOfWeek > 7) {
            throw new AppException("Day of week must be 1 (Monday) to 7 (Sunday)", HttpStatus.BAD_REQUEST);
        }
        return dayOfWeek;
    }

}
