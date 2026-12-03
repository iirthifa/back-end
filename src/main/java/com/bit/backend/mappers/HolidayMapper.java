package com.bit.backend.mappers;

import com.bit.backend.dtos.HolidayDto;
import com.bit.backend.entities.HolidayEntity;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true))
public interface HolidayMapper {

    HolidayDto toHolidayDto(HolidayEntity entity);

    List<HolidayDto> toHolidayDtoList(List<HolidayEntity> entities);

    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    HolidayEntity toHolidayEntity(HolidayDto dto);
}
