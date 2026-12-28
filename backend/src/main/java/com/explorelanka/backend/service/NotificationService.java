package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
@Service
@Transactional
public class NotificationService {
    private final NotificationRepository repository;
    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }
    public void send(User user, String message) {
        Notification n = new Notification();
        n.setUser(user);
        n.setMessage(message);
        n.setCreatedAt(LocalDateTime.now());
        repository.save(n);
    }
    public List<Notification> list(String email) {
        return repository.findByUserEmailOrderByCreatedAtDesc(email);
    }
    public void read(Long id, String email) {
        Notification n = repository.findById(id).orElseThrow(
                () -> new com.explorelanka.backend.exception.ResourceNotFoundException("Notification not found"));
        if (!n.getUser().getEmail().equals(email))
            throw new org.springframework.security.access.AccessDeniedException("Not your notification");
        n.setRead(true);
        repository.save(n);
    }
}
