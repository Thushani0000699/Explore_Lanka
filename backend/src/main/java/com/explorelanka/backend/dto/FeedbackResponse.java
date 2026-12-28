package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
public record FeedbackResponse(@NotBlank @Size(max = 2000) String response) {
}
