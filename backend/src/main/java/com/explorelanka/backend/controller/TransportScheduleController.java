package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.TransportSchedule;
import com.explorelanka.backend.dto.TransportScheduleDTO;
import com.explorelanka.backend.service.TransportScheduleService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/schedules")
public class TransportScheduleController {
    private final TransportScheduleService service;
    public TransportScheduleController(TransportScheduleService service) {
        this.service = service;
    }
    @GetMapping
    public List<TransportSchedule> list() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public TransportSchedule get(@PathVariable Long id) {
        return service.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TRANSPORT_MANAGER')")
    public TransportSchedule create(@Valid @RequestBody TransportScheduleDTO dto) {
        return service.create(dto);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('TRANSPORT_MANAGER')")
    public TransportSchedule update(@PathVariable Long id, @Valid @RequestBody TransportScheduleDTO dto) {
        return service.update(id, dto);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('TRANSPORT_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
