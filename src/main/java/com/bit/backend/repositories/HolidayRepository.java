package com.bit.backend.repositories;

import com.bit.backend.entities.HolidayEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HolidayRepository extends JpaRepository<HolidayEntity, Long> {

    List<HolidayEntity> findAllByOrderByHolidayDateAsc();

    boolean existsByHolidayDateAndHolidayNameIgnoreCaseAndIdNot(LocalDate holidayDate, String holidayName, Long id);

    boolean existsByHolidayDateAndHolidayNameIgnoreCase(LocalDate holidayDate, String holidayName);
}
