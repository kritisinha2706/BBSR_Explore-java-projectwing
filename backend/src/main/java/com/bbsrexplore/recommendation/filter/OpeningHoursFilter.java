package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;
import java.util.Locale;
@Component
public class OpeningHoursFilter implements ConstraintFilter {
    private final ObjectMapper objectMapper;
    public OpeningHoursFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    @Override
    public boolean matches(Place place, RecommendationRequest request) {
        if (place.getOpeningHours() == null
                || place.getOpeningHours().isBlank()
                || place.getEstimatedVisitDurationMinutes() == null
                || place.getEstimatedVisitDurationMinutes() <= 0
                || request.availableFrom() == null
                || request.availableUntil() == null
                || !request.availableUntil().isAfter(request.availableFrom())) {
            return false;
        }
        try {
            JsonNode hours = objectMapper.readTree(
                    place.getOpeningHours());
            if (hours != null && hours.isTextual()) {
                hours = objectMapper.readTree(hours.asText());
            }
            if (hours == null || !hours.isObject()) {
                return false;
            }
            LocalDate date = request.availableFrom()
                    .toLocalDate().minusDays(1);
            LocalDate lastDate = request.availableUntil()
                    .toLocalDate();
            while (!date.isAfter(lastDate)) {
                String day = date.getDayOfWeek()
                        .name().toLowerCase(Locale.ROOT);
                JsonNode dayHours = hours.get(day);
                if (dayHours != null && dayHours.isTextual()) {
                    String[] intervals = dayHours.asText().split(",");
                    for (String interval : intervals) {
                        String[] times = interval.trim().split("-");
                        if (times.length != 2) {
                            continue;
                        }
                        try {
                            LocalTime opening =
                                    LocalTime.parse(times[0].trim());
                            LocalTime closing =
                                    LocalTime.parse(times[1].trim());
                            LocalDateTime openTime =
                                    date.atTime(opening);
                            LocalDateTime closeTime =
                                    date.atTime(closing);
                            if (closing.isBefore(opening)) {
                                closeTime = closeTime.plusDays(1);
                            }
                            LocalDateTime start =
                                    openTime.isAfter(request.availableFrom())
                                            ? openTime
                                            : request.availableFrom();
                            LocalDateTime end =
                                    closeTime.isBefore(request.availableUntil())
                                            ? closeTime
                                            : request.availableUntil();
                            if (end.isAfter(start)
                                    && Duration.between(start, end).toMinutes()
                                    >= place.getEstimatedVisitDurationMinutes()) {
                                return true;
                            }
                        } catch (java.time.DateTimeException e) {
                            continue;
                        }
                    }
                }
                date = date.plusDays(1);
            }
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            return false;
        }
        return false;
    }
}