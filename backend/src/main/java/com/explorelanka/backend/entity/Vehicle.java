package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long vehicleId;
    @Column(length = 255, nullable = false, unique = true)
    private String vehicleNumber;
    @Column(length = 255)
    private String vehicleType;
    private int capacity;
    @Column(length = 255)
    private String driverName;
    private boolean availability;
    public Long getVehicleId() {
        return vehicleId;
    }
    public void setVehicleId(Long value) {
        this.vehicleId = value;
    }
    public String getVehicleNumber() {
        return vehicleNumber;
    }
    public void setVehicleNumber(String value) {
        this.vehicleNumber = value;
    }
    public String getVehicleType() {
        return vehicleType;
    }
    public void setVehicleType(String value) {
        this.vehicleType = value;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int value) {
        this.capacity = value;
    }
    public String getDriverName() {
        return driverName;
    }
    public void setDriverName(String value) {
        this.driverName = value;
    }
    public boolean isAvailability() {
        return availability;
    }
    public void setAvailability(boolean value) {
        this.availability = value;
    }

}
