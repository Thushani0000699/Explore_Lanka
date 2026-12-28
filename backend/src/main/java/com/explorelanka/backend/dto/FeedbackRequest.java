package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
public record FeedbackRequest(@NotBlank @Size(max = 2000) String message, @Min(1) @Max(5) int rating) {
}
