package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
public record ProfileDTO(@NotBlank @Size(max = 150) String name) {
}
