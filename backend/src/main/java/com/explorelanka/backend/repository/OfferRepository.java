package com.explorelanka.backend.repository;
import com.explorelanka.backend.entity.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OfferRepository extends JpaRepository<Offer, Long> {
}
