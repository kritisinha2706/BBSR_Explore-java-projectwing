package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class ConstraintFilterPipelineTest {
    private final ConstraintFilterPipeline pipeline =
            new ConstraintFilterPipeline(List.of(
                    new BudgetFilter(),
                    new DistanceFilter(),
                    new TimeWindowFilter(),
                    new GroupSizeFilter(),
                    new CategoryFilter(),
                    new OpeningHoursFilter(new ObjectMapper()),
                    new MandatoryPreferencesFilter()
            ));
    private RecommendationRequest createRequest() {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                4,
                Set.of(1),
                true,
                true,
                true
        );
    }
    private Place createEligiblePlace() {
        Category category = new Category();
        category.setCategoryId(1);
        Place place = new Place();
        place.setActive(true);
        place.setCategory(category);
        place.setLatitude(new BigDecimal("20.2961"));
        place.setLongitude(new BigDecimal("85.8245"));
        place.setMinPrice(new BigDecimal("100"));
        place.setMaxPrice(new BigDecimal("400"));
        place.setEstimatedVisitDurationMinutes(60);
        place.setMaxGroupSize(10);
        place.setOpeningHours(
                "{\"friday\":\"09:00-17:00\"}");
        place.setWheelchairAccessible(true);
        place.setHasParking(true);
        place.setHasRestroom(true);
        return place;
    }
    @Test
    void shouldAcceptPlaceMeetingAllConstraints() {
        Place place = createEligiblePlace();
        List<Place> result = pipeline.filter(
                List.of(place), createRequest());
        assertEquals(List.of(place), result);
    }
    @Test
    void shouldRejectOverBudgetPlace() {
        Place place = createEligiblePlace();
        place.setMaxPrice(new BigDecimal("700"));
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectOutOfRangePlace() {
        Place place = createEligiblePlace();
        place.setLatitude(new BigDecimal("22.0000"));
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectPlaceExceedingAvailableTime() {
        Place place = createEligiblePlace();
        place.setEstimatedVisitDurationMinutes(180);
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectUnsuitableGroupSize() {
        Place place = createEligiblePlace();
        place.setMaxGroupSize(2);
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectWrongCategory() {
        Place place = createEligiblePlace();
        Category category = new Category();
        category.setCategoryId(5);
        place.setCategory(category);
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectClosedPlace() {
        Place place = createEligiblePlace();
        place.setOpeningHours(
                "{\"friday\":\"closed\"}");
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectMissingMandatoryPreference() {
        Place place = createEligiblePlace();
        place.setWheelchairAccessible(false);
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectInactivePlace() {
        Place place = createEligiblePlace();
        place.setActive(false);
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldRejectPlaceFailingMultipleConstraints() {
        Place place = createEligiblePlace();
        place.setMaxPrice(new BigDecimal("900"));
        place.setMaxGroupSize(1);
        place.setHasParking(false);
        assertTrue(pipeline.filter(
                List.of(place), createRequest()).isEmpty());
    }
    @Test
    void shouldReturnOnlyEligiblePlaces() {
        Place eligible = createEligiblePlace();
        Place expensive = createEligiblePlace();
        expensive.setMaxPrice(new BigDecimal("800"));
        Place closed = createEligiblePlace();
        closed.setOpeningHours(
                "{\"friday\":\"closed\"}");
        Place inaccessible = createEligiblePlace();
        inaccessible.setWheelchairAccessible(false);
        List<Place> result = pipeline.filter(
                List.of(eligible, expensive,
                        closed, inaccessible),
                createRequest());
        assertEquals(1, result.size());
        assertSame(eligible, result.get(0));
    }
    @Test
    void shouldReturnEmptyResultWhenAllPlacesAreIneligible() {
        Place expensive = createEligiblePlace();
        expensive.setMaxPrice(new BigDecimal("900"));
        Place inactive = createEligiblePlace();
        inactive.setActive(false);
        List<Place> result = pipeline.filter(
                List.of(expensive, inactive),
                createRequest());
        assertTrue(result.isEmpty());
    }
    @Test
    void shouldHandleEmptyPlaceList() {
        List<Place> result = pipeline.filter(
                List.of(), createRequest());
        assertTrue(result.isEmpty());
    }
    @Test
    void shouldReturnAllEligiblePlaces() {
        Place first = createEligiblePlace();
        Place second = createEligiblePlace();
        List<Place> result = pipeline.filter(
                List.of(first, second), createRequest());
        assertEquals(2, result.size());
    }
}