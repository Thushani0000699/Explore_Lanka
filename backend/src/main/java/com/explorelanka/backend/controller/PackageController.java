package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.TourPackage;
import com.explorelanka.backend.dto.PackageDTO;
import com.explorelanka.backend.service.PackageService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/packages")
public class PackageController {
    private final PackageService service;
    public PackageController(PackageService service) {
        this.service = service;
    }
    @GetMapping
    public List<TourPackage> list(@RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) Integer maxDuration) {
        return service.search(q, category, maxPrice, maxDuration);
    }
    @GetMapping("/{id}")
    public TourPackage get(@PathVariable Long id) {
        return service.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TOURISM_OPERATION_MANAGER')")
    public TourPackage create(@Valid @RequestBody PackageDTO dto) {
        return service.create(dto);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('TOURISM_OPERATION_MANAGER')")
    public TourPackage update(@PathVariable Long id, @Valid @RequestBody PackageDTO dto) {
        return service.update(id, dto);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('TOURISM_OPERATION_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
