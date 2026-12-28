package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "transport_schedules", uniqueConstraints = @UniqueConstraint(columnNames = {"vehicle_id", "date"}))
public class TransportSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scheduleId;
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;
    private LocalDate date;
    @Column(length = 255)
    private String pickupLocation;
    @Column(length = 255)
    private String dropLocation;
    public Long getScheduleId() {
        return scheduleId;
    }
    public void setScheduleId(Long value) {
        this.scheduleId = value;
    }
    public Vehicle getVehicle() {
        return vehicle;
    }
    public void setVehicle(Vehicle value) {
        this.vehicle = value;
    }
    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate value) {
        this.date = value;
    }
    public String getPickupLocation() {
        return pickupLocation;
    }
    public void setPickupLocation(String value) {
        this.pickupLocation = value;
    }
    public String getDropLocation() {
        return dropLocation;
    }
    public void setDropLocation(String value) {
        this.dropLocation = value;
    }

}
