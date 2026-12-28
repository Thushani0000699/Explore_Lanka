package com.explorelanka.backend.controller;
import com.explorelanka.backend.service.ImageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.Map;
import java.io.IOException;
@RestController
@RequestMapping("/api/images")
public class ImageController {
    private final ImageService service;
    public ImageController(ImageService service) {
        this.service = service;
    }
    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasAnyAuthority('TOURISM_OPERATION_MANAGER','EVENT_MANAGER')")
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return Map.of("url", service.upload(file));
    }
}
