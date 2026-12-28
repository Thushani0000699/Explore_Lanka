package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
public record StatusRequest(@NotBlank @Pattern(regexp = "APPROVED|REJECTED|COMPLETED|CANCELLED") String status) {
}
