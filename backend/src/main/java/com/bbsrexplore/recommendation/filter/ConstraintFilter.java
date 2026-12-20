package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
public interface ConstraintFilter {
    boolean matches(Place place, RecommendationRequest request);
}