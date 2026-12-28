package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "offers")
public class Offer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long offerId;
    @Column(length = 255)
    private String title;
    @Column(length = 2000)
    private String description;
    private int discountPercentage;
    private LocalDate startDate;
    private LocalDate endDate;
    @ManyToOne(optional = false)
    @JoinColumn(name = "package_id")
    private TourPackage tourPackage;
    public Long getOfferId() {
        return offerId;
    }
    public void setOfferId(Long value) {
        this.offerId = value;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String value) {
        this.title = value;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String value) {
        this.description = value;
    }
    public int getDiscountPercentage() {
        return discountPercentage;
    }
    public void setDiscountPercentage(int value) {
        this.discountPercentage = value;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public void setStartDate(LocalDate value) {
        this.startDate = value;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDate value) {
        this.endDate = value;
    }
    public TourPackage getTourPackage() {
        return tourPackage;
    }
    public void setTourPackage(TourPackage value) {
        this.tourPackage = value;
    }

}
