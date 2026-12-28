package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record EventDTO(@NotBlank @Size(max = 150)
                       String eventName,
                       @NotBlank @Size(max = 2000)
                       String description,
        @NotBlank @Size(max = 150) String location,
                       @NotNull @FutureOrPresent LocalDate date,
        @Size(max = 500) String imageUrl, boolean availability) {
}
