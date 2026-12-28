package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record PackageDTO(@NotBlank @Size(max = 150) String packageName, @NotNull Long destinationId,
        @Min(1) @Max(90) int duration,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @NotBlank @Size(max = 2000) String description, @Size(max = 500) String imageUrl, boolean availability) {
}
