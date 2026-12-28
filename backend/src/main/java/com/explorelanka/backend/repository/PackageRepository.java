package com.explorelanka.backend.repository;
import com.explorelanka.backend.entity.TourPackage;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PackageRepository extends JpaRepository<TourPackage, Long> {
}
