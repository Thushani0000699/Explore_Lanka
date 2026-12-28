package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record VehicleDTO(@NotBlank @Size(max = 30) String vehicleNumber, @NotBlank @Size(max = 80) String vehicleType,
        @Min(1) @Max(100) int capacity, @NotBlank @Size(max = 150) String driverName, boolean availability) {
}
