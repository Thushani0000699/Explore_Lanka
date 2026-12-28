package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record ActivityDTO(@NotBlank @Size(max = 150) String name, @NotBlank @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.00") BigDecimal price, @Min(1) @Max(1440) int duration) {
}
