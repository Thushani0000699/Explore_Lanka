package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.EventRegistration;
import com.explorelanka.backend.service.EventRegistrationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import java.util.List;
@RestController
@RequestMapping("/api/event-registrations")
@PreAuthorize("hasAuthority('TOURIST')")
public class EventRegistrationController {
    private final EventRegistrationService service;
    public EventRegistrationController(EventRegistrationService service) {

        this.service = service;
    }
    @GetMapping
    public List<EventRegistration> mine(Authentication a) {

        return service.mine(a.getName());
    }
    @PostMapping("/{eventId}")
    public EventRegistration join(@PathVariable Long eventId, Authentication a) {
        return service.join(eventId, a.getName());
    }
    @DeleteMapping("/{eventId}")
    public void leave(@PathVariable Long eventId, Authentication a) {
        service.leave(eventId, a.getName());
    }
}
