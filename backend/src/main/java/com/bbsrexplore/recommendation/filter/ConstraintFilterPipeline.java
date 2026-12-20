package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
import java.util.List;
@Component
public class ConstraintFilterPipeline {
    private final List<ConstraintFilter> filters;
    public ConstraintFilterPipeline(List<ConstraintFilter> filters) {
        this.filters = List.copyOf(filters);
    }
    public List<Place> filter(
            List<Place> places,
            RecommendationRequest request) {
        return places.stream()
                .filter(place -> Boolean.TRUE.equals(place.getActive()))
                .filter(place -> filters.stream()
                        .allMatch(filter -> filter.matches(place, request)))
                .toList();
    }
}