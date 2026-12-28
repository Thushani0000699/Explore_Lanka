package com.explorelanka.backend.controller;
import com.explorelanka.backend.entity.Activity;
import com.explorelanka.backend.dto.ActivityDTO;
import com.explorelanka.backend.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController
@RequestMapping("/api/activities")
public class ActivityController {
    private final ActivityService service;
    public ActivityController(ActivityService service) {

        this.service = service;
    }
    //View all Activities
    @GetMapping
    public List<Activity> list() {

        return service.findAll();
    }
    @GetMapping("/{id}")
    public Activity get(@PathVariable Long id) {

        return service.findById(id);
    }
    //Create all Activities
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('EVENT_MANAGER')")
    public Activity create(@Valid @RequestBody ActivityDTO dto) {

        return service.create(dto);
    }
    //Update activities
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EVENT_MANAGER')") //Trigger validations
    public Activity update(@PathVariable Long id, @Valid @RequestBody ActivityDTO dto) {
        return service.update(id, dto);
    }
    //Delete activities
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('EVENT_MANAGER')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
