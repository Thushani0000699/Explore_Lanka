package com.explorelanka.backend.controller;
import com.explorelanka.backend.dto.*;
import com.explorelanka.backend.entity.Booking;
import com.explorelanka.backend.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasAnyAuthority('TOURIST','BOOKING_MANAGER')")
public class BookingController {
    private final BookingService service;
    public BookingController(BookingService service) {
        this.service = service;
    }
    @GetMapping
    public List<Booking> list(Authentication a) {
        return service.list(a);
    }
    @GetMapping("/{id}")
    public Booking get(@PathVariable Long id, Authentication a) {
        return service.get(id, a);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@Valid @RequestBody BookingRequest d, Authentication a) {
        return service.create(d, a);
    }
    @PutMapping("/{id}")
    public Booking update(@PathVariable Long id, @Valid @RequestBody BookingRequest d, Authentication a) {
        return service.update(id, d, a);
    }
    @PatchMapping("/{id}/status")
    public Booking status(@PathVariable Long id, @Valid @RequestBody StatusRequest d, Authentication a) {
        return service.status(id, d.status(), a);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('BOOKING_MANAGER')")
    public void delete(@PathVariable Long id, Authentication a) {
        service.delete(id, a);
    }
}
