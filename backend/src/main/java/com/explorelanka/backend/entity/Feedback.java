package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "feedback")
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(length = 2000)
    private String message;
    private int rating;
    @Column(length = 2000)
    private String response;
    private LocalDateTime createdAt;
    public Long getId() {
        return id;
    }
    public void setId(Long value) {
        this.id = value;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User value) {
        this.user = value;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String value) {
        this.message = value;
    }
    public int getRating() {
        return rating;
    }
    public void setRating(int value) {
        this.rating = value;
    }
    public String getResponse() {
        return response;
    }
    public void setResponse(String value) {
        this.response = value;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime value) {
        this.createdAt = value;
    }

}
