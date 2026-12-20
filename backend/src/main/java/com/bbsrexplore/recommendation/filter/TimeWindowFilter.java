package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
import java.time.Duration;
@Component
public class TimeWindowFilter implements ConstraintFilter {
    @Override
    public boolean matches(Place place, RecommendationRequest request) {
        if (place.getEstimatedVisitDurationMinutes() == null
                || place.getEstimatedVisitDurationMinutes() <= 0
                || request.availableFrom() == null
                || request.availableUntil() == null) {
            return false;
        }
        if (!request.availableUntil().isAfter(request.availableFrom())) {
            return false;
        }
        long availableMinutes = Duration.between(
                request.availableFrom(),
                request.availableUntil()
        ).toMinutes();
        return place.getEstimatedVisitDurationMinutes()
                <= availableMinutes;
    }
}