package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "tour_packages")
public class TourPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long packageId;
    @Column(length = 255)
    private String packageName;
    @ManyToOne(optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;
    private int duration;
    private BigDecimal price;
    @Column(length = 2000)
    private String description;
    @Column(length = 500)
    private String imageUrl;
    private boolean availability;
    public Long getPackageId() {
        return packageId;
    }
    public void setPackageId(Long value) {
        this.packageId = value;
    }
    public String getPackageName() {
        return packageName;
    }
    public void setPackageName(String value) {
        this.packageName = value;
    }
    public Destination getDestination() {
        return destination;
    }
    public void setDestination(Destination value) {
        this.destination = value;
    }
    public int getDuration() {
        return duration;
    }
    public void setDuration(int value) {
        this.duration = value;
    }
    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal value) {
        this.price = value;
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
    public boolean isAvailability() {
        return availability;
    }
    public void setAvailability(boolean value) {
        this.availability = value;
    }

}
