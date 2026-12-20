package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
@Component
public class MandatoryPreferencesFilter implements ConstraintFilter {
    @Override
    public boolean matches(Place place, RecommendationRequest request) {
        if (Boolean.TRUE.equals(request.requiresAccessibility())
                && !Boolean.TRUE.equals(place.getWheelchairAccessible())) {
            return false;
        }
        if (Boolean.TRUE.equals(request.requiresParking())
                && !Boolean.TRUE.equals(place.getHasParking())) {
            return false;
        }
        if (Boolean.TRUE.equals(request.requiresRestroom())
                && !Boolean.TRUE.equals(place.getHasRestroom())) {
            return false;
        }
        return true;
    }
}