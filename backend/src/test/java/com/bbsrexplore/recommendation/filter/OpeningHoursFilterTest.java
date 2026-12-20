package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class OpeningHoursFilterTest {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OpeningHoursFilter filter =
            new OpeningHoursFilter(objectMapper);
    private RecommendationRequest createRequest() {
        return createRequest(
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0)
        );
    }
    private RecommendationRequest createRequest(
            LocalDateTime from, LocalDateTime until) {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                from,
                until,
                2,
                Set.of(),
                false,
                false,
                false
        );
    }
    private Place createPlace(String hours, Integer duration) {
        Place place = new Place();
        place.setOpeningHours(hours);
        place.setEstimatedVisitDurationMinutes(duration);
        return place;
    }
    @Test
    void shouldAcceptOpenPlace() {
        Place place = createPlace(
                "{\"friday\":\"09:00-17:00\"}", 60);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptPlaceWithExactAvailableDuration() {
        Place place = createPlace(
                "{\"friday\":\"11:00-12:00\"}", 60);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithInsufficientOpeningTime() {
        Place place = createPlace(
                "{\"friday\":\"11:30-17:00\"}", 60);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceOpeningAfterAvailableTime() {
        Place place = createPlace(
                "{\"friday\":\"14:00-20:00\"}", 60);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectClosedPlace() {
        Place place = createPlace(
                "{\"friday\":\"closed\"}", 60);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectUnknownOpeningHours() {
        Place place = createPlace(null, 60);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectInvalidJson() {
        Place place = createPlace("invalid-json", 60);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptMultipleOpeningIntervals() {
        Place place = createPlace(
                "{\"friday\":\"06:00-08:00,10:00-13:00\"}", 60);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectWhenNoContinuousIntervalIsLongEnough() {
        Place place = createPlace(
                "{\"friday\":\"10:00-10:45,11:00-11:45\"}", 60);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldHandleOvernightOpeningHours() {
        Place place = createPlace(
                "{\"friday\":\"22:00-02:00\"}", 60);
        RecommendationRequest request = createRequest(
                LocalDateTime.of(2027, 1, 2, 0, 0),
                LocalDateTime.of(2027, 1, 2, 1, 0)
        );
        assertTrue(filter.matches(place, request));
    }
    @Test
    void shouldHandleDoubleEncodedJson() throws Exception {
        String hours = objectMapper.writeValueAsString(
                "{\"friday\":\"09:00-17:00\"}");
        Place place = createPlace(hours, 60);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectUnknownVisitDuration() {
        Place place = createPlace(
                "{\"friday\":\"09:00-17:00\"}", null);
       assertFalse(filter.matches(place, createRequest()));
    }
}