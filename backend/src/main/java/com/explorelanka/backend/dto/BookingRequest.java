package com.explorelanka.backend.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public record BookingRequest(Long touristId, @NotNull Long packageId, @NotNull @FutureOrPresent LocalDate bookingDate,
        @Min(1) @Max(50) int numberOfPeople, @Size(max = 2000) String specialRequests,
        @Valid Customization customization) {
    public record Customization(@Size(max = 255) String hotelPreference, @Size(max = 255) String transportPreference,
            @Size(max = 1000) String activities, @Size(max = 255) String mealPreference) {
    }
}
