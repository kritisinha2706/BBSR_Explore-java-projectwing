package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.Category;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
class CategoryFilterTest {
    private final CategoryFilter filter = new CategoryFilter();
    private RecommendationRequest createRequest(Set<Integer> categories) {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                2,
                categories,
                false,
                false,
                false
        );
    }
    private Place createPlace(Integer categoryId) {
        Category category = new Category();
        category.setCategoryId(categoryId);
        Place place = new Place();
        place.setCategory(category);
        return place;
    }
    @Test
    void shouldAcceptMatchingCategory() {
        Place place = createPlace(1);
        assertTrue(filter.matches(
                place, createRequest(Set.of(1))));
    }
    @Test
    void shouldAcceptAnyMatchingRequiredCategory() {
        Place place = createPlace(2);
        assertTrue(filter.matches(
                place, createRequest(Set.of(1, 2, 3))));
    }
    @Test
    void shouldRejectNonMatchingCategory() {
        Place place = createPlace(4);
        assertFalse(filter.matches(
                place, createRequest(Set.of(1, 2))));
    }
    @Test
    void shouldAcceptPlaceWhenNoCategoriesRequired() {
        Place place = createPlace(4);
        assertTrue(filter.matches(
                place, createRequest(Set.of())));
    }
    @Test
    void shouldAcceptPlaceWhenRequiredCategoriesAreNull() {
        Place place = createPlace(4);
        assertTrue(filter.matches(
                place, createRequest(null)));
    }
    @Test
    void shouldRejectPlaceWithMissingCategory() {
        Place place = new Place();
        assertFalse(filter.matches(
                place, createRequest(Set.of(1))));
    }
    @Test
    void shouldRejectPlaceWithMissingCategoryId() {
        Place place = createPlace(null);
        assertFalse(filter.matches(
                place, createRequest(Set.of(1))));
    }
}