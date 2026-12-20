package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class GroupSizeFilterTest {
    private final GroupSizeFilter filter = new GroupSizeFilter();
    private RecommendationRequest createRequest() {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                5,
                Set.of(),
                false,
                false,
                false
        );
    }
    @Test
    void shouldAcceptPlaceWithSufficientCapacity() {
        Place place = new Place();
        place.setMaxGroupSize(10);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptPlaceAtExactCapacity() {
        Place place = new Place();
        place.setMaxGroupSize(5);
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithInsufficientCapacity() {
        Place place = new Place();
        place.setMaxGroupSize(3);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithUnknownCapacity() {
        Place place = new Place();
        place.setMaxGroupSize(null);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithZeroCapacity() {
        Place place = new Place();
        place.setMaxGroupSize(0);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithNegativeCapacity() {
        Place place = new Place();
        place.setMaxGroupSize(-5);
        assertFalse(filter.matches(place, createRequest()));
    }
}