package com.explorelanka.backend.repository;
import com.explorelanka.backend.entity.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    List<EventRegistration> findByUserEmail(String email);
    Optional<EventRegistration> findByEventEventIdAndUserEmail(Long eventId, String email);
}
