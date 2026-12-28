package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.*;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
@Service
@Transactional
public class FeedbackService {
    private final FeedbackRepository feedback;
    private final UserRepository users;
    public FeedbackService(FeedbackRepository feedback, UserRepository users) {
        this.feedback = feedback;
        this.users = users;
    }
    public List<Feedback> list() {
        return feedback.findAll();
    }
    public List<Map<String, Object>> reviews() {
        return list().stream().map(f -> Map.<String, Object>of("id", f.getId(), "name", f.getUser().getName(),
                "message", f.getMessage(), "rating", f.getRating())).toList();
    }
    public Feedback create(FeedbackRequest d, String email) {
        Feedback f = new Feedback();
        f.setUser(users.findByEmail(email).orElseThrow());
        f.setCreatedAt(LocalDateTime.now());
        f.setMessage(d.message());
        f.setRating(d.rating());
        return feedback.save(f);
    }
    public Feedback respond(Long id, String response) {
        Feedback f = feedback.findById(id).orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));
        f.setResponse(response);
        return feedback.save(f);
    }
    public void delete(Long id) {
        Feedback f = feedback.findById(id).orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));
        feedback.delete(f);
    }
}
