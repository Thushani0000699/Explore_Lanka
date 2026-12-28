package com.explorelanka.backend.controller;
import com.explorelanka.backend.service.DashboardService;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.Map;
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service) {
        this.service = service;
    }
    @GetMapping
    public Map<String, Object> summary(Authentication authentication) {
        return service.summary(authentication);
    }
}
