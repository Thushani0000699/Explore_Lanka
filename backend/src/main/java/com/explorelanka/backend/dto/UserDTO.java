package com.explorelanka.backend.dto;
import jakarta.validation.constraints.*;
public record UserDTO(@NotBlank @Size(max = 150) String name, @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 10, max = 72) @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).*$", message = "Password requires uppercase, lowercase and a number") String password) {
}
