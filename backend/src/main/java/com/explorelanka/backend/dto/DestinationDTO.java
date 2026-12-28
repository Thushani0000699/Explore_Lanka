package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record DestinationDTO(@NotBlank @Size(max = 150) String name, @NotBlank @Size(max = 150) String location,
        @NotBlank @Size(max = 2000) String description, @Size(max = 500) String imageUrl,
        @NotBlank @Size(max = 80) String category, boolean availability) {
}
