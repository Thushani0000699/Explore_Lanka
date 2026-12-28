package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.Offer;
import com.explorelanka.backend.dto.OfferDTO;
import com.explorelanka.backend.service.OfferService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/offers")
public class OfferController {
    private final OfferService service;
    public OfferController(OfferService service) {
        this.service = service;
    }
    @GetMapping
    public List<Offer> list() {
        return service.findAll();
    }
    @GetMapping("/{id}")
    public Offer get(@PathVariable Long id) {
        return service.findById(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MARKETING_MANAGER')")
    public Offer create(@Valid @RequestBody OfferDTO dto) {
        return service.create(dto);
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MARKETING_MANAGER')")
    public Offer update(@PathVariable Long id, @Valid @RequestBody OfferDTO dto) {
        return service.update(id, dto);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('MARKETING_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
