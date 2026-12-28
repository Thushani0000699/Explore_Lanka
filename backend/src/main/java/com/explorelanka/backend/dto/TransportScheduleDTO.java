package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record TransportScheduleDTO(@NotNull Long vehicleId, @NotNull @FutureOrPresent LocalDate date,
        @NotBlank @Size(max = 150) String pickupLocation, @NotBlank @Size(max = 150) String dropLocation) {
}
