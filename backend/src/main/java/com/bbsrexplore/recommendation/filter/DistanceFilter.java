package com.bbsrexplore.recommendation.filter;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import org.springframework.stereotype.Component;
@Component
public class DistanceFilter implements ConstraintFilter {
    private static final double EARTH_RADIUS_KM = 6371.0;
    @Override
    public boolean matches(Place place, RecommendationRequest request) {
        if (place.getLatitude() == null
                || place.getLongitude() == null
                || request.latitude() == null
                || request.longitude() == null
                || request.maxDistanceKm() == null) {
            return false;
        }
        double distance = calculateDistance(
                request.latitude().doubleValue(),
                request.longitude().doubleValue(),
                place.getLatitude().doubleValue(),
                place.getLongitude().doubleValue()
        );
        return distance <= request.maxDistanceKm().doubleValue();
    }
    private double calculateDistance(
            double lat1, double lon1,
            double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        a = Math.max(0.0, Math.min(1.0, a));
        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );
        return EARTH_RADIUS_KM * c;
    }
}