package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "destinations")
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long destinationId;
    @Column(length = 255)
    private String name;
    @Column(length = 255)
    private String location;
    @Column(length = 2000)
    private String description;
    @Column(length = 500)
    private String imageUrl;
    @Column(length = 255)
    private String category;
    private boolean availability;
    public Long getDestinationId() {
        return destinationId;
    }
    public void setDestinationId(Long value) {
        this.destinationId = value;
    }
    public String getName() {
        return name;
    }
    public void setName(String value) {
        this.name = value;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String value) {
        this.location = value;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String value) {
        this.description = value;
    }
    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String value) {
        this.imageUrl = value;
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String value) {
        this.category = value;
    }
    public boolean isAvailability() {
        return availability;
    }
    public void setAvailability(boolean value) {
        this.availability = value;
    }

}
