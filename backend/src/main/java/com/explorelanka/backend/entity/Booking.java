package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "tourist_id")
    private User tourist;
    @ManyToOne(optional = false)
    @JoinColumn(name = "package_id")
    private TourPackage tourPackage;
    @Column(nullable = false)
    private LocalDate bookingDate;
    private int numberOfPeople;
    private String status;
    @Column(length = 2000)
    private String specialRequests;
    @Column(precision = 14, scale = 2)
    private BigDecimal totalPrice;
    private int discountPercentage;
    public int getDiscountPercentage() {
        return discountPercentage;
    }
    public void setDiscountPercentage(int value) {
        discountPercentage = value;
    }
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "customization_id")
    private BookingCustomization customization;
    @Version
    private long version;
    public Long getBookingId() {
        return bookingId;
    }
    public void setBookingId(Long value) {
        this.bookingId = value;
    }
    public User getTourist() {
        return tourist;
    }
    public void setTourist(User value) {
        this.tourist = value;
    }
    public TourPackage getTourPackage() {
        return tourPackage;
    }
    public void setTourPackage(TourPackage value) {
        this.tourPackage = value;
    }
    public LocalDate getBookingDate() {
        return bookingDate;
    }
    public void setBookingDate(LocalDate value) {
        this.bookingDate = value;
    }
    public int getNumberOfPeople() {
        return numberOfPeople;
    }
    public void setNumberOfPeople(int value) {
        this.numberOfPeople = value;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String value) {
        this.status = value;
    }
    public String getSpecialRequests() {
        return specialRequests;
    }
    public void setSpecialRequests(String value) {
        this.specialRequests = value;
    }
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    public void setTotalPrice(BigDecimal value) {
        this.totalPrice = value;
    }
    public BookingCustomization getCustomization() {
        return customization;
    }
    public void setCustomization(BookingCustomization value) {
        this.customization = value;
    }
    public long getVersion() {
        return version;
    }
    public void setVersion(long value) {
        this.version = value;
    }

}
