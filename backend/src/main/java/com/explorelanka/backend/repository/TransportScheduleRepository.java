package com.explorelanka.backend.repository;
import com.explorelanka.backend.entity.TransportSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransportScheduleRepository extends JpaRepository<TransportSchedule, Long> {
}
