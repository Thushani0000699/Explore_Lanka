package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.Event;
import com.explorelanka.backend.dto.EventDTO;
import com.explorelanka.backend.service.EventService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;
    public EventController(EventService service) {

        this.service = service;
    }
    //View all events
    @GetMapping
    public List<Event> list() {

        return service.findAll();
    }
    //Retrieve the updated event
    @GetMapping("/{id}")
    public Event get(@PathVariable Long id) {

        return service.findById(id);
    }
    //Create the event
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('EVENT_MANAGER')")
    public Event create(@Valid @RequestBody EventDTO dto) {

        return service.create(dto);
    }
    //Update the event
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EVENT_MANAGER')")
    public Event update(@PathVariable Long id, @Valid @RequestBody EventDTO dto) {

        return service.update(id, dto);
    }
    //Delete events
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('EVENT_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
