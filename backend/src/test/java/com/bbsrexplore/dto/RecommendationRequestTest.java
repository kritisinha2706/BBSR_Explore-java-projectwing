package com.bbsrexplore.dto;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class RecommendationRequestTest {
    private static ValidatorFactory factory;
    private static Validator validator;
    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    @AfterAll
    static void tearDown() {
        factory.close();
    }
    private RecommendationRequest createRequest(
            BigDecimal budget,
            BigDecimal distance,
            BigDecimal latitude,
            BigDecimal longitude,
            Integer groupSize,
            LocalDateTime from,
            LocalDateTime until) {
        return new RecommendationRequest(
                budget,
                distance,
                latitude,
                longitude,
                from,
                until,
                groupSize,
                Set.of(1),
                false,
                false,
                false
        );
    }
    private final LocalDateTime from =
            LocalDateTime.of(2027, 1, 1, 10, 0);
    private final LocalDateTime until =
            LocalDateTime.of(2027, 1, 1, 12, 0);
    private RecommendationRequest standardRequest(
            String budget,
            String distance,
            String latitude,
            String longitude,
            Integer groupSize) {
        return createRequest(
                new BigDecimal(budget),
                new BigDecimal(distance),
                new BigDecimal(latitude),
                new BigDecimal(longitude),
                groupSize,
                from,
                until
        );
    }
    private void assertInvalid(
            RecommendationRequest request,
            String property) {

        assertTrue(validator.validate(request)
                .stream()
                .anyMatch(violation ->
                        violation.getPropertyPath()
                                .toString().equals(property)));
    }
    @Test
    void shouldAcceptValidRequest() {
        assertTrue(validator.validate(
                standardRequest(
                        "500", "10", "20.2961",
                        "85.8245", 4)).isEmpty());
    }
    @Test
    void shouldRejectNegativeBudget() {
        assertInvalid(standardRequest(
                "-100", "10", "20.2961",
                "85.8245", 4), "budgetMax");
    }
    @Test
    void shouldAcceptZeroBudget() {
        assertTrue(validator.validate(
                standardRequest(
                        "0", "10", "20.2961",
                        "85.8245", 4)).isEmpty());
    }
    @Test
    void shouldRejectZeroDistance() {
        assertInvalid(standardRequest(
                "500", "0", "20.2961",
                "85.8245", 4), "maxDistanceKm");
    }
    @Test
    void shouldRejectNegativeDistance() {
        assertInvalid(standardRequest(
                "500", "-5", "20.2961",
                "85.8245", 4), "maxDistanceKm");
    }
    @Test
    void shouldRejectDistanceAboveMaximum() {
        assertInvalid(standardRequest(
                "500", "101", "20.2961",
                "85.8245", 4), "maxDistanceKm");
    }
    @Test
    void shouldRejectInvalidLatitude() {
        assertInvalid(standardRequest(
                "500", "10", "91",
                "85.8245", 4), "latitude");
    }
    @Test
    void shouldRejectInvalidLongitude() {
        assertInvalid(standardRequest(
                "500", "10", "20.2961",
                "181", 4), "longitude");
    }
    @Test
    void shouldRejectZeroGroupSize() {
        assertInvalid(standardRequest(
                "500", "10", "20.2961",
                "85.8245", 0), "groupSize");
    }
    @Test
    void shouldRejectNegativeGroupSize() {
        assertInvalid(standardRequest(
                "500", "10", "20.2961",
                "85.8245", -2), "groupSize");
    }
    @Test
    void shouldRejectReversedTimeWindow() {
        RecommendationRequest request = createRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                4,
                until,
                from
        );
        assertInvalid(request, "timeWindowValid");
    }
    @Test
    void shouldRejectEqualStartAndEndTime() {
        RecommendationRequest request = createRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                4,
                from,
                from
        );
        assertInvalid(request, "timeWindowValid");
    }
    @Test
    void shouldRejectMissingRequiredFields() {
        RecommendationRequest request = createRequest(
                null, null, null, null,
                null, null, null
        );
        assertInvalid(request, "budgetMax");
        assertInvalid(request, "maxDistanceKm");
        assertInvalid(request, "latitude");
        assertInvalid(request, "longitude");
        assertInvalid(request, "groupSize");
        assertInvalid(request, "availableFrom");
        assertInvalid(request, "availableUntil");
    }
}