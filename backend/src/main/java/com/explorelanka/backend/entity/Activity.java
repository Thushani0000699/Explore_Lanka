package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "activities")
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long activityId;
    @Column(length = 255)
    private String name;
    @Column(length = 2000)
    private String description;
    private BigDecimal price;
    private int duration;
    public Long getActivityId() {

        return activityId;
    }
    public void setActivityId(Long value) {

        this.activityId = value;
    }
    public String getName() {

        return name;
    }
    public void setName(String value) {

        this.name = value;
    }
    public String getDescription() {

        return description;
    }
    public void setDescription(String value) {

        this.description = value;
    }
    public BigDecimal getPrice() {

        return price;
    }
    public void setPrice(BigDecimal value) {

        this.price = value;
    }
    public int getDuration() {

        return duration;
    }
    public void setDuration(int value) {

        this.duration = value;
    }

}
