package com.bbsrexplore.service;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.UserProfileSettings;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.UserProfileSettingsRepository;
import com.bbsrexplore.recommendation.filter.ConstraintFilterPipeline;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
class RecommendationServiceTest {
    private PlaceRepository placeRepository;
    private UserProfileSettingsRepository profileRepository;
    private ConstraintFilterPipeline filterPipeline;
    private RecommendationService service;
    @BeforeEach
    void setUp() {
        placeRepository = mock(PlaceRepository.class);
        profileRepository = mock(UserProfileSettingsRepository.class);
        filterPipeline = mock(ConstraintFilterPipeline.class);
        service = new RecommendationService(
                placeRepository,
                filterPipeline,
                profileRepository
        );
    }
    private RecommendationRequest createRequest() {
        return new RecommendationRequest(
                new BigDecimal("500"),
                new BigDecimal("10"),
                new BigDecimal("20.2961"),
                new BigDecimal("85.8245"),
                LocalDateTime.of(2027, 1, 1, 10, 0),
                LocalDateTime.of(2027, 1, 1, 12, 0),
                4,
                Set.of(1),
                false,
                false,
                false
        );
    }
    @Test
    void shouldRetrieveActivePlacesAndApplyFilters() {
        RecommendationRequest request = createRequest();
        Place first = new Place();
        Place second = new Place();
        List<Place> places = List.of(first, second);
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(places));
        when(filterPipeline.filter(places, request))
                .thenReturn(List.of(first));
        List<Place> result = service.getEligiblePlaces(request);
        assertEquals(1, result.size());
        assertSame(first, result.get(0));
        verify(placeRepository)
                .findByActiveTrue(Pageable.unpaged());
        verify(filterPipeline).filter(places, request);
        verifyNoInteractions(profileRepository);
    }
    @Test
    void shouldReturnEmptyListWhenNoPlacesExist() {
        RecommendationRequest request = createRequest();
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of()));
        when(filterPipeline.filter(List.of(), request))
                .thenReturn(List.of());
        assertTrue(service.getEligiblePlaces(request).isEmpty());
    }
    @Test
    void shouldReturnEmptyListWhenAllPlacesAreFilteredOut() {
        RecommendationRequest request = createRequest();
        List<Place> places = List.of(new Place());
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(places));
        when(filterPipeline.filter(places, request))
                .thenReturn(List.of());
        assertTrue(service.getEligiblePlaces(request).isEmpty());
    }
    @Test
    void shouldApplyStricterSavedPreferences() {
        RecommendationRequest request = createRequest();
        UserProfileSettings profile =
                mock(UserProfileSettings.class);
        when(profile.getBudgetMax())
                .thenReturn(new BigDecimal("300"));
        when(profile.getMaxDistanceKm())
                .thenReturn(new BigDecimal("5"));
        when(profile.isRequiresAccessibility())
                .thenReturn(true);
        when(profileRepository.findById(1L))
                .thenReturn(Optional.of(profile));
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of()));
        when(filterPipeline.filter(anyList(), any()))
                .thenReturn(List.of());
        service.getEligiblePlacesForUser(1L, request);
        ArgumentCaptor<RecommendationRequest> captor =
                ArgumentCaptor.forClass(RecommendationRequest.class);
        verify(filterPipeline).filter(anyList(), captor.capture());
        RecommendationRequest effectiveRequest = captor.getValue();
        assertEquals(new BigDecimal("300"),
                effectiveRequest.budgetMax());
        assertEquals(new BigDecimal("5"),
                effectiveRequest.maxDistanceKm());
        assertTrue(effectiveRequest.requiresAccessibility());
        assertEquals(request.groupSize(),
                effectiveRequest.groupSize());
        assertEquals(request.requiredCategoryIds(),
                effectiveRequest.requiredCategoryIds());
        assertEquals(request.availableFrom(),
                effectiveRequest.availableFrom());
        assertEquals(request.availableUntil(),
                effectiveRequest.availableUntil());
    }
    @Test
    void shouldKeepStricterRequestLimits() {
        RecommendationRequest request = createRequest();
        UserProfileSettings profile =
                mock(UserProfileSettings.class);
        when(profile.getBudgetMax())
                .thenReturn(new BigDecimal("1000"));
        when(profile.getMaxDistanceKm())
                .thenReturn(new BigDecimal("20"));
        when(profileRepository.findById(1L))
                .thenReturn(Optional.of(profile));
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of()));
        when(filterPipeline.filter(anyList(), any()))
                .thenReturn(List.of());
        service.getEligiblePlacesForUser(1L, request);
        ArgumentCaptor<RecommendationRequest> captor =
                ArgumentCaptor.forClass(RecommendationRequest.class);
        verify(filterPipeline).filter(anyList(), captor.capture());
        assertEquals(new BigDecimal("500"),
                captor.getValue().budgetMax());
        assertEquals(new BigDecimal("10"),
                captor.getValue().maxDistanceKm());
    }
    @Test
    void shouldUseOriginalRequestWhenProfileDoesNotExist() {
        RecommendationRequest request = createRequest();
        when(profileRepository.findById(1L))
                .thenReturn(Optional.empty());
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of()));
        when(filterPipeline.filter(List.of(), request))
                .thenReturn(List.of());
        service.getEligiblePlacesForUser(1L, request);
        verify(filterPipeline).filter(List.of(), request);
    }
    @Test
    void shouldKeepRequestLimitsWhenSavedLimitsAreNull() {
        RecommendationRequest request = createRequest();
        UserProfileSettings profile =
                mock(UserProfileSettings.class);
        when(profileRepository.findById(1L))
                .thenReturn(Optional.of(profile));
        when(placeRepository.findByActiveTrue(Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of()));
        when(filterPipeline.filter(anyList(), any()))
                .thenReturn(List.of());
        service.getEligiblePlacesForUser(1L, request);
        ArgumentCaptor<RecommendationRequest> captor =
                ArgumentCaptor.forClass(RecommendationRequest.class);
        verify(filterPipeline).filter(anyList(), captor.capture());
        assertEquals(request.budgetMax(),
                captor.getValue().budgetMax());
        assertEquals(request.maxDistanceKm(),
                captor.getValue().maxDistanceKm());
    }
}