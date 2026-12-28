package com.explorelanka.backend.dto;

import java.time.LocalDate;

public class BookingDTO {
    private Long touristId;
    private Long packageId;
    private LocalDate bookingDate;
    private int numberOfPeople;
    private String specialRequests;

    public BookingDTO() {
    }

    // getters and setters
    public Long getTouristId() {
        return touristId;
    }
    public void setTouristId(Long touristId) {
        this.touristId = touristId;
    }
    public Long getPackageId() {
        return packageId;
    }
    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }
    public LocalDate getBookingDate() {
        return bookingDate;
    }
    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }
    public int getNumberOfPeople() {
        return numberOfPeople;
    }
    public void setNumberOfPeople(int numberOfPeople) {
        this.numberOfPeople = numberOfPeople;
    }
    public String getSpecialRequests() {
        return specialRequests;
    }
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
}
