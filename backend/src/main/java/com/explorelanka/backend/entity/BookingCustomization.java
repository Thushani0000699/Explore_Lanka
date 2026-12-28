package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "booking_customizations")
public class BookingCustomization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String hotelPreference;
    private String transportPreference;
    @Column(length = 1000)
    private String activities;
    private String mealPreference;
    public Long getId() {
        return id;
    }
    public void setId(Long value) {
        this.id = value;
    }
    public String getHotelPreference() {
        return hotelPreference;
    }
    public void setHotelPreference(String value) {
        this.hotelPreference = value;
    }
    public String getTransportPreference() {
        return transportPreference;
    }
    public void setTransportPreference(String value) {
        this.transportPreference = value;
    }
    public String getActivities() {
        return activities;
    }
    public void setActivities(String value) {
        this.activities = value;
    }
    public String getMealPreference() {
        return mealPreference;
    }
    public void setMealPreference(String value) {
        this.mealPreference = value;
    }

}
