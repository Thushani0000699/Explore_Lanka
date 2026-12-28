package com.explorelanka.backend.repository;
import com.explorelanka.backend.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
