package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.Destination;
import com.explorelanka.backend.dto.DestinationDTO;
import com.explorelanka.backend.service.DestinationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/destinations")
public class DestinationController {
    private final DestinationService service;
    public DestinationController(DestinationService service) {
        this.service = service;
    }
    @GetMapping
    public List<Destination> list() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public Destination get(@PathVariable Long id) {
        return service.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TOURISM_OPERATION_MANAGER')")
    public Destination create(@Valid @RequestBody DestinationDTO dto) {
        return service.create(dto);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('TOURISM_OPERATION_MANAGER')")
    public Destination update(@PathVariable Long id, @Valid @RequestBody DestinationDTO dto) {
        return service.update(id, dto);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('TOURISM_OPERATION_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
