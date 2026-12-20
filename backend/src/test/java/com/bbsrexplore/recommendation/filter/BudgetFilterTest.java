package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class BudgetFilterTest {
    private final BudgetFilter filter = new BudgetFilter();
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
    void shouldAcceptPlaceWithinBudget() {
        Place place = new Place();
        place.setMaxPrice(new BigDecimal("300"));
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptPlaceAtExactBudget() {
        Place place = new Place();
        place.setMaxPrice(new BigDecimal("500"));
        assertTrue(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceOverBudget() {
        Place place = new Place();
        place.setMaxPrice(new BigDecimal("700"));
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldRejectPlaceWithUnknownPrice() {
        Place place = new Place();
        place.setMaxPrice(null);
        assertFalse(filter.matches(place, createRequest()));
    }
    @Test
    void shouldAcceptFreePlace() {
        Place place = new Place();
        place.setMaxPrice(BigDecimal.ZERO);
        assertTrue(filter.matches(place, createRequest()));
    }
}