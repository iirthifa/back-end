package com.bit.backend.repositories;

import com.bit.backend.entities.WorkingCalendarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkingCalendarRepository extends JpaRepository<WorkingCalendarEntity, Long> {

    Optional<WorkingCalendarEntity> findByDayOfWeek(Integer dayOfWeek);
}
