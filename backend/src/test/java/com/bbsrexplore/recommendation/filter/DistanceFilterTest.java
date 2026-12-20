package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class DistanceFilterTest {
    private final DistanceFilter filter = new DistanceFilter();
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
    void shouldAcceptPlaceWithinDistance() {
        Place place = new Place();
        place.setLatitude(new BigDecimal("20.3000"));
        place.setLongitude(new BigDecimal("85.8300"));
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptPlaceAtSameLocation() {
        Place place = new Place();
        place.setLatitude(new BigDecimal("20.2961"));
        place.setLongitude(new BigDecimal("85.8245"));
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceOutsideDistance() {
        Place place = new Place();
        place.setLatitude(new BigDecimal("20.5000"));
        place.setLongitude(new BigDecimal("85.8245"));
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithMissingLatitude() {
        Place place = new Place();
        place.setLatitude(null);
        place.setLongitude(new BigDecimal("85.8245"));
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithMissingLongitude() {
        Place place = new Place();
        place.setLatitude(new BigDecimal("20.2961"));
        place.setLongitude(null);
        assertFalse(filter.matches(place, createRequest()));
    }
}