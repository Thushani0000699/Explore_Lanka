package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.LocalDate;
@Service
@Transactional
public class EventRegistrationService {
    private final EventRegistrationRepository registrations;
    private final EventRepository events;
    private final UserRepository users;
    private final NotificationService notifications;
    public EventRegistrationService(EventRegistrationRepository registrations, EventRepository events,
            UserRepository users, NotificationService notifications) {
        this.registrations = registrations;
        this.events = events;
        this.users = users;
        this.notifications = notifications;
    }
    public List<EventRegistration> mine(String email) {
        return registrations.findByUserEmail(email);
    }
    public EventRegistration join(Long id, String email) {
        Event event = events.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        if (!event.isAvailability() || event.getDate().isBefore(LocalDate.now()))
            throw new IllegalArgumentException("This event is not accepting registrations");
        if (registrations.findByEventEventIdAndUserEmail(id, email).isPresent())
            throw new IllegalArgumentException("You are already registered for this event");
        EventRegistration r = new EventRegistration();
        r.setEvent(event);
        r.setUser(users.findByEmail(email).orElseThrow());
        registrations.save(r);
        notifications.send(r.getUser(),
                "You are registered for " + event.getEventName() + " on " + event.getDate() + ".");
        return r;
    }
    public void leave(Long id, String email) {
        registrations.delete(registrations.findByEventEventIdAndUserEmail(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found")));
    }
}
