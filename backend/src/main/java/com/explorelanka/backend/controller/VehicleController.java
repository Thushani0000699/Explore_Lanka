package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.Vehicle;
import com.explorelanka.backend.dto.VehicleDTO;
import com.explorelanka.backend.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleService service;
    public VehicleController(VehicleService service) {
        this.service = service;
    }
    @GetMapping
    public List<Vehicle> list() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public Vehicle get(@PathVariable Long id) {
        return service.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TRANSPORT_MANAGER')")
    public Vehicle create(@Valid @RequestBody VehicleDTO dto) {
        return service.create(dto);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('TRANSPORT_MANAGER')")
    public Vehicle update(@PathVariable Long id, @Valid @RequestBody VehicleDTO dto) {
        return service.update(id, dto);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('TRANSPORT_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
