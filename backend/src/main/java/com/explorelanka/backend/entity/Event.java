package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long eventId;
    @Column(length = 255)
    private String eventName;
    @Column(length = 2000)
    private String description;
    @Column(length = 255)
    private String location;
    private LocalDate date;
    @Column(length = 500)
    private String imageUrl;
    private boolean availability;
    public Long getEventId() {
        return eventId;
    }
    public void setEventId(Long value) {
        this.eventId = value;
    }
    public String getEventName() {
        return eventName;
    }
    public void setEventName(String value) {
        this.eventName = value;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String value) {
        this.description = value;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String value) {
        this.location = value;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate value) {
        this.date = value;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String value) {
        this.imageUrl = value;
    }
    public boolean isAvailability() {
        return availability;
    }
    public void setAvailability(boolean value) {
        this.availability = value;
    }

}
