package com.explorelanka.backend.service;
import com.explorelanka.backend.entity.*;
import com.explorelanka.backend.dto.EventDTO;
import com.explorelanka.backend.repository.*;
import com.explorelanka.backend.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
@Service
public class EventService extends CrudService<Event, EventDTO> {

    public EventService(EventRepository repository) {
        super(repository);
    }
    protected Event newEntity() {
        return new Event();
    }
    protected void apply(Event e, EventDTO d) {
        e.setEventName(d.eventName());
        e.setDescription(d.description());
        e.setLocation(d.location());
        e.setDate(d.date());
        e.setImageUrl(d.imageUrl());
        e.setAvailability(d.availability());

    }
}
