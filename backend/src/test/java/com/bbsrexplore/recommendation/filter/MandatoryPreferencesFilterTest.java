package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class MandatoryPreferencesFilterTest {
    private final MandatoryPreferencesFilter filter =
            new MandatoryPreferencesFilter();
    private RecommendationRequest createRequest(
            boolean accessibility,
            boolean parking,
            boolean restroom) {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                2,
                Set.of(),
                accessibility,
                parking,
                restroom
        );
    }
    private Place createPlace(
            Boolean accessibility,
            Boolean parking,
            Boolean restroom) {
        Place place = new Place();
        place.setWheelchairAccessible(accessibility);
        place.setHasParking(parking);
        place.setHasRestroom(restroom);
        return place;
    }
    @Test
    void shouldAcceptPlaceWithAllRequiredAmenities() {
        Place place = createPlace(true, true, true);
        assertTrue(filter.matches(
                place, createRequest(true, true, true)));
    }
    @Test
    void shouldRejectPlaceWithoutRequiredAccessibility() {
        Place place = createPlace(false, true, true);
        assertFalse(filter.matches(
                place, createRequest(true, false, false)));
    }
    @Test
    void shouldRejectPlaceWithoutRequiredParking() {
        Place place = createPlace(true, false, true);
        assertFalse(filter.matches(
                place, createRequest(false, true, false)));
    }
    @Test
    void shouldRejectPlaceWithoutRequiredRestroom() {
        Place place = createPlace(true, true, false);
        assertFalse(filter.matches(
                place, createRequest(false, false, true)));
    }
    @Test
    void shouldAcceptPlaceWhenNoPreferencesAreMandatory() {
        Place place = createPlace(false, false, false);
        assertTrue(filter.matches(
                place, createRequest(false, false, false)));
    }
    @Test
    void shouldRejectUnknownAccessibilityWhenRequired() {
        Place place = createPlace(null, true, true);
        assertFalse(filter.matches(
                place, createRequest(true, false, false)));
    }
    @Test
    void shouldRejectUnknownParkingWhenRequired() {
        Place place = createPlace(true, null, true);
        assertFalse(filter.matches(
                place, createRequest(false, true, false)));
    }
    @Test
    void shouldRejectUnknownRestroomWhenRequired() {
        Place place = createPlace(true, true, null);
        assertFalse(filter.matches(
                place, createRequest(false, false, true)));
    }
    @Test
    void shouldRejectPlaceWhenOneMandatoryPreferenceFails() {
        Place place = createPlace(true, false, true);
        assertFalse(filter.matches(
                place, createRequest(true, true, true)));
    }
    @Test
    void shouldAcceptUnknownAmenitiesWhenNotRequired() {
        Place place = createPlace(null, null, null);
        assertTrue(filter.matches(
                place, createRequest(false, false, false)));
    }
}