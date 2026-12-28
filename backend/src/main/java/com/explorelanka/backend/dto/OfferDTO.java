package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record OfferDTO(@NotBlank @Size(max = 150) String title, @NotBlank @Size(max = 2000) String description,
        @Min(1) @Max(90) int discountPercentage, @NotNull LocalDate startDate, @NotNull LocalDate endDate,
        @NotNull Long packageId) {
}
