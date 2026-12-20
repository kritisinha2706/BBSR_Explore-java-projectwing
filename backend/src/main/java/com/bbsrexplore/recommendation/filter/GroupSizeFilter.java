package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
@Component
public class GroupSizeFilter implements ConstraintFilter {
    @Override
    public boolean matches(Place place, RecommendationRequest request) {
        if (place.getMaxGroupSize() == null
                || place.getMaxGroupSize() <= 0
                || request.groupSize() == null
                || request.groupSize() <= 0) {
            return false;
        }
        return request.groupSize() <= place.getMaxGroupSize();
    }
}
