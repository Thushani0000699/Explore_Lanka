package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.*;
import com.explorelanka.backend.service.*;
import com.explorelanka.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api")
public class AccountController {
    private final UserService users;
    private final NotificationService notifications;
    private final FeedbackService feedback;
    private final UserRepository repository;
    public AccountController(UserService users, NotificationService notifications, FeedbackService feedback,
            UserRepository repository) {
        this.users = users;
        this.notifications = notifications;
        this.feedback = feedback;
        this.repository = repository;
    }
    @GetMapping("/me")
    public User me(Authentication a) {
        return users.current(a.getName());
    }
    @PutMapping("/me")
    public User update(@Valid @RequestBody ProfileDTO d, Authentication a) {
        return users.update(a.getName(), d);
    }
    @GetMapping("/tourists")
    @PreAuthorize("hasAuthority('BOOKING_MANAGER')")
    public List<User> tourists() {
        return repository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName().equals("TOURIST"))).toList();
    }
    @GetMapping("/notifications")
    public List<Notification> notifications(Authentication a) {
        return notifications.list(a.getName());
    }
    @PatchMapping("/notifications/{id}/read")
    public void read(@PathVariable Long id, Authentication a) {
        notifications.read(id, a.getName());
    }
    @GetMapping("/reviews")
    public List<Map<String, Object>> reviews() {
        return feedback.reviews();
    }
    @GetMapping("/feedback")
    public List<Feedback> feedback(Authentication a) {
        boolean staff = a.getAuthorities().stream().anyMatch(r -> r.getAuthority().equals("MARKETING_MANAGER"));
        return feedback.list().stream().filter(f -> staff || f.getUser().getEmail().equals(a.getName())).toList();
    }
    @PostMapping("/feedback")
    @PreAuthorize("hasAuthority('TOURIST')")
    public Feedback create(@Valid @RequestBody FeedbackRequest d, Authentication a) {
        return feedback.create(d, a.getName());
    }
    @PutMapping("/feedback/{id}/response")
    @PreAuthorize("hasAuthority('MARKETING_MANAGER')")
    public Feedback respond(@PathVariable Long id, @Valid @RequestBody FeedbackResponse d) {
        return feedback.respond(id, d.response());
    }
    @DeleteMapping("/feedback/{id}")
    @PreAuthorize("hasAuthority('MARKETING_MANAGER')")
    public void delete(@PathVariable Long id) {
        feedback.delete(id);
    }
}
