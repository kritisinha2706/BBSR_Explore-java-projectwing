package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
@Component
public class BudgetFilter implements ConstraintFilter {
    @Override
    public boolean matches(Place place, RecommendationRequest request) {
        if (place.getMaxPrice() == null || request.budgetMax() == null) {
            return false;
        }
        return place.getMaxPrice()
                .compareTo(request.budgetMax()) <= 0;
    }
}