package com.explorelanka.backend.repository;
import com.explorelanka.backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTouristEmail(String email);
}
