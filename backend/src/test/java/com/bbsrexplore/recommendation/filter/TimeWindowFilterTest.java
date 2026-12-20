package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class TimeWindowFilterTest {
    private final TimeWindowFilter filter = new TimeWindowFilter();
    private RecommendationRequest createRequest() {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                2,
                Set.of(),
                false,
                false,
                false
        );
    }
    @Test
    void shouldAcceptPlaceWithinAvailableTime() {
        Place place = new Place();
        place.setEstimatedVisitDurationMinutes(60);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptPlaceAtExactTimeLimit() {
        Place place = new Place();
        place.setEstimatedVisitDurationMinutes(120);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceExceedingAvailableTime() {
        Place place = new Place();
        place.setEstimatedVisitDurationMinutes(150);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithUnknownDuration() {
        Place place = new Place();
        place.setEstimatedVisitDurationMinutes(null);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithZeroDuration() {
        Place place = new Place();
        place.setEstimatedVisitDurationMinutes(0);
        assertFalse(filter.matches(place, createRequest()));
    }
   @Test
    void shouldRejectPlaceWithNegativeDuration() {
        Place place = new Place();
        place.setEstimatedVisitDurationMinutes(-30);
        assertFalse(filter.matches(place, createRequest()));
    }
}