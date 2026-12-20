package com.bbsrexplore.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
public record RecommendationRequest(
        @NotNull
        @DecimalMin("0.0")
        BigDecimal budgetMax,
        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        @DecimalMax("100.0")
        BigDecimal maxDistanceKm,
        @NotNull
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        BigDecimal latitude,
        @NotNull
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        BigDecimal longitude,
        @NotNull
        LocalDateTime availableFrom,
        @NotNull
        LocalDateTime availableUntil,
        @NotNull
        @Min(1)
        Integer groupSize,
        @Size(max = 20)
        Set<@NotNull @Positive Integer> requiredCategoryIds,
        @NotNull
        Boolean requiresAccessibility,
        @NotNull
        Boolean requiresParking,
        @NotNull
        Boolean requiresRestroom
) {
    @AssertTrue(message = "Available end time must be after start time")
    public boolean isTimeWindowValid() {
        return availableFrom != null
                && availableUntil != null
                && availableUntil.isAfter(availableFrom);
    }
}