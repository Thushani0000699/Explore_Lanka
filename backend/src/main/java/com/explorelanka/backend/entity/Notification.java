package com.explorelanka.backend.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(length = 2000)
    private String message;
    @Column(name = "is_read")
    private boolean read;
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
    public boolean isRead() {
        return read;
    }
    public void setRead(boolean value) {
        this.read = value;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime value) {
        this.createdAt = value;
    }

}
