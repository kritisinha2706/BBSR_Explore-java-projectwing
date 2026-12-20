package com.bbsrexplore.service;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.UserProfileSettings;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.UserProfileSettingsRepository;
import com.bbsrexplore.recommendation.filter.ConstraintFilterPipeline;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.math.BigDecimal;
import java.util.List;
@Service
@Validated
public class RecommendationService {
    private final PlaceRepository placeRepository;
    private final ConstraintFilterPipeline filterPipeline;
    private final UserProfileSettingsRepository profileRepository;
    public RecommendationService(
            PlaceRepository placeRepository,
            ConstraintFilterPipeline filterPipeline,
            UserProfileSettingsRepository profileRepository) {
        this.placeRepository = placeRepository;
        this.filterPipeline = filterPipeline;
        this.profileRepository = profileRepository;
    }
    @Transactional(readOnly = true)
    public List<Place> getEligiblePlaces(
            @NotNull @Valid RecommendationRequest request) {
        return filterPlaces(request);
    }
    @Transactional(readOnly = true)
    public List<Place> getEligiblePlacesForUser(
            @NotNull @Positive Long userId,
            @NotNull @Valid RecommendationRequest request) {
        RecommendationRequest effectiveRequest = profileRepository
                .findById(userId)
                .map(profile -> mergePreferences(request, profile))
                .orElse(request);
        return filterPlaces(effectiveRequest);
    }
    private List<Place> filterPlaces(RecommendationRequest request) {
        List<Place> activePlaces = placeRepository
                .findByActiveTrue(Pageable.unpaged())
                .getContent();
        return filterPipeline.filter(activePlaces, request);
    }
    private RecommendationRequest mergePreferences(
            RecommendationRequest request,
            UserProfileSettings profile) {
        return new RecommendationRequest(
                stricterLimit(request.budgetMax(),
                        profile.getBudgetMax()),
                stricterLimit(request.maxDistanceKm(),
                        profile.getMaxDistanceKm()),
                request.latitude(),
                request.longitude(),
                request.availableFrom(),
                request.availableUntil(),
                request.groupSize(),
                request.requiredCategoryIds(),
                Boolean.TRUE.equals(request.requiresAccessibility())
                        || profile.isRequiresAccessibility(),
                request.requiresParking(),
                request.requiresRestroom()
        );
    }
    private BigDecimal stricterLimit(
            BigDecimal requestedLimit,
            BigDecimal savedLimit) {
        if (savedLimit == null) {
            return requestedLimit;
        }
        return requestedLimit.min(savedLimit);
    }
}